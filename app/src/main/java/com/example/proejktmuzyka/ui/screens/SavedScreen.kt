package com.example.proejktmuzyka.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MusicNote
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
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.proejktmuzyka.data.model.Album
import com.example.proejktmuzyka.data.model.Song
import com.example.proejktmuzyka.ui.viewmodel.SavedViewModel
import androidx.compose.ui.platform.LocalContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedScreen(
    navController: NavController,
    vm: SavedViewModel = viewModel( // tworzymy viewmodel z fabryki
        factory = ViewModelProvider.AndroidViewModelFactory.getInstance(
            (LocalContext.current.applicationContext as android.app.Application) // pobieramy kontekst apki
        )
    )
) {
    val songs by vm.savedSongs.collectAsState(initial = emptyList()) // obserwujemy listę piosenek
    val albums by vm.savedAlbums.collectAsState(initial = emptyList()) // obserwujemy listę albumów

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = piosenki, 1 = albumy

    val purple = Color(0xFF7C3AED) // kolor fioletowy do nagłówka
    val pink = Color(0xFFEC4899) // kolor różowy do gradientu

    Scaffold(
        containerColor = Color(0xFFF8F7FF) // jasne tło całego ekranu
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // nagłówek z gradientem i tabami
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(purple, pink))) // gradient fiolet -> róż
                    .padding(horizontal = 20.dp, vertical = 20.dp)
            ) {
                Column {
                    Text(
                        text = "Ulubione",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // przyciski przełączania zakładek
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp)) // półprzezroczyste tło tabów
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        TabButton(
                            label = "Utwory (${songs.size})", // ilość piosenek w nawiasie
                            selected = selectedTab == 0,
                            modifier = Modifier.weight(1f),
                            onClick = { selectedTab = 0 }
                        )
                        TabButton(
                            label = "Albumy (${albums.size})", // ilość albumów w nawiasie
                            selected = selectedTab == 1,
                            modifier = Modifier.weight(1f),
                            onClick = { selectedTab = 1 }
                        )
                    }
                }
            }

            if (selectedTab == 0) {
                // zakładka z piosenkami
                if (songs.isEmpty()) {
                    // pusta lista - pokazujemy placeholder
                    Box(
                        Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.MusicNote,
                                contentDescription = null,
                                tint = Color.LightGray,
                                modifier = Modifier.size(64.dp) // duża ikona nuty
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                "Brak zapisanych utworów.\nWyszukaj coś i zapisz!",
                                color = Color.Gray,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                } else {
                    // lista piosenek przewijalna
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp)
                            .padding(top = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp) // odstępy między elementami
                    ) {
                        items(songs, key = { it.trackId }) { song -> // key dla wydajności rekomponowania
                            SavedSongItem(
                                song = song,
                                onClick = { navController.navigate("detail/${song.trackId}") }, // przejście do szczegółów
                                onDelete = { vm.deleteSong(song) } // usuń z bazy
                            )
                        }
                        item { Spacer(modifier = Modifier.height(16.dp)) } // padding na dole listy
                    }
                }
            } else {
                // zakładka z albumami
                if (albums.isEmpty()) {
                    // pusta lista albumów - placeholder
                    Box(
                        Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.Album,
                                contentDescription = null,
                                tint = Color.LightGray,
                                modifier = Modifier.size(64.dp) // duża ikona albumu
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                "Brak zapisanych albumów.\nWyszukaj album i dodaj do ulubionych!",
                                color = Color.Gray,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                } else {
                    // lista albumów przewijalna
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp)
                            .padding(top = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(albums, key = { it.collectionId }) { album -> // key = id albumu
                            SavedAlbumItem(
                                album = album,
                                onClick = { navController.navigate("saved_album/${album.collectionId}") }, // przejście do albumu
                                onDelete = { vm.deleteAlbum(album) } // usuń z bazy
                            )
                        }
                        item { Spacer(modifier = Modifier.height(16.dp)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun TabButton(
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
            color = if (selected) Color(0xFF7C3AED) else Color.White, // fiolet gdy aktywny, biały gdy nie
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            fontSize = 14.sp
        )
    }
}

@Composable
fun SavedSongItem(song: Song, onClick: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp) // lekki cień karty
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = song.artworkUrl, // ładowanie obrazka z url
                contentDescription = song.trackName,
                modifier = Modifier.size(56.dp).clip(RoundedCornerShape(8.dp)) // zaokrąglona okładka
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) { // kolumna zajmuje resztę miejsca
                Text(
                    text = song.trackName,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1, // nie zawijamy tytułu
                    overflow = TextOverflow.Ellipsis // "..." gdy za długi
                )
                Text(
                    text = song.artistName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (song.collectionName.isNotBlank()) { // pokazuj album tylko jeśli istnieje
                    Text(
                        text = song.collectionName,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Usuń",
                    tint = MaterialTheme.colorScheme.error // czerwona ikona kosza
                )
            }
        }
    }
}

@Composable
fun SavedAlbumItem(album: Album, onClick: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = album.artworkUrl,
                contentDescription = album.collectionName,
                modifier = Modifier.size(56.dp).clip(RoundedCornerShape(8.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = album.collectionName,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = album.artistName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (album.trackCount != null) { // pokazuj liczbę utworów jeśli znana
                    Text(
                        text = "${album.trackCount} utworów",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Usuń",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}