package com.clasxc.bookmarks.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {
    @Query("SELECT * FROM books ORDER BY title")
    fun observeAll(): Flow<List<Book>>

    @Query("SELECT * FROM books WHERE id = :id")
    fun observeById(id: Long): Flow<Book?>

    @Insert
    suspend fun insert(book: Book): Long

    @Delete
    suspend fun delete(book: Book)
}

@Dao
interface HistoryDao {
    @Query("SELECT * FROM history WHERE bookId = :bookId ORDER BY readingTime DESC, savedTime DESC")
    fun observeForBook(bookId: Long): Flow<List<HistoryEntry>>

    @Query("SELECT page FROM history WHERE bookId = :bookId ORDER BY readingTime DESC, savedTime DESC LIMIT 1")
    fun observeCurrentPage(bookId: Long): Flow<Int?>

    @Insert
    suspend fun insert(entry: HistoryEntry): Long

    @Query("DELETE FROM history WHERE id = :id")
    suspend fun deleteById(id: Long)
}