package com.example.util

import android.util.Base64
import android.util.Log
import com.example.data.model.Book
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.nio.charset.StandardCharsets
import java.util.zip.Deflater
import java.util.zip.Inflater

object SyncTransferManager {
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
    private val bookListType = Types.newParameterizedType(List::class.java, Book::class.java)
    private val bookListAdapter = moshi.adapter<List<Book>>(bookListType)

    /**
     * Generates a compressed Base64 sync code containing the provided books.
     * Can be copied and pasted or shared to another phone.
     */
    fun exportBooksToSyncCode(books: List<Book>): String {
        return try {
            val sanitized = books.map { book ->
                var safeCover = book.coverUrl
                if (safeCover.startsWith("/") || safeCover.isBlank()) {
                    safeCover = "https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?q=80&w=600&auto=format&fit=crop"
                }
                book.copy(
                    coverUrl = safeCover,
                    pdfUrl = if (book.pdfUrl.startsWith("/")) "" else book.pdfUrl
                )
            }
            val json = bookListAdapter.toJson(sanitized)
            val inputBytes = json.toByteArray(StandardCharsets.UTF_8)
            
            // Compress with Deflater
            val deflater = Deflater(Deflater.BEST_COMPRESSION)
            deflater.setInput(inputBytes)
            deflater.finish()
            
            val outputBuffer = ByteArray(inputBytes.size + 1024)
            val compressedSize = deflater.deflate(outputBuffer)
            deflater.end()
            
            val compressedBytes = outputBuffer.copyOf(compressedSize)
            "KHITER_SYNC_" + Base64.encodeToString(compressedBytes, Base64.NO_WRAP or Base64.URL_SAFE)
        } catch (e: Exception) {
            Log.e("SyncTransferManager", "Export error", e)
            ""
        }
    }

    /**
     * Imports books from a compressed Base64 sync code generated on another phone.
     */
    fun importBooksFromSyncCode(code: String): List<Book> {
        return try {
            val cleanCode = code.trim().removePrefix("KHITER_SYNC_")
            val compressedBytes = Base64.decode(cleanCode, Base64.NO_WRAP or Base64.URL_SAFE)
            
            // Decompress with Inflater
            val inflater = Inflater()
            inflater.setInput(compressedBytes)
            
            val buffer = ByteArray(500 * 1024) // 500KB decompression buffer
            val decompressedSize = inflater.inflate(buffer)
            inflater.end()
            
            val json = String(buffer, 0, decompressedSize, StandardCharsets.UTF_8)
            bookListAdapter.fromJson(json) ?: emptyList()
        } catch (e: Exception) {
            Log.e("SyncTransferManager", "Import error", e)
            try {
                // Fallback direct JSON parsing
                val directDecoded = String(Base64.decode(code.trim().removePrefix("KHITER_SYNC_"), Base64.DEFAULT))
                bookListAdapter.fromJson(directDecoded) ?: emptyList()
            } catch (e2: Exception) {
                emptyList()
            }
        }
    }
}
