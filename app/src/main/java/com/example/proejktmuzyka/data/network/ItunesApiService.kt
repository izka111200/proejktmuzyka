package com.example.proejktmuzyka.data.network

import com.example.proejktmuzyka.data.model.ItunesAlbum
import com.example.proejktmuzyka.data.model.ItunesResponse
import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

interface ItunesApiService {

    @GET("search") // endpoint /search na iTunes API
    suspend fun search(
        @Query("term")   term: String,         // fraza wyszukiwania
        @Query("media")  media: String = "music", // szukamy tylko muzyki
        @Query("entity") entity: String = "song", // chcemy utwory
        @Query("limit")  limit: Int = 30          // max 30 wyników
    ): ItunesResponse

    @GET("search") // ten sam endpoint, ale po albumy
    suspend fun searchAlbums(
        @Query("term")   term: String,
        @Query("media")  media: String = "music",
        @Query("entity") entity: String = "album", // tym razem albumy
        @Query("limit")  limit: Int = 30
    ): AlbumSearchResponse

    @GET("lookup") // endpoint do pobierania szczegółów po ID
    suspend fun lookup(
        @Query("id") id: Long // id konkretnego utworu/albumu
    ): ItunesResponse
}

data class AlbumSearchResponse(
    @SerializedName("resultCount") val resultCount: Int,    // ile wyników zwróciło API
    @SerializedName("results") val results: List<ItunesAlbum> // lista albumów
)

object ItunesApi {
    private const val BASE_URL = "https://itunes.apple.com/" // bazowy URL iTunes

    val service: ItunesApiService by lazy { // tworzymy serwis tylko raz gdy potrzebny
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create()) // Gson do parsowania JSON
            .build()
            .create(ItunesApiService::class.java) // generujemy implementację interfejsu
    }
}