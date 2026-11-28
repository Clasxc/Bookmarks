package com.clasxc.bookmarks.data

import com.clasxc.bookmarks.ui.common.formatStamp
import kotlinx.coroutines.flow.Flow

class BookRepository(private val db: AppDatabase) {
    fun observeLibrary(): Flow<List<BookWithProgress>> =
        db.bookDao().observeWithProgress()

    suspend fun resetProgress(bookId: Long) {
        db.historyDao().deleteAllForBook(bookId)
    }
    suspend fun addBook(title: String, author: String?, totalPages: Int?): Long =
        db.bookDao().insert(
            Book(
                title = title.trim(),
                author = author?.trim()?.ifBlank { null },
                totalPages = totalPages,
                source = "MANUAL"
            )
        )
    fun observeBook(bookId: Long): Flow<Book?> =
        db.bookDao().observeById(bookId)

    suspend fun deleteBook(bookId: Long) {
        db.bookDao().deleteById(bookId)
    }

    fun observeCurrentPage(bookId: Long): Flow<Int?> =
        db.historyDao().observeCurrentPage(bookId)

    fun observeHistory(bookId: Long): Flow<List<HistoryEntry>> =
        db.historyDao().observeForBook(bookId)

    suspend fun savePage(bookId: Long, page: Int, readingTime: Long) {
        android.util.Log.d("BookTime", "Saving page=$page readingTime=$readingTime (${formatStamp(readingTime)})")
        db.historyDao().insert(
            HistoryEntry(bookId = bookId, page = page, readingTime = readingTime)
        )
    }
    suspend fun addFromSearch(r: SearchResult) {
        val description = r.workKey?.let { OpenLibrary.fetchDescription(it) }
        db.bookDao().insert(
            Book(
                title = r.title,
                author = r.author,
                totalPages = r.totalPages,
                isbn = r.isbn,
                coverPath = r.coverUrl,
                rawSubjects = r.subjects.joinToString(","),
                description = description,
                source = "API"
            )
        )
    }

    suspend fun updateEntry(entry: HistoryEntry) =
        db.historyDao().update(entry)

    suspend fun deleteEntry(entry: HistoryEntry) =
        db.historyDao().delete(entry)
}