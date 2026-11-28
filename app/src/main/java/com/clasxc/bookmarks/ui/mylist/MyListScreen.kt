package com.clasxc.bookmarks.ui.mylist

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.foundation.clickable
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.clasxc.bookmarks.data.BookWithProgress

@Composable
fun MyListScreen(
    vm: MyListViewModel = viewModel(),
    onBookClick: (Long) -> Unit,
    onAddClick: () -> Unit
) {
    val books by vm.books.collectAsState()

    Column(Modifier.fillMaxSize()) {
        Button(
            onClick = onAddClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text("+ Add your own book")
        }

        if (books.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No books yet.")
            }
        } else {
            LazyColumn(Modifier.fillMaxSize()) {
                items(books, key = { it.id }) { book ->
                    BookRow(book, onClick = { onBookClick(book.id) })
                }
            }
        }
    }
}
@Composable
private fun BookRow(book: BookWithProgress, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(width = 48.dp, height = 68.dp),
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {

        }

        Spacer(Modifier.width(16.dp))

        Column(Modifier.weight(1f)) {
            Text(book.title, style = MaterialTheme.typography.titleMedium)
            book.author?.let {
                Text(it, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.height(8.dp))

            val total = book.totalPages
            val current = book.currentPage
            if (total != null && total > 0) {
                val shown = current ?: 0
                Text(
                    "Page $shown of $total",
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { (shown.toFloat() / total).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Text(
                    current?.let { "Page $it" } ?: "No page yet",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}