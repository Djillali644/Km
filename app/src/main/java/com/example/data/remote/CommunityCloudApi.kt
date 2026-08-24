package com.example.data.remote

import android.util.Log
import com.example.data.model.Book
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

class CommunityCloudApi(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .writeTimeout(10, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build(),
    private val moshi: Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()
) {
    private val bookListType = Types.newParameterizedType(List::class.java, Book::class.java)
    private val bookListAdapter = moshi.adapter<List<Book>>(bookListType)
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    // Global High-Availability Cloud Storage Mirrors
    private val kvdbEndpoint1 = "https://kvdb.io/4WvP5Hk7U3q89M2N8R6L1A/khiter_shared_books"
    private val kvdbEndpoint2 = "https://kvdb.io/A8vK9Lm2P4q7Nx1Z6Tb0Y3/khiter_shared_books"
    private val jsonBlobEndpoint = "https://jsonblob.com/api/jsonBlob/1342898948777123840"
    private val npointEndpoint = "https://api.npoint.io/08129528d227f6e47087"

    suspend fun getCommunityBooks(): List<Book> = withContext(Dispatchers.IO) {
        val collectedBooks = mutableMapOf<String, Book>()

        coroutineScope {
            val deferreds = listOf(
                async { fetchFromKvdb(kvdbEndpoint1) },
                async { fetchFromKvdb(kvdbEndpoint2) },
                async { fetchFromJsonBlob(jsonBlobEndpoint) },
                async { fetchFromNpoint(npointEndpoint) }
            )

            val results = deferreds.awaitAll()
            for (bookList in results) {
                for (book in bookList) {
                    if (book.id.isNotBlank() && book.title.isNotBlank()) {
                        // Keep or replace with richer entry
                        val existing = collectedBooks[book.id]
                        if (existing == null || (!book.coverUrl.contains("unsplash") && existing.coverUrl.contains("unsplash"))) {
                            collectedBooks[book.id] = book
                        }
                    }
                }
            }
        }

        Log.d("CommunityCloudApi", "Total combined books from all cloud mirrors: ${collectedBooks.size}")
        return@withContext collectedBooks.values.toList()
    }

    suspend fun uploadCommunityBooks(books: List<Book>): Boolean = withContext(Dispatchers.IO) {
        if (books.isEmpty()) return@withContext true

        val sanitized = sanitizeBooksForCloud(books)
        val jsonPayload = try {
            bookListAdapter.toJson(sanitized)
        } catch (e: Exception) {
            Log.e("CommunityCloudApi", "JSON serialize error", e)
            return@withContext false
        }

        var anySuccess = false

        coroutineScope {
            val uploadTasks = listOf(
                async { pushToKvdb(kvdbEndpoint1, jsonPayload) },
                async { pushToKvdb(kvdbEndpoint2, jsonPayload) },
                async { pushToJsonBlob(jsonBlobEndpoint, jsonPayload) },
                async { pushToNpoint(npointEndpoint, jsonPayload) }
            )

            val results = uploadTasks.awaitAll()
            anySuccess = results.any { it }
        }

        Log.d("CommunityCloudApi", "Cloud sync push completed. At least one server updated: $anySuccess")
        return@withContext anySuccess
    }

    private fun fetchFromKvdb(url: String): List<Book> {
        return try {
            val request = Request.Builder()
                .url(url)
                .get()
                .header("Accept", "application/json")
                .build()
            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val body = response.body?.string()
                    if (!body.isNullOrBlank() && body != "null" && body.length > 5) {
                        return parseBooksJson(body)
                    }
                }
            }
            emptyList()
        } catch (e: Exception) {
            Log.w("CommunityCloudApi", "KVDB fetch failed ($url): ${e.message}")
            emptyList()
        }
    }

    private fun pushToKvdb(url: String, json: String): Boolean {
        return try {
            val body = json.toRequestBody(jsonMediaType)
            val request = Request.Builder()
                .url(url)
                .post(body)
                .build()
            client.newCall(request).execute().use { response ->
                response.isSuccessful
            }
        } catch (e: Exception) {
            Log.w("CommunityCloudApi", "KVDB push failed ($url): ${e.message}")
            false
        }
    }

    private fun fetchFromJsonBlob(url: String): List<Book> {
        return try {
            val request = Request.Builder()
                .url(url)
                .get()
                .header("Accept", "application/json")
                .build()
            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val body = response.body?.string()
                    if (!body.isNullOrBlank() && body.length > 5) {
                        return parseBooksJson(body)
                    }
                }
            }
            emptyList()
        } catch (e: Exception) {
            Log.w("CommunityCloudApi", "JSONBlob fetch failed: ${e.message}")
            emptyList()
        }
    }

    private fun pushToJsonBlob(url: String, json: String): Boolean {
        return try {
            val body = json.toRequestBody(jsonMediaType)
            val request = Request.Builder()
                .url(url)
                .put(body)
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .build()
            client.newCall(request).execute().use { response ->
                response.isSuccessful
            }
        } catch (e: Exception) {
            Log.w("CommunityCloudApi", "JSONBlob push failed: ${e.message}")
            false
        }
    }

    private fun fetchFromNpoint(url: String): List<Book> {
        return try {
            val request = Request.Builder()
                .url(url)
                .get()
                .build()
            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val body = response.body?.string()
                    if (!body.isNullOrBlank() && body.length > 5) {
                        return parseBooksJson(body)
                    }
                }
            }
            emptyList()
        } catch (e: Exception) {
            Log.w("CommunityCloudApi", "NPoint fetch failed: ${e.message}")
            emptyList()
        }
    }

    private fun pushToNpoint(url: String, json: String): Boolean {
        return try {
            val body = json.toRequestBody(jsonMediaType)
            val request = Request.Builder()
                .url(url)
                .post(body)
                .build()
            client.newCall(request).execute().use { response ->
                response.isSuccessful
            }
        } catch (e: Exception) {
            Log.w("CommunityCloudApi", "NPoint push failed: ${e.message}")
            false
        }
    }

    private fun sanitizeBooksForCloud(books: List<Book>): List<Book> {
        return books.map { book ->
            var safeCover = book.coverUrl
            if (safeCover.startsWith("/") || safeCover.isBlank()) {
                safeCover = "https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?q=80&w=600&auto=format&fit=crop"
            }
            book.copy(
                coverUrl = safeCover,
                pdfUrl = if (book.pdfUrl.startsWith("/")) "" else book.pdfUrl
            )
        }
    }

    private fun parseBooksJson(json: String): List<Book> {
        return try {
            bookListAdapter.fromJson(json) ?: emptyList()
        } catch (e: Exception) {
            try {
                val mapType = Types.newParameterizedType(Map::class.java, String::class.java, Book::class.java)
                val mapAdapter = moshi.adapter<Map<String, Book>>(mapType)
                val map = mapAdapter.fromJson(json)
                map?.values?.toList() ?: emptyList()
            } catch (e2: Exception) {
                Log.e("CommunityCloudApi", "JSON parse error: ${e2.message}")
                emptyList()
            }
        }
    }

    companion object {
        fun create(): CommunityCloudApi = CommunityCloudApi()
    }
}
