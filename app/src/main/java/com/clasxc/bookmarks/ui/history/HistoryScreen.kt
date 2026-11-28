package com.clasxc.bookmarks.ui.history

import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.clasxc.bookmarks.data.AppDatabase
import com.clasxc.bookmarks.data.BookRepository
import com.clasxc.bookmarks.data.HistoryEntry
import com.clasxc.bookmarks.ui.common.ReadingTimeFields
import com.clasxc.bookmarks.ui.common.formatStamp
import com.clasxc.bookmarks.ui.theme.Ink500
import com.clasxc.bookmarks.ui.theme.Ink700
import com.clasxc.bookmarks.ui.theme.Paper200
import kotlinx.coroutines.launch

@Composable
fun HistoryScreen(bookId: Long, onBack: () -> Unit) {
    val context = LocalContext.current
    val repo = remember { BookRepository(AppDatabase.get(context)) }
    val entries by repo.observeHistory(bookId).collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var editing by remember { mutableStateOf<HistoryEntry?>(null) }

    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Ink700)
            }
            Text("Reading history", style = MaterialTheme.typography.headlineLarge)
        }

        Text(
            when (entries.size) {
                0 -> "No entries yet"
                1 -> "1 entry · tap to edit"
                else -> "${entries.size} entries · tap to edit"
            },
            style = MaterialTheme.typography.bodySmall,
            color = Ink500
        )

        Spacer(Modifier.height(16.dp))

        if (entries.isEmpty()) {
            Text(
                "Log a page on the book to see it here.",
                style = MaterialTheme.typography.bodyMedium,
                color = Ink700
            )
        } else {
            val latestId = entries.first().id
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(entries, key = { it.id }) { entry ->
                    EntryCard(
                        entry = entry,
                        isLatest = entry.id == latestId,
                        onClick = { editing = entry }
                    )
                }
            }
        }
    }

    editing?.let { entry ->
        EditEntryDialog(
            entry = entry,
            onDismiss = { editing = null },
            onSave = { page, time ->
                scope.launch { repo.updateEntry(entry.copy(page = page, readingTime = time)) }
                editing = null
            },
            onDelete = {
                scope.launch { repo.deleteEntry(entry) }
                editing = null
            }
        )
    }
}

@Composable
private fun EntryCard(entry: HistoryEntry, isLatest: Boolean, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, Paper200),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    "Page ${entry.page}",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Read ${formatStamp(entry.readingTime)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    "Saved ${formatStamp(entry.savedTime)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Ink500
                )
            }
            if (isLatest) {
                Text(
                    "Current",
                    style = MaterialTheme.typography.labelSmall,
                    color = Ink700,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun EditEntryDialog(
    entry: HistoryEntry,
    onDismiss: () -> Unit,
    onSave: (Int, Long) -> Unit,
    onDelete: () -> Unit
) {
    var pageText by remember { mutableStateOf(entry.page.toString()) }
    var readingTime by remember { mutableLongStateOf(entry.readingTime) }
    var confirmDelete by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit entry") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = pageText,
                    onValueChange = { pageText = it.filter(Char::isDigit) },
                    label = { Text("Page") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                ReadingTimeFields(
                    readingTime = readingTime,
                    onChange = { readingTime = it },
                    modifier = Modifier.fillMaxWidth()
                )
                TextButton(onClick = { confirmDelete = true }) {
                    Text("Delete entry", color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                pageText.toIntOrNull()?.let { onSave(it, readingTime) }
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete this entry?") },
            text = { Text("The book's current page will update from the entries that remain.") },
            confirmButton = { TextButton(onClick = onDelete) { Text("Delete") } },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } }
        )
    }
}