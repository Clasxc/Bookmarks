package com.clasxc.bookmarks

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.clasxc.bookmarks.data.ConnectionMonitor
import com.clasxc.bookmarks.ui.add.AddBookScreen
import com.clasxc.bookmarks.ui.common.ConnectionStatusLine
import com.clasxc.bookmarks.ui.detail.BookDetailScreen
import com.clasxc.bookmarks.ui.history.HistoryScreen
import com.clasxc.bookmarks.ui.mylist.MyListScreen
import com.clasxc.bookmarks.ui.search.SearchScreen
import com.clasxc.bookmarks.ui.theme.BookmarksTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ConnectionMonitor.start(this)

        setContent {
            BookmarksTheme {
                val connStatus by ConnectionMonitor.status.collectAsState()

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    var selectedId by rememberSaveable { mutableStateOf<Long?>(null) }
                    var showHistory by rememberSaveable { mutableStateOf(false) }
                    var showAdd by rememberSaveable { mutableStateOf(false) }
                    var showSearch by rememberSaveable { mutableStateOf(false) }

                    Column(Modifier.fillMaxSize().padding(innerPadding)) {
                        ConnectionStatusLine(status = connStatus)

                        Box(Modifier.weight(1f)) {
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
}