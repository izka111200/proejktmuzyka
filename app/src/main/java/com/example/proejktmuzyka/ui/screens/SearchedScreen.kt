package com.example.proejktmuzyka.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.proejktmuzyka.data.model.ItunesAlbum
import com.example.proejktmuzyka.data.model.ItunesTrack
import com.example.proejktmuzyka.ui.viewmodel.SearchMode
import com.example.proejktmuzyka.ui.viewmodel.SearchViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    navController: NavController,
    vm: SearchViewModel = viewModel() // domyślny viewmodel dla ekranu
) {
    val query by vm.query.collectAsState() // aktualny tekst w polu wyszukiwania
    val results by vm.results.collectAsState() // wyniki dla piosenek
    val albumResults by vm.albumResults.collectAsState() // wyniki dla albumów
    val isLoading by vm.isLoading.collectAsState() // czy trwa ładowanie
    val error by vm.error.collectAsState() // ewentualny błąd z API
    val searchMode by vm.searchMode.collectAsState() // tryb: piosenki lub albumy

    val purple = Color(0xFF7C3AED)
    val pink = Color(0xFFEC4899)

    Scaffold(
        containerColor = Color(0xFFF8F7FF) // jasne tło ekranu
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // nagłówek z gradientem, tabami i polem wyszukiwania
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(purple, pink))) // gradient fiolet -> róż
                    .padding(horizontal = 20.dp, vertical = 20.dp)
            ) {
                Column {
                    Text(
                        text = "Szukaj muzyki",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // przełącznik trybu wyszukiwania
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp)) // półprzezroczyste tło
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        SearchModeButton(
                            label = "Utwory",
                            selected = searchMode == SearchMode.SONGS,
                            modifier = Modifier.weight(1f),
                            onClick = { vm.setSearchMode(SearchMode.SONGS) }
                        )
                        SearchModeButton(
                            label = "Albumy",
                            selected = searchMode == SearchMode.ALBUMS,
                            modifier = Modifier.weight(1f),
                            onClick = { vm.setSearchMode(SearchMode.ALBUMS) }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // pole tekstowe + przycisk szukaj
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = query,
                            onValueChange = vm::onQueryChange, // aktualizuj zapytanie w VM
                            modifier = Modifier.weight(1f),
                            placeholder = {
                                val hint = if (searchMode == SearchMode.SONGS) "Artysta lub tytuł..." else "Nazwa albumu lub artysta..."
                                Text(hint, color = Color.White.copy(alpha = 0.6f)) // podpowiedź zależna od trybu
                            },
                            leadingIcon = {
                                Icon(Icons.Default.Search, contentDescription = null, tint = Color.White)
                            },
                            singleLine = true, // tylko jedna linia tekstu
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color.White,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.5f),
                                cursorColor = Color.White
                            )
                        )
                        Button(
                            onClick = vm::search, // wywołaj wyszukiwanie w VM
                            enabled = query.isNotBlank() && !isLoading, // disabled gdy puste lub ładuje
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = purple
                            )
                        ) {
                            Text("Szukaj", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // obsługa różnych stanów: ładowanie, błąd, brak wyników, lista
            when {
                isLoading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = purple) // kółko ładowania
                    }
                }
                error != null -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Błąd: $error", color = MaterialTheme.colorScheme.error) // pokaż błąd
                    }
                }
                searchMode == SearchMode.SONGS && results.isEmpty() && query.isNotBlank() -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Brak wyników dla \"$query\"") // brak piosenek
                    }
                }
                searchMode == SearchMode.ALBUMS && albumResults.isEmpty() && query.isNotBlank() -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Brak albumów dla \"$query\"") // brak albumów
                    }
                }
                else -> {
                    // lista wyników przewijalna
                    LazyColumn(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item { Spacer(modifier = Modifier.height(4.dp)) }
                        if (searchMode == SearchMode.SONGS) {
                            items(results, key = { it.trackId }) { track -> // key dla wydajności
                                TrackItem(
                                    track = track,
                                    onClick = { navController.navigate("detail/${track.trackId}") }, // przejście do szczegółów
                                    accentColor = purple
                                )
                            }
                        } else {
                            items(albumResults, key = { it.collectionId }) { album ->
                                AlbumItem(
                                    album = album,
                                    onClick = { navController.navigate("album/${album.collectionId}") }, // przejście do albumu
                                    accentColor = purple
                                )
                            }
                        }
                        item { Spacer(modifier = Modifier.height(16.dp)) } // padding na dole
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchModeButton(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .background(
                if (selected) Color.White else Color.Transparent, // biały gdy aktywny
                RoundedCornerShape(8.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) Color(0xFF7C3AED) else Color.White, // fiolet gdy aktywny
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            fontSize = 14.sp
        )
    }
}

@Composable
fun TrackItem(track: ItunesTrack, onClick: () -> Unit, accentColor: Color = Color(0xFF7C3AED)) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = track.artworkUrl100, // okładka z iTunes
                contentDescription = track.trackName,
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) { // kolumna zajmuje wolne miejsce
                Text(
                    text = track.trackName ?: "Nieznany", // fallback gdy brak nazwy
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = track.artistName ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = accentColor, // artysta w kolorze akcentu
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = track.collectionName ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray, // album szary, mniej ważny
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                Icons.Default.MusicNote,
                contentDescription = null,
                tint = accentColor.copy(alpha = 0.3f), // dekoracyjna ikona, prawie przezroczysta
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun AlbumItem(album: ItunesAlbum, onClick: () -> Unit, accentColor: Color = Color(0xFF7C3AED)) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = album.artworkUrl100,
                contentDescription = album.collectionName,
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = album.collectionName ?: "Nieznany album", // fallback dla nazwy albumu
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = album.artistName ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = accentColor,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (album.trackCount != null) { // pokaż liczbę utworów tylko gdy znana
                    Text(
                        text = "${album.trackCount} utworów",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
            }
            Icon(
                Icons.Default.Album,
                contentDescription = null,
                tint = accentColor.copy(alpha = 0.3f), // dekoracyjna ikona albumu
                modifier = Modifier.size(20.dp)
            )
        }
    }
}