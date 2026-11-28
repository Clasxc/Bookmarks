package com.clasxc.bookmarks.ui.add

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.clasxc.bookmarks.data.AppDatabase
import com.clasxc.bookmarks.data.BookRepository
import kotlinx.coroutines.launch

class AddBookViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = BookRepository(AppDatabase.get(app))

    fun addBook(title: String, author: String?, totalPages: Int?, onDone: () -> Unit) {
        viewModelScope.launch {
            repo.addBook(title, author, totalPages)
            onDone()
        }
    }
}