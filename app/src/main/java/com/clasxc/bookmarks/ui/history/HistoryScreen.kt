package com.clasxc.bookmarks.ui.history

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.clasxc.bookmarks.data.AppDatabase
import com.clasxc.bookmarks.data.BookRepository
import com.clasxc.bookmarks.data.HistoryEntry
import com.clasxc.bookmarks.ui.common.ReadingTimeFields
import com.clasxc.bookmarks.ui.common.formatStamp
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(bookId: Long, onBack: () -> Unit) {
    val context = LocalContext.current
    val repo = remember { BookRepository(AppDatabase.get(context)) }
    val entries by repo.observeHistory(bookId).collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var editing by remember { mutableStateOf<HistoryEntry?>(null) }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        TextButton(onClick = onBack) { Text("Back") }
        Text("History", style = MaterialTheme.typography.headlineSmall)
        Column(Modifier.height(8.dp)) {}

        if (entries.isEmpty()) {
            Text("No entries yet.")
        }

        LazyColumn {
            items(entries, key = { it.id }) { entry ->
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clickable { editing = entry }
                        .padding(vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text("Page ${entry.page}", style = MaterialTheme.typography.titleSmall)
                    Text("Read: ${formatStamp(entry.readingTime)}", style = MaterialTheme.typography.bodySmall)
                    Text("Saved: ${formatStamp(entry.savedTime)}", style = MaterialTheme.typography.bodySmall)
                }
                HorizontalDivider()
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