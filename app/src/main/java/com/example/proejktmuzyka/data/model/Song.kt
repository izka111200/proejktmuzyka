package com.example.proejktmuzyka.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

// --- modele odpowiedzi z iTunes API ---

data class ItunesResponse(
    @SerializedName("resultCount") val resultCount: Int,       // liczba wyników
    @SerializedName("results") val results: List<ItunesTrack>  // lista utworów
)

data class ItunesTrack(
    @SerializedName("trackId")          val trackId: Long,
    @SerializedName("trackName")        val trackName: String?,       // nullable bo API może nie zwrócić
    @SerializedName("artistName")       val artistName: String?,
    @SerializedName("collectionName")   val collectionName: String?,  // nazwa albumu
    @SerializedName("artworkUrl100")    val artworkUrl100: String?,   // okładka 100x100
    @SerializedName("previewUrl")       val previewUrl: String?,      // 30s podgląd
    @SerializedName("primaryGenreName") val genre: String?            // gatunek muzyczny
)

data class ItunesAlbum(
    @SerializedName("collectionId")     val collectionId: Long,
    @SerializedName("collectionName")   val collectionName: String?,
    @SerializedName("artistName")       val artistName: String?,
    @SerializedName("artworkUrl100")    val artworkUrl100: String?,
    @SerializedName("primaryGenreName") val genre: String?,
    @SerializedName("trackCount")       val trackCount: Int?,     // liczba utworów w albumie
    @SerializedName("releaseDate")      val releaseDate: String?  // data wydania z API
)

// --- encje Room (lokalna baza danych) ---

@Entity(tableName = "saved_songs") // tabela dla zapisanych piosenek
data class Song(
    @PrimaryKey val trackId: Long, // unikalny klucz główny
    val trackName: String,
    val artistName: String,
    val collectionName: String,
    val artworkUrl: String,
    val previewUrl: String?,  // może być null gdy brak podglądu
    val genre: String?
)

@Entity(tableName = "saved_albums") // tabela dla zapisanych albumów
data class Album(
    @PrimaryKey val collectionId: Long,
    val collectionName: String,
    val artistName: String,
    val artworkUrl: String,
    val genre: String?,
    val trackCount: Int?,    // może być null gdy nieznana liczba
    val releaseDate: String?
)

// zamiana modelu API na encję Room przed zapisem do bazy
fun ItunesTrack.toSong() = Song(
    trackId        = trackId,
    trackName      = trackName ?: "Nieznany tytuł",
    artistName     = artistName ?: "Nieznany wykonawca",
    collectionName = collectionName ?: "",
    artworkUrl     = artworkUrl100 ?: "",
    previewUrl     = previewUrl,
    genre          = genre
)

// zamiana modelu albumu z API na encję Room
fun ItunesAlbum.toAlbum() = Album(
    collectionId   = collectionId,
    collectionName = collectionName ?: "Nieznany album",
    artistName     = artistName ?: "Nieznany wykonawca",
    artworkUrl     = artworkUrl100 ?: "",
    genre          = genre,
    trackCount     = trackCount,
    releaseDate    = releaseDate
)