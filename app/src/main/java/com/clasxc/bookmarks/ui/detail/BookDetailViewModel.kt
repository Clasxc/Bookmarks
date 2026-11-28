package com.clasxc.bookmarks.ui.detail

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.clasxc.bookmarks.data.AppDatabase
import com.clasxc.bookmarks.data.Book
import com.clasxc.bookmarks.data.BookRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.map

class BookDetailViewModel(app: Application, private val bookId: Long) : AndroidViewModel(app) {
    private val repo = BookRepository(AppDatabase.get(app))

    val book: StateFlow<Book?> =
        repo.observeBook(bookId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val currentPage: StateFlow<Int?> =
        repo.observeCurrentPage(bookId)
            .map { it ?: 0 }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    fun savePage(page: Int, readingTime: Long) {
        viewModelScope.launch {
            repo.savePage(bookId, page, readingTime)
        }
    }
    fun deleteBook(onDone: () -> Unit) {
        viewModelScope.launch {
            repo.deleteBook(bookId)
            onDone()
        }
    }
    fun resetProgress() {
        viewModelScope.launch {
            repo.resetProgress(bookId)
        }
    }
}

class BookDetailViewModelFactory(
    private val app: Application,
    private val bookId: Long
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        BookDetailViewModel(app, bookId) as T
}