package com.example.proejktmuzyka.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.proejktmuzyka.data.local.AppDatabase
import com.example.proejktmuzyka.data.model.Album
import com.example.proejktmuzyka.data.model.ItunesAlbum
import com.example.proejktmuzyka.data.model.ItunesTrack
import com.example.proejktmuzyka.data.model.Song
import com.example.proejktmuzyka.data.model.toAlbum
import com.example.proejktmuzyka.data.model.toSong
import com.example.proejktmuzyka.data.network.ItunesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

// ===================== SearchViewModel =====================

enum class SearchMode { SONGS, ALBUMS } // tryby wyszukiwania

class SearchViewModel : androidx.lifecycle.ViewModel() {

    private val _query = MutableStateFlow("") // prywatny stan zapytania
    val query: StateFlow<String> = _query.asStateFlow() // publiczny tylko do odczytu

    private val _searchMode = MutableStateFlow(SearchMode.SONGS) // domyślnie szukamy piosenek
    val searchMode: StateFlow<SearchMode> = _searchMode.asStateFlow()

    private val _results = MutableStateFlow<List<ItunesTrack>>(emptyList()) // wyniki piosenek
    val results: StateFlow<List<ItunesTrack>> = _results.asStateFlow()

    private val _albumResults = MutableStateFlow<List<ItunesAlbum>>(emptyList()) // wyniki albumów
    val albumResults: StateFlow<List<ItunesAlbum>> = _albumResults.asStateFlow()

    private val _isLoading = MutableStateFlow(false) // stan ładowania
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null) // null gdy brak błędu
    val error: StateFlow<String?> = _error.asStateFlow()

    private var debounceJob: Job? = null // job do anulowania przy kolejnym wpisie

    /** Aktualizuje zapytanie i uruchamia wyszukiwanie z opóźnieniem (debounce 400ms). */
    fun onQueryChange(newQuery: String) {
        _query.value = newQuery
        _error.value = null
        debounceJob?.cancel() // anuluj poprzednie opóźnione wyszukiwanie
        if (newQuery.isBlank()) {
            _results.value = emptyList() // czyść wyniki gdy pole puste
            _albumResults.value = emptyList()
            return
        }
        debounceJob = viewModelScope.launch {
            delay(400) // czekaj 400ms zanim wyślemy zapytanie
            search()
        }
    }

    /** Zmienia tryb wyszukiwania (piosenki/albumy) i ponownie uruchamia wyszukiwanie. */
    fun setSearchMode(mode: SearchMode) {
        _searchMode.value = mode
        _results.value = emptyList() // czyść stare wyniki przy zmianie trybu
        _albumResults.value = emptyList()
        _error.value = null
        if (_query.value.isNotBlank()) {
            debounceJob?.cancel()
            debounceJob = viewModelScope.launch {
                delay(400)
                search()
            }
        }
    }

    /** Wysyła zapytanie do iTunes API i zapisuje wyniki w zależności od aktywnego trybu. */
    fun search() {
        if (_query.value.isBlank()) return // nie szukaj gdy puste
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                if (_searchMode.value == SearchMode.SONGS) {
                    val response = ItunesApi.service.search(term = _query.value)
                    _results.value = response.results
                } else {
                    val response = ItunesApi.service.searchAlbums(term = _query.value)
                    _albumResults.value = response.results
                }
            } catch (e: Exception) {
                _error.value = "Brak połączenia z internetem" // ogólny błąd sieciowy
            } finally {
                _isLoading.value = false // zawsze wyłącz ładowanie
            }
        }
    }
}

// ===================== SavedViewModel =====================

class SavedViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application) // singleton bazy danych
    private val songDao = db.songDao()
    private val albumDao = db.albumDao()

    val savedSongs: Flow<List<Song>> = songDao.getAllSongs()   // flow aktualizuje się automatycznie
    val savedAlbums: Flow<List<Album>> = albumDao.getAllAlbums()

    /** Usuwa piosenkę z lokalnej bazy danych. */
    fun deleteSong(song: Song) {
        viewModelScope.launch { songDao.deleteSong(song) } // operacja na tle
    }

    /** Usuwa album z lokalnej bazy danych. */
    fun deleteAlbum(album: Album) {
        viewModelScope.launch { albumDao.deleteAlbum(album) }
    }
}

// ===================== AlbumViewModel =====================

class AlbumViewModel(application: Application) : AndroidViewModel(application) {

    private val albumDao = AppDatabase.getInstance(application).albumDao()

    private val _album = MutableStateFlow<Album?>(null) // null dopóki nie załadowany
    val album: StateFlow<Album?> = _album.asStateFlow()

    private val _isSaved = MutableStateFlow(false) // czy album jest w bazie
    val isSaved: StateFlow<Boolean> = _isSaved.asStateFlow()

    /** Ładuje album na podstawie obiektu z iTunes — sprawdza najpierw lokalną bazę. */
    fun loadFromItunesAlbum(itunesAlbum: ItunesAlbum) {
        viewModelScope.launch {
            val local = albumDao.getAlbumById(itunesAlbum.collectionId)
            _isSaved.value = local != null // zapisany jeśli jest w bazie
            _album.value = local ?: itunesAlbum.toAlbum() // baza ma priorytet
        }
    }

    /** Ładuje album z lokalnej bazy danych po jego ID. */
    fun loadById(id: Long) {
        viewModelScope.launch {
            val local = albumDao.getAlbumById(id)
            if (local != null) {
                _album.value = local
                _isSaved.value = true // skoro jest w bazie to zapisany
            }
        }
    }

    /** Przełącza stan zapisania albumu — zapisuje jeśli nie ma, usuwa jeśli jest. */
    fun toggleSave() {
        val current = _album.value ?: return // nic nie rób gdy brak albumu
        viewModelScope.launch {
            if (_isSaved.value) {
                albumDao.deleteAlbum(current)
                _isSaved.value = false
            } else {
                albumDao.insertAlbum(current)
                _isSaved.value = true
            }
        }
    }
}

// ===================== DetailViewModel =====================

class DetailViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getInstance(application).songDao()

    private val _song = MutableStateFlow<Song?>(null)
    val song: StateFlow<Song?> = _song.asStateFlow()

    private val _isSaved = MutableStateFlow(false)
    val isSaved: StateFlow<Boolean> = _isSaved.asStateFlow()

    private var trackFromApi: ItunesTrack? = null // zapamiętujemy oryginał z API
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    /** Ładuje piosenkę po ID — najpierw z bazy lokalnej, w razie braku odpytuje iTunes API. */
    fun load(trackId: Long) {
        viewModelScope.launch {
            _error.value = null
            val local = dao.getSongById(trackId)
            if (local != null) {
                _song.value = local
                _isSaved.value = true // jest w bazie = zapisana
            } else {
                try {
                    val response = ItunesApi.service.lookup(id = trackId) // pobierz z API
                    val track = response.results.firstOrNull() // bierzemy pierwszy wynik
                    if (track != null) {
                        _song.value = track.toSong()
                        _isSaved.value = false // z API = niezapisana
                    }
                } catch (e: Exception) {
                    _error.value = "Brak połączenia z internetem"
                }
            }
        }
    }

    /** Ładuje piosenkę bezpośrednio z obiektu iTunes — sprawdza czy jest już zapisana lokalnie. */
    fun loadFromTrack(track: ItunesTrack) {
        trackFromApi = track
        viewModelScope.launch {
            val local = dao.getSongById(track.trackId)
            _isSaved.value = local != null
            _song.value = local ?: track.toSong() // lokalna wersja ma priorytet
        }
    }

    /** Przełącza stan zapisania piosenki — zapisuje jeśli nie ma, usuwa jeśli jest. */
    fun toggleSave() {
        val current = _song.value ?: return // nic nie rób gdy brak piosenki
        viewModelScope.launch {
            if (_isSaved.value) {
                dao.deleteSong(current)
                _isSaved.value = false
            } else {
                dao.insertSong(current)
                _isSaved.value = true
            }
        }
    }
}