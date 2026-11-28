package com.clasxc.bookmarks.data

import kotlinx.coroutines.flow.Flow

class BookRepository(private val db: AppDatabase) {

    fun observeLibrary(): Flow<List<BookWithProgress>> =
        db.bookDao().observeWithProgress()

    fun observeBook(bookId: Long): Flow<Book?> =
        db.bookDao().observeById(bookId)

    fun observeCurrentPage(bookId: Long): Flow<Int?> =
        db.historyDao().observeCurrentPage(bookId)

    fun observeHistory(bookId: Long): Flow<List<HistoryEntry>> =
        db.historyDao().observeForBook(bookId)

    suspend fun savePage(bookId: Long, page: Int, readingTime: Long) {
        db.historyDao().insert(
            HistoryEntry(bookId = bookId, page = page, readingTime = readingTime)
        )
    }

    suspend fun updateEntry(entry: HistoryEntry) {
        db.historyDao().update(entry)
    }

    suspend fun deleteEntry(entry: HistoryEntry) {
        db.historyDao().delete(entry)
    }

    suspend fun resetProgress(bookId: Long) {
        db.historyDao().deleteAllForBook(bookId)
    }

    suspend fun deleteBook(bookId: Long) {
        db.bookDao().deleteById(bookId)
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

    // A book is a duplicate if its ISBN matches, or its title and author match ignoring case.
    suspend fun isDuplicate(r: SearchResult): Boolean {
        if (r.isbn != null && db.bookDao().countByIsbn(r.isbn) > 0) return true
        return db.bookDao().countByTitleAuthor(r.title, r.author.orEmpty()) > 0
    }

    // Returns false, and saves nothing, if the book is already in the list.
    suspend fun addFromSearch(r: SearchResult, description: String?): Boolean {
        if (isDuplicate(r)) return false
        db.bookDao().insert(
            Book(
                title = r.title,
                author = r.author,
                totalPages = r.totalPages,
                isbn = r.isbn,
                coverPath = r.coverUrl,
                rawSubjects = r.subjects.joinToString(","),
                genre = GenreMapper.map(r.subjects),
                description = description,
                source = "API"
            )
        )
        return true
    }
}