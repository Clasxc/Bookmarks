package com.clasxc.bookmarks

import androidx.compose.runtime.remember
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.clasxc.bookmarks.data.ConnectionMonitor
import com.clasxc.bookmarks.ui.add.AddBookScreen
import com.clasxc.bookmarks.ui.common.ConnectionStatusLine
import com.clasxc.bookmarks.ui.detail.BookDetailScreen
import com.clasxc.bookmarks.ui.history.HistoryScreen
import com.clasxc.bookmarks.ui.mylist.MyListScreen
import com.clasxc.bookmarks.ui.search.SearchScreen
import com.clasxc.bookmarks.ui.theme.Ink500
import com.clasxc.bookmarks.ui.theme.Ink900
import com.clasxc.bookmarks.ui.theme.Paper100
import com.clasxc.bookmarks.ui.theme.Paper200
import com.clasxc.bookmarks.ui.theme.Sage600
import com.clasxc.bookmarks.ui.theme.BookmarksTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ConnectionMonitor.start(this)

        setContent {
            BookmarksTheme {
                val connStatus by ConnectionMonitor.status.collectAsState()

                var tab by rememberSaveable { mutableStateOf(0) } // 0 = My List, 1 = Discover
                var selectedId by rememberSaveable { mutableStateOf<Long?>(null) }
                var showHistory by rememberSaveable { mutableStateOf(false) }
                var showAdd by rememberSaveable { mutableStateOf(false) }
                var showSearch by rememberSaveable { mutableStateOf(false) }
                var showScan by remember { mutableStateOf(false) }

                // The bottom bar shows only on the two primary tabs, as in the design.
                val showBottomBar = selectedId == null && !showAdd && !showSearch

                BackHandler(enabled = selectedId == null && tab == 1) { tab = 0 }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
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
                                id == null && tab == 1 -> DiscoverPlaceholder()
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

                        if (showBottomBar) {
                            BottomBar(
                                tab = tab,
                                onTab = { tab = it },
                                onScan = { showScan = true }
                            )
                        }
                    }
                }

                if (showScan) {
                    AlertDialog(
                        onDismissRequest = { showScan = false },
                        title = { Text("ISBN scanner") },
                        text = { Text("Camera scanning is the next step. The button is in place.") },
                        confirmButton = {
                            TextButton(onClick = { showScan = false }) { Text("OK") }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun BottomBar(tab: Int, onTab: (Int) -> Unit, onScan: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        NavItem(
            label = "My List",
            icon = Icons.Default.Home,
            selected = tab == 0,
            modifier = Modifier.weight(1f),
            onClick = { onTab(0) }
        )

        ScanPill(
            onClick = onScan,
            modifier = Modifier.weight(1f)
        )

        NavItem(
            label = "Discover",
            icon = Icons.Default.Search,
            selected = tab == 1,
            modifier = Modifier.weight(1f),
            onClick = { onTab(1) }
        )
    }
}

@Composable
private fun NavItem(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val tint = if (selected) Sage600 else Ink500
    Column(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
        Spacer(Modifier.size(2.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

@Composable
private fun ScanPill(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier
            .clip(RoundedCornerShape(50))
            .background(Paper100)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text("Scan", style = MaterialTheme.typography.labelLarge, color = Ink900)
        Spacer(Modifier.width(8.dp))
        Text(
            "SOON",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF92400E),
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(Color(0xFFFDEED0))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun DiscoverPlaceholder() {
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Text("Discover", style = MaterialTheme.typography.headlineLarge, color = Ink900)
        Text(
            "Browse by genre. Coming in the next step.",
            style = MaterialTheme.typography.bodySmall,
            color = Ink500
        )
    }
}