package com.clasxc.bookmarks.ui.discover

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.clasxc.bookmarks.data.AppDatabase
import com.clasxc.bookmarks.data.BookRepository
import com.clasxc.bookmarks.data.GenreMapper
import com.clasxc.bookmarks.data.OpenLibrary
import com.clasxc.bookmarks.data.SearchResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class DiscoverViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = BookRepository(AppDatabase.get(app))

    // Each genre maps to an Open Library subject term.
    private val subjects = mapOf(
        "Literary Fiction" to "fiction",
        "Sci-Fi & Fantasy" to "fantasy",
        "Mystery & Thriller" to "mystery",
        "Non-Fiction" to "nonfiction",
        "History & Biography" to "history",
        "Philosophy & Essays" to "philosophy",
        "Science & Tech" to "science",
        "Classics" to "classics"
    )

    // Results are kept per genre, so switching back to a genre makes no network call.
    private val cache = mutableMapOf<String, List<SearchResult>>()

    private val _genre = MutableStateFlow(GenreMapper.GENRES.first())
    val genre: StateFlow<String> = _genre

    private val _results = MutableStateFlow<List<SearchResult>>(emptyList())
    val results: StateFlow<List<SearchResult>> = _results

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _status = MutableStateFlow<String?>(null)
    val status: StateFlow<String?> = _status

    // Keys of results added during this session, so their buttons change to "Added".
    private val _added = MutableStateFlow<Set<String>>(emptySet())
    val added: StateFlow<Set<String>> = _added

    init {
        selectGenre(_genre.value)
    }

    fun selectGenre(name: String) {
        _genre.value = name
        _status.value = null

        val cached = cache[name]
        if (cached != null) {
            _results.value = cached
            return
        }

        val subject = subjects[name] ?: return
        viewModelScope.launch {
            _loading.value = true
            val result = OpenLibrary.searchBySubject(subject)
            if (result.isSuccess) {
                val list = result.getOrDefault(emptyList())
                cache[name] = list
                _results.value = list
                if (list.isEmpty()) _status.value = "No books found in this genre."
            } else {
                _results.value = emptyList()
                _status.value = "Couldn't reach Open Library. Try again later."
            }
            _loading.value = false
        }
    }

    fun add(r: SearchResult) {
        viewModelScope.launch {
            val description = r.workKey?.let { OpenLibrary.fetchDescription(it) }
            val added = repo.addFromSearch(r, description)
            if (added) {
                _added.value = _added.value + r.key
            } else {
                _status.value = "\"${r.title}\" is already in My List."
            }
        }
    }
}