package com.clasxc.bookmarks.data

import kotlinx.coroutines.flow.Flow

class BookRepository(private val db: AppDatabase) {
    fun observeLibrary(): Flow<List<BookWithProgress>> =
        db.bookDao().observeWithProgress()

    fun observeBook(bookId: Long): Flow<Book?> =
        db.bookDao().observeById(bookId)

    fun observeCurrentPage(bookId: Long): Flow<Int?> =
        db.historyDao().observeCurrentPage(bookId)

    suspend fun savePage(bookId: Long, page: Int, readingTime: Long = System.currentTimeMillis()) {
        db.historyDao().insert(
            HistoryEntry(bookId = bookId, page = page, readingTime = readingTime)
        )
    }
}