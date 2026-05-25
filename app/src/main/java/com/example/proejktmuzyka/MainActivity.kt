package com.example.proejktmuzyka

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.proejktmuzyka.ui.screens.AlbumDetailScreen
import com.example.proejktmuzyka.ui.screens.DetailScreen
import com.example.proejktmuzyka.ui.screens.SavedScreen
import com.example.proejktmuzyka.ui.screens.SearchScreen
import com.example.proejktmuzyka.ui.theme.ProejktmuzykaTheme
import com.example.proejktmuzyka.ui.viewmodel.SearchViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge() // ekran sięga pod paski systemowe
        setContent {
            ProejktmuzykaTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation() // główna nawigacja aplikacji
                }
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController() // kontroler nawigacji
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route // aktualna trasa

    val purple = Color(0xFF7C3AED)
    val showBottomBar = currentRoute == "search" || currentRoute == "saved" // pasek tylko na głównych ekranach

    // współdzielony VM żeby albumy były dostępne przy nawigacji
    val searchViewModel: SearchViewModel = viewModel()

    Scaffold(
        bottomBar = {
            if (showBottomBar) { // ukryj pasek na ekranach szczegółów
                NavigationBar(
                    containerColor = Color.White,
                    tonalElevation = 8.dp
                ) {
                    NavigationBarItem(
                        selected = currentRoute == "search",
                        onClick = {
                            navController.navigate("search") {
                                popUpTo("search") { inclusive = true } // czyść stos do search
                            }
                        },
                        icon = { Icon(Icons.Default.Search, contentDescription = "Szukaj") },
                        label = { Text("Szukaj", fontWeight = FontWeight.Medium) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = purple,
                            selectedTextColor = purple,
                            indicatorColor = purple.copy(alpha = 0.12f), // delikatne podświetlenie
                            unselectedIconColor = Color.Gray,
                            unselectedTextColor = Color.Gray
                        )
                    )
                    NavigationBarItem(
                        selected = currentRoute == "saved",
                        onClick = {
                            navController.navigate("saved") {
                                popUpTo("search") // wróć do search przy cofaniu
                            }
                        },
                        icon = { Icon(Icons.Default.Bookmark, contentDescription = "Ulubione") },
                        label = { Text("Ulubione", fontWeight = FontWeight.Medium) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = purple,
                            selectedTextColor = purple,
                            indicatorColor = purple.copy(alpha = 0.12f),
                            unselectedIconColor = Color.Gray,
                            unselectedTextColor = Color.Gray
                        )
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "search", // domyślny ekran startowy
            modifier = Modifier.padding(padding)
        ) {
            composable("search") {
                SearchScreen(navController = navController, vm = searchViewModel)
            }
            composable("saved") {
                SavedScreen(navController = navController)
            }
            composable(
                route = "detail/{trackId}",
                arguments = listOf(navArgument("trackId") { type = NavType.LongType }) // ID jako Long
            ) { backStackEntry ->
                val trackId = backStackEntry.arguments?.getLong("trackId") ?: 0L // fallback na 0
                DetailScreen(trackId = trackId, navController = navController)
            }
            composable(
                route = "album/{albumId}",
                arguments = listOf(navArgument("albumId") { type = NavType.LongType })
            ) { backStackEntry ->
                val albumId = backStackEntry.arguments?.getLong("albumId") ?: 0L
                val albumResults by searchViewModel.albumResults.collectAsState()
                val itunesAlbum = albumResults.find { it.collectionId == albumId } // szukamy albumu w wynikach
                AlbumDetailScreen(
                    albumId = albumId,
                    navController = navController,
                    itunesAlbum = itunesAlbum // null jeśli nie znaleziono
                )
            }
            composable(
                route = "saved_album/{albumId}",
                arguments = listOf(navArgument("albumId") { type = NavType.LongType })
            ) { backStackEntry ->
                val albumId = backStackEntry.arguments?.getLong("albumId") ?: 0L
                AlbumDetailScreen(
                    albumId = albumId,
                    navController = navController,
                    itunesAlbum = null // album z bazy lokalnej, nie z API
                )
            }
        }
    }
}