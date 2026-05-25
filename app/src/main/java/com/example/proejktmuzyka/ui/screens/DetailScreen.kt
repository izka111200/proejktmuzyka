package com.example.proejktmuzyka.ui.screens

import android.media.MediaPlayer
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.proejktmuzyka.ui.viewmodel.DetailViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    trackId: Long, // id utworu
    navController: NavController, // nawigacja
    vm: DetailViewModel = viewModel( // ViewModel
        factory = ViewModelProvider.AndroidViewModelFactory.getInstance(
            (LocalContext.current.applicationContext as android.app.Application)
        )
    )
) {

    val song by vm.song.collectAsState() // dane utworu
    val isSaved by vm.isSaved.collectAsState() // zapisany czy nie

    val purple = Color(0xFF7C3AED) // główny kolor
    val pink = Color(0xFFEC4899) // drugi kolor

    LaunchedEffect(trackId) { // ładowanie danych
        vm.load(trackId)
    }

    Scaffold(
        containerColor = Color(0xFFF8F7FF)
    ) { padding ->

        if (song == null) {

            Box(
                Modifier
                    .fillMaxSize()
                    .padding(padding),

                contentAlignment = Alignment.Center
            ) {

                CircularProgressIndicator(color = purple) // loading
            }

        } else {

            val s = song!! // skrót do obiektu

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
            ) {

                Box( // górna sekcja
                    modifier = Modifier
                        .fillMaxWidth()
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

                    IconButton( // powrót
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

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 48.dp),

                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        AsyncImage( // okładka albumu
                            model = s.artworkUrl.replace("100x100", "300x300"),

                            contentDescription = s.trackName,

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

                    IconButton( // zapisanie utworu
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

                Column( // informacje o utworze
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),

                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text( // nazwa utworu
                        text = s.trackName,

                        fontSize = 24.sp,

                        fontWeight = FontWeight.Bold,

                        textAlign = TextAlign.Center,

                        color = Color(0xFF1A1A2E)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text( // artysta
                        text = s.artistName,

                        fontSize = 16.sp,

                        fontWeight = FontWeight.SemiBold,

                        color = purple,

                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text( // album
                        text = s.collectionName,

                        fontSize = 14.sp,

                        color = Color.Gray,

                        textAlign = TextAlign.Center
                    )

                    if (!s.genre.isNullOrBlank()) {

                        Spacer(modifier = Modifier.height(12.dp))

                        Box( // gatunek muzyczny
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
                                text = s.genre,

                                color = Color.White,

                                fontSize = 12.sp,

                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    Button( // zapisanie do ulubionych
                        onClick = {
                            vm.toggleSave()
                        },

                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),

                        shape = RoundedCornerShape(16.dp),

                        colors = ButtonDefaults.buttonColors(
                            containerColor =
                                if (isSaved)
                                    Color(0xFFEF4444)
                                else
                                    purple
                        )
                    ) {

                        Icon(
                            imageVector =
                                if (isSaved)
                                    Icons.Default.Bookmark
                                else
                                    Icons.Default.BookmarkBorder,

                            contentDescription = null
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text =
                                if (isSaved)
                                    "Usuń z zapisanych"
                                else
                                    "Zapisz do odsłuchania",

                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    if (!s.previewUrl.isNullOrBlank()) { // jeśli jest audio

                        Spacer(modifier = Modifier.height(16.dp))

                        AudioPreviewPlayer(
                            previewUrl = s.previewUrl,
                            purple = purple,
                            pink = pink
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
fun AudioPreviewPlayer(
    previewUrl: String, // link do audio
    purple: Color,
    pink: Color
) {

    var isPlaying by remember { mutableStateOf(false) } // czy gra
    var isBuffering by remember { mutableStateOf(false) } // ładowanie
    var progress by remember { mutableStateOf(0f) } // progress
    var currentSec by remember { mutableStateOf(0) } // aktualny czas
    var totalSec by remember { mutableStateOf(30) } // długość audio
    var errorMsg by remember { mutableStateOf<String?>(null) } // błąd

    val mediaPlayer = remember { MediaPlayer() } // odtwarzacz

    DisposableEffect(previewUrl) { // przygotowanie audio

        isBuffering = true
        errorMsg = null

        try {

            mediaPlayer.setDataSource(previewUrl)

            mediaPlayer.setOnPreparedListener { mp ->

                isBuffering = false

                totalSec =
                    (mp.duration / 1000)
                        .coerceAtLeast(1)
            }

            mediaPlayer.setOnCompletionListener {

                isPlaying = false
                progress = 0f
                currentSec = 0

                mediaPlayer.seekTo(0)
            }

            mediaPlayer.setOnErrorListener { _, _, _ ->

                isBuffering = false
                isPlaying = false

                errorMsg = "Błąd odtwarzania"

                true
            }

            mediaPlayer.prepareAsync()

        } catch (e: Exception) {

            isBuffering = false

            errorMsg = "Błąd: ${e.localizedMessage}"
        }

        onDispose { // zwolnienie pamięci

            mediaPlayer.stop()
            mediaPlayer.release()
        }
    }

    LaunchedEffect(isPlaying) { // aktualizacja progress bara

        while (isPlaying) {

            delay(500)

            if (mediaPlayer.isPlaying) {

                currentSec =
                    mediaPlayer.currentPosition / 1000

                progress =
                    (
                            mediaPlayer.currentPosition.toFloat()
                                    /
                                    mediaPlayer.duration.coerceAtLeast(1)
                            ).coerceIn(0f, 1f)
            }
        }
    }

    fun formatTime(sec: Int): String { // format czasu

        val m = sec / 60
        val s = sec % 60

        return "%d:%02d".format(m, s)
    }

    OutlinedCard( // karta odtwarzacza
        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(20.dp),

        colors = CardDefaults.outlinedCardColors(
            containerColor = Color.White
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 20.dp,
                    vertical = 16.dp
                )
        ) {

            Text( // nagłówek
                text = "Podgląd 30 sekund",

                fontSize = 12.sp,

                fontWeight = FontWeight.SemiBold,

                color = purple
            )

            Spacer(modifier = Modifier.height(12.dp))

            LinearProgressIndicator( // pasek postępu
                progress = { progress },

                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)),

                color = purple,

                trackColor = purple.copy(alpha = 0.15f)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row( // czasy audio
                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.SpaceBetween
            ) {

                Text(
                    text = formatTime(currentSec),

                    fontSize = 11.sp,

                    color = Color.Gray
                )

                Text(
                    text = formatTime(totalSec),

                    fontSize = 11.sp,

                    color = Color.Gray
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (errorMsg != null) {

                Text( // komunikat błędu
                    text = errorMsg!!,

                    fontSize = 12.sp,

                    color = Color(0xFFEF4444),

                    textAlign = TextAlign.Center,

                    modifier = Modifier.fillMaxWidth()
                )

            } else {

                Button( // play / pause
                    onClick = {

                        if (isBuffering)
                            return@Button

                        if (isPlaying) {

                            mediaPlayer.pause()

                            isPlaying = false

                        } else {

                            mediaPlayer.start()

                            isPlaying = true
                        }
                    },

                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),

                    shape = RoundedCornerShape(14.dp),

                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent
                    ),

                    contentPadding = PaddingValues(0.dp)
                ) {

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(purple, pink)
                                ),

                                RoundedCornerShape(14.dp)
                            ),

                        contentAlignment = Alignment.Center
                    ) {

                        if (isBuffering) {

                            CircularProgressIndicator( // loading audio
                                color = Color.White,

                                modifier = Modifier.size(22.dp),

                                strokeWidth = 2.5.dp
                            )

                        } else {

                            Row(
                                verticalAlignment =
                                    Alignment.CenterVertically,

                                horizontalArrangement =
                                    Arrangement.Center
                            ) {

                                Icon( // ikona play/pause
                                    imageVector =
                                        if (isPlaying)
                                            Icons.Default.Pause
                                        else
                                            Icons.Default.PlayArrow,

                                    contentDescription =
                                        if (isPlaying)
                                            "Pauza"
                                        else
                                            "Play",

                                    tint = Color.White,

                                    modifier = Modifier.size(22.dp)
                                )

                                Spacer(
                                    modifier = Modifier.width(6.dp)
                                )

                                Text( // tekst przycisku
                                    text =
                                        if (isPlaying)
                                            "Pauza"
                                        else
                                            "Odtwórz podgląd",

                                    color = Color.White,

                                    fontWeight = FontWeight.SemiBold,

                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}