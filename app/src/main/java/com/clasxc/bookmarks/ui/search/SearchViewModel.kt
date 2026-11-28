package com.clasxc.bookmarks.ui.search

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.clasxc.bookmarks.data.AppDatabase
import com.clasxc.bookmarks.data.BookRepository
import com.clasxc.bookmarks.data.OpenLibrary
import com.clasxc.bookmarks.data.SearchResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SearchViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = BookRepository(AppDatabase.get(app))

    private val _results = MutableStateFlow<List<SearchResult>>(emptyList())
    val results: StateFlow<List<SearchResult>> = _results

    private val _status = MutableStateFlow<String?>(null)
    val status: StateFlow<String?> = _status

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private var lastRequestAt = 0L

    fun search(query: String) {
        val q = query.trim()
        if (q.length < 2) {
            _status.value = "Type at least 2 characters."
            return
        }
        val now = System.currentTimeMillis()
        if (now - lastRequestAt < 1_000) {
            _status.value = "Wait a second, then search again."
            return
        }
        lastRequestAt = now

        viewModelScope.launch {
            _loading.value = true
            _status.value = null
            val result = OpenLibrary.search(q)
            if (result.isSuccess) {
                val list = result.getOrDefault(emptyList())
                _results.value = list
                if (list.isEmpty()) _status.value = "No matches."
            } else {
                _results.value = emptyList()
                _status.value = "Couldn't reach Open Library. Try again, or add the book manually."
            }
            _loading.value = false
        }
    }

    fun addResult(r: SearchResult, onDone: () -> Unit) {
        viewModelScope.launch {
            repo.addFromSearch(r)
            onDone()
        }
    }
}