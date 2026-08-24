package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.Book
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {
    @Query("SELECT * FROM books")
    fun getAllBooks(): Flow<List<Book>>

    @Query("SELECT * FROM books WHERE id = :id")
    suspend fun getBookById(id: String): Book?

    @Query("SELECT * FROM books WHERE shelf = :shelf")
    fun getBooksByShelf(shelf: String): Flow<List<Book>>

    @Query("SELECT * FROM books WHERE percentRead > 0 ORDER BY lastReadTimestamp DESC")
    fun getContinueReadingBooks(): Flow<List<Book>>

    @Query("SELECT * FROM books WHERE isDownloaded = 1")
    fun getDownloadedBooks(): Flow<List<Book>>

    @Query("SELECT * FROM books WHERE category = :category")
    fun getBooksByCategory(category: String): Flow<List<Book>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooks(books: List<Book>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBook(book: Book)

    @Update
    suspend fun updateBook(book: Book)

    @Query("UPDATE books SET currentPage = :page, percentRead = :percent, lastReadTimestamp = :timestamp WHERE id = :id")
    suspend fun updateReadingProgress(id: String, page: Int, percent: Int, timestamp: Long)

    @Query("UPDATE books SET shelf = :shelf WHERE id = :id")
    suspend fun updateShelf(id: String, shelf: String)

    @Query("UPDATE books SET isDownloaded = :isDownloaded WHERE id = :id")
    suspend fun updateDownloadStatus(id: String, isDownloaded: Boolean)

    @Query("DELETE FROM books WHERE id = :id")
    suspend fun deleteBook(id: String)
}
