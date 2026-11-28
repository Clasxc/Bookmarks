package com.clasxc.bookmarks

import com.clasxc.bookmarks.ui.search.SearchScreen
import com.clasxc.bookmarks.ui.add.AddBookScreen
import androidx.activity.compose.BackHandler
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.clasxc.bookmarks.ui.detail.BookDetailScreen
import com.clasxc.bookmarks.ui.history.HistoryScreen
import com.clasxc.bookmarks.ui.mylist.MyListScreen
import com.clasxc.bookmarks.data.AppDatabase
import com.clasxc.bookmarks.data.Book
import kotlinx.coroutines.launch
import androidx.lifecycle.lifecycleScope
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.clasxc.bookmarks.ui.theme.BmarkProjectTheme
import kotlinx.coroutines.flow.first
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import com.clasxc.bookmarks.ui.detail.BookDetailScreen
import com.clasxc.bookmarks.ui.mylist.MyListScreen
import androidx.activity.compose.BackHandler
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import com.clasxc.bookmarks.ui.detail.BookDetailScreen
import com.clasxc.bookmarks.ui.history.HistoryScreen
import com.clasxc.bookmarks.ui.mylist.MyListScreen
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    var selectedId by rememberSaveable { mutableStateOf<Long?>(null) }
                    var showHistory by rememberSaveable { mutableStateOf(false) }
                    var showAdd by rememberSaveable { mutableStateOf(false) }
                    var showSearch by rememberSaveable { mutableStateOf(false) }

                    Box(Modifier.padding(innerPadding)) {
                        val id = selectedId
                        when {
                            showSearch -> {
                                BackHandler { showSearch = false }
                                SearchScreen(onBack = { showSearch = false })
                            }
                            showAdd -> {
                                BackHandler { showAdd = false }
                                AddBookScreen(
                                    onDone = { showAdd = false },
                                    onCancel = { showAdd = false }
                                )
                            }
                            id == null -> MyListScreen(
                                onBookClick = { selectedId = it },
                                onAddClick = { showAdd = true },
                                onSearchClick = { showSearch = true }
                            )
                            showHistory -> {
                                BackHandler { showHistory = false }
                                HistoryScreen(bookId = id, onBack = { showHistory = false })
                            }
                            else -> {
                                BackHandler { selectedId = null }
                                BookDetailScreen(
                                    bookId = id,
                                    onBack = { selectedId = null },
                                    onHistory = { showHistory = true },
                                    onDeleted = { selectedId = null }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    BmarkProjectTheme {
        Greeting("Android")
    }
}