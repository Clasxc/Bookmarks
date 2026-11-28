package com.clasxc.bookmarks.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

data class BookWithProgress(
    val id: Long,
    val title: String,
    val author: String?,
    val coverPath: String?,
    val totalPages: Int?,
    val genre: String,
    val currentPage: Int?
)

@Dao
interface BookDao {
    @Query("SELECT * FROM books ORDER BY title")
    fun observeAll(): Flow<List<Book>>

    @Query("""
        SELECT b.id, b.title, b.author, b.coverPath, b.totalPages, b.genre,
               (SELECT h.page FROM history h WHERE h.bookId = b.id
                ORDER BY h.readingTime DESC, h.savedTime DESC LIMIT 1) AS currentPage
        FROM books b
        ORDER BY b.title
    """)
    fun observeWithProgress(): Flow<List<BookWithProgress>>

    @Query("SELECT * FROM books WHERE id = :id")
    fun observeById(id: Long): Flow<Book?>

    @Insert
    suspend fun insert(book: Book): Long

    @Delete
    suspend fun delete(book: Book)
    @Query("DELETE FROM books WHERE id = :bookId")
    suspend fun deleteById(bookId: Long)
}

@Dao
interface HistoryDao {
    @Query("SELECT * FROM history WHERE bookId = :bookId ORDER BY readingTime DESC, savedTime DESC")
    fun observeForBook(bookId: Long): Flow<List<HistoryEntry>>

    @Query("SELECT page FROM history WHERE bookId = :bookId ORDER BY readingTime DESC, savedTime DESC LIMIT 1")
    fun observeCurrentPage(bookId: Long): Flow<Int?>

    @Query("DELETE FROM history WHERE bookId = :bookId")
    suspend fun deleteAllForBook(bookId: Long)

    @Insert
    suspend fun insert(entry: HistoryEntry): Long

    @Update
    suspend fun update(entry: HistoryEntry)

    @Delete
    suspend fun delete(entry: HistoryEntry)
}