package com.clasxc.bookmarks.ui.mylist

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.clasxc.bookmarks.data.AppDatabase
import com.clasxc.bookmarks.data.BookRepository
import com.clasxc.bookmarks.data.BookWithProgress
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
class MyListViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = BookRepository(AppDatabase.get(app))

    val books: StateFlow<List<BookWithProgress>> =
        repo.observeLibrary()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    fun deleteBook(bookId: Long) {
        viewModelScope.launch {
            repo.deleteBook(bookId)
        }
    }
}