package com.example.proejktmuzyka.ui.screens

// Importy potrzebne do działania Compose i UI
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.proejktmuzyka.data.model.ItunesAlbum
import com.example.proejktmuzyka.ui.viewmodel.AlbumViewModel
import androidx.compose.ui.platform.LocalContext

// Główny ekran szczegółów albumu
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlbumDetailScreen(

    // id albumu
    albumId: Long,

    // kontroler nawigacji
    navController: NavController,

    // album z iTunes (opcjonalny)
    itunesAlbum: ItunesAlbum? = null,

    // ViewModel
    vm: AlbumViewModel = viewModel(
        factory = ViewModelProvider.AndroidViewModelFactory.getInstance(
            (LocalContext.current.applicationContext as android.app.Application)
        )
    )
) {

    // pobranie stanu albumu
    val album by vm.album.collectAsState()

    // sprawdzenie czy zapisany
    val isSaved by vm.isSaved.collectAsState()

    // kolory aplikacji
    val purple = Color(0xFF7C3AED)
    val pink = Color(0xFFEC4899)

    // ładowanie danych albumu
    LaunchedEffect(albumId) {

        // jeśli album jest z iTunes
        if (itunesAlbum != null) {
            vm.loadFromItunesAlbum(itunesAlbum)

            // w przeciwnym razie pobranie po id
        } else {
            vm.loadById(albumId)
        }
    }

    // główny layout
    Scaffold(
        containerColor = Color(0xFFF8F7FF)
    ) { padding ->

        // jeśli album się jeszcze ładuje
        if (album == null) {

            // pokazanie progress bara
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),

                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = purple)
            }

        } else {

            // skrót do albumu
            val a = album!!

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
            ) {

                // górna część ekranu
                Box(
                    modifier = Modifier
                        .fillMaxWidth()

                        // gradient tła
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    purple.copy(alpha = 0.9f),
                                    pink.copy(alpha = 0.6f),
                                    Color(0xFFF8F7FF)
                                )
                            )
                        )
                        .padding(top = 8.dp, bottom = 32.dp)
                ) {

                    // przycisk powrotu
                    IconButton(
                        onClick = {
                            navController.popBackStack()
                        },

                        modifier = Modifier
                            .padding(8.dp)
                            .background(
                                Color.White.copy(alpha = 0.2f),
                                CircleShape
                            )
                    ) {

                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Wróć",
                            tint = Color.White
                        )
                    }

                    // środek ekranu
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 48.dp),

                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        // obrazek albumu
                        AsyncImage(

                            // większa jakość obrazka
                            model = a.artworkUrl
                                .takeIf { it.isNotBlank() }
                                ?.replace("100x100", "300x300"),

                            contentDescription = a.collectionName,

                            contentScale = ContentScale.Crop,

                            modifier = Modifier
                                .size(200.dp)
                                .shadow(
                                    16.dp,
                                    RoundedCornerShape(20.dp)
                                )
                                .clip(RoundedCornerShape(20.dp))
                        )
                    }

                    // przycisk zapisu albumu
                    IconButton(
                        onClick = {
                            vm.toggleSave()
                        },

                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .background(
                                Color.White.copy(alpha = 0.2f),
                                CircleShape
                            )
                    ) {

                        // zmiana ikony zależnie od stanu
                        Icon(
                            imageVector =
                                if (isSaved)
                                    Icons.Default.Bookmark
                                else
                                    Icons.Default.BookmarkBorder,

                            contentDescription = null,
                            tint = Color.White
                        )
                    }
                }

                // dolna część z opisem
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),

                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    // nazwa albumu
                    Text(
                        text = a.collectionName,

                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,

                        textAlign = TextAlign.Center,

                        color = Color(0xFF1A1A2E)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // nazwa artysty
                    Text(
                        text = a.artistName,

                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,

                        color = purple,

                        textAlign = TextAlign.Center
                    )

                    // liczba utworów
                    if (a.trackCount != null) {

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "${a.trackCount} utworów",

                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                    }

                    // gatunek muzyczny
                    if (!a.genre.isNullOrBlank()) {

                        Spacer(modifier = Modifier.height(12.dp))

                        Box(
                            modifier = Modifier
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(purple, pink)
                                    ),

                                    RoundedCornerShape(20.dp)
                                )
                                .padding(
                                    horizontal = 16.dp,
                                    vertical = 6.dp
                                )
                        ) {

                            Text(
                                text = a.genre,

                                color = Color.White,

                                fontSize = 12.sp,

                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    // przycisk dodania/usunięcia z ulubionych
                    Button(

                        onClick = {
                            vm.toggleSave()
                        },

                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),

                        shape = RoundedCornerShape(16.dp),

                        colors = ButtonDefaults.buttonColors(

                            // zmiana koloru przycisku
                            containerColor =
                                if (isSaved)
                                    Color(0xFFEF4444)
                                else
                                    purple
                        )
                    ) {

                        // ikona
                        Icon(
                            imageVector =
                                if (isSaved)
                                    Icons.Default.Bookmark
                                else
                                    Icons.Default.BookmarkBorder,

                            contentDescription = null
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        // tekst przycisku
                        Text(

                            text =
                                if (isSaved)
                                    "Usuń z ulubionych"
                                else
                                    "Dodaj do ulubionych",

                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}