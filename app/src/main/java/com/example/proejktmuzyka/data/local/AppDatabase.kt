// Pakiet projektu
package com.example.proejktmuzyka.data.local

// Importy potrzebne do Room (baza danych)
import android.content.Context                                  // Context = "środowisko aplikacji" — potrzebne żeby Room wiedział gdzie zapisać plik bazy na telefonie

import androidx.room.*                                          // "*" = importuj WSZYSTKO z pakietu room — adnotacje @Dao, @Database, @Query, @Insert, @Delete, OnConflictStrategy itd.

import com.example.proejktmuzyka.data.model.Album               // klasa Album — opisuje jak wygląda jeden wiersz w tabeli saved_albums

import com.example.proejktmuzyka.data.model.Song                // klasa Song — opisuje jak wygląda jeden wiersz w tabeli saved_songs

import kotlinx.coroutines.flow.Flow                             // Flow = "żywy strumień danych" — zamiast pobrać dane raz, Flow nasłuchuje bazy i automatycznie wysyła aktualizacje gdy coś się zmieni

// --- Song DAO ---
// DAO = Data Access Object → warstwa do komunikacji z bazą

@Dao
interface SongDao {

    // Pobiera wszystkie zapisane piosenki jako Flow (czyli reactive data)
    @Query("SELECT * FROM saved_songs ORDER BY trackName ASC")
    fun getAllSongs(): Flow<List<Song>>

    // Pobiera jedną piosenkę po ID
    @Query("SELECT * FROM saved_songs WHERE trackId = :id LIMIT 1")
    suspend fun getSongById(id: Long): Song?

    // Dodaje lub nadpisuje piosenkę
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSong(song: Song)

    // Usuwa piosenkę
    @Delete
    suspend fun deleteSong(song: Song)

    // Sprawdza czy piosenka istnieje w bazie
    @Query("SELECT EXISTS(SELECT 1 FROM saved_songs WHERE trackId = :id)")
    suspend fun isSaved(id: Long): Boolean
}

// --- Album DAO ---

@Dao
interface AlbumDao {

    // Pobiera wszystkie albumy
    @Query("SELECT * FROM saved_albums ORDER BY collectionName ASC")
    fun getAllAlbums(): Flow<List<Album>>

    // Pobiera album po ID
    @Query("SELECT * FROM saved_albums WHERE collectionId = :id LIMIT 1")
    suspend fun getAlbumById(id: Long): Album?

    // Dodaje lub nadpisuje album
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlbum(album: Album)

    // Usuwa album
    @Delete
    suspend fun deleteAlbum(album: Album)

    // Sprawdza czy album jest zapisany
    @Query("SELECT EXISTS(SELECT 1 FROM saved_albums WHERE collectionId = :id)")
    suspend fun isSaved(id: Long): Boolean
}

// --- Database ---
// Główna klasa bazy danych

@Database(
    entities = [Song::class, Album::class], // tabele
    version = 2, // wersja bazy
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    // Dostęp do DAO
    abstract fun songDao(): SongDao
    abstract fun albumDao(): AlbumDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        // Singleton → jedna instancja bazy w całej aplikacji
        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "music_db" // nazwa bazy
                )
                    .fallbackToDestructiveMigration() // usuwa dane przy zmianie wersji
                    .build().also { INSTANCE = it }
            }
        }
    }
}