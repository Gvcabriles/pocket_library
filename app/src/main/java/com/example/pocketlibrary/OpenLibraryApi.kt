package com.example.pocketlibrary

import retrofit2.http.GET
import retrofit2.http.Query

interface OpenLibraryApi {
    @GET("search.json?fields=key,title,author_name,first_publish_year, cover_i&limit=20 ")
    suspend fun searchBooks(@Query("q") query: String): SearchResponse

    data class SearchResponse (
        val docs: List<BookDoc>
    )

    data class  BookDoc(
        val title: String,
        val author_name: List<String>?,
        val first_publish_year: Int?,
        val cover_i: Int?
    )
}