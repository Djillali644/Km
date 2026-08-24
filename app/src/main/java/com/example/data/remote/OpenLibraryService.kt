package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

data class OpenLibrarySearchResponse(
    @Json(name = "numFound") val numFound: Int = 0,
    @Json(name = "docs") val docs: List<OpenLibraryDoc> = emptyList()
)

data class OpenLibraryDoc(
    @Json(name = "key") val key: String = "",
    @Json(name = "title") val title: String = "",
    @Json(name = "author_name") val authorName: List<String>? = null,
    @Json(name = "first_publish_year") val firstPublishYear: Int? = null,
    @Json(name = "cover_i") val coverI: Long? = null,
    @Json(name = "isbn") val isbn: List<String>? = null,
    @Json(name = "subject") val subject: List<String>? = null,
    @Json(name = "language") val language: List<String>? = null
) {
    fun getCoverUrl(): String {
        return if (coverI != null && coverI > 0) {
            "https://covers.openlibrary.org/b/id/$coverI-L.jpg"
        } else {
            "https://covers.openlibrary.org/b/id/10524458-L.jpg"
        }
    }
}

interface OpenLibraryApi {
    @GET("search.json")
    suspend fun searchBooks(
        @Query("q") query: String,
        @Query("limit") limit: Int = 20
    ): OpenLibrarySearchResponse

    companion object {
        private const val BASE_URL = "https://openlibrary.org/"

        fun create(): OpenLibraryApi {
            val okHttpClient = OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .build()

            val moshi = Moshi.Builder()
                .add(KotlinJsonAdapterFactory())
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(OpenLibraryApi::class.java)
        }
    }
}
