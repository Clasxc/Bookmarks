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

    // Descriptions already fetched, keyed by result key. An empty string means none was found.
    private val _descriptions = MutableStateFlow<Map<String, String>>(emptyMap())
    val descriptions: StateFlow<Map<String, String>> = _descriptions

    private val _loadingDescriptions = MutableStateFlow<Set<String>>(emptySet())
    val loadingDescriptions: StateFlow<Set<String>> = _loadingDescriptions

    private val _expanded = MutableStateFlow<Set<String>>(emptySet())
    val expanded: StateFlow<Set<String>> = _expanded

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
                _descriptions.value = emptyMap()
                _expanded.value = emptySet()
                if (list.isEmpty()) _status.value = "No matches."
            } else {
                _results.value = emptyList()
                _status.value = "Couldn't reach Open Library. Try again, or add the book manually."
            }
            _loading.value = false
        }
    }

    fun toggleDescription(r: SearchResult) {
        val key = r.key
        if (_expanded.value.contains(key)) {
            _expanded.value = _expanded.value - key
            return
        }
        _expanded.value = _expanded.value + key

        if (_descriptions.value.containsKey(key)) return

        val work = r.workKey
        if (work == null) {
            _descriptions.value = _descriptions.value + (key to "")
            return
        }

        viewModelScope.launch {
            _loadingDescriptions.value = _loadingDescriptions.value + key
            val text = OpenLibrary.fetchDescription(work).orEmpty()
            _descriptions.value = _descriptions.value + (key to text)
            _loadingDescriptions.value = _loadingDescriptions.value - key
        }
    }

    // Uses the description already on screen. Fetches it only if the user never opened it.
    fun addResult(r: SearchResult, onDone: () -> Unit) {
        viewModelScope.launch {
            val description = descriptionFor(r)
            val added = repo.addFromSearch(r, description)
            if (added) {
                onDone()
            } else {
                _status.value = "\"${r.title}\" is already in My List."
            }
        }
    }

    private suspend fun descriptionFor(r: SearchResult): String? {
        _descriptions.value[r.key]?.let { return it.ifBlank { null } }
        val work = r.workKey ?: return null
        return OpenLibrary.fetchDescription(work)
    }
}