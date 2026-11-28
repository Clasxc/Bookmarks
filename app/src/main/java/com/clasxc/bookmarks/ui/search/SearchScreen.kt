package com.clasxc.bookmarks.ui.search

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.clasxc.bookmarks.ui.common.CoverImage
import com.clasxc.bookmarks.ui.common.CoverViewer

@Composable
fun SearchScreen(
    onBack: () -> Unit,
    initialQuery: String? = null,
    vm: SearchViewModel = viewModel()
) {
    var query by rememberSaveable { mutableStateOf("") }
    val results by vm.results.collectAsState()
    val status by vm.status.collectAsState()
    val loading by vm.loading.collectAsState()
    val descriptions by vm.descriptions.collectAsState()
    val loadingDescriptions by vm.loadingDescriptions.collectAsState()
    val expanded by vm.expanded.collectAsState()
    var added by remember { mutableStateOf<String?>(null) }
    var viewerUrl by remember { mutableStateOf<String?>(null) }

    // A scanned ISBN fills the box and searches straight away.
    LaunchedEffect(initialQuery) {
        if (!initialQuery.isNullOrBlank()) {
            query = initialQuery
            vm.search(initialQuery)
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = onBack) { Text("Back") }
        Text("Search Open Library", style = MaterialTheme.typography.headlineSmall)

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Title, author or ISBN") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { vm.search(query) }),
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = { vm.search(query) },
            enabled = !loading && query.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (loading) "Searching..." else "Search")
        }

        status?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
        added?.let { Text("Added: $it", style = MaterialTheme.typography.bodyMedium) }

        LazyColumn {
            items(results, key = { it.key }) { r ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    CoverImage(
                        url = r.coverUrl,
                        modifier = Modifier
                            .size(width = 48.dp, height = 68.dp)
                            .clickable { viewerUrl = r.coverUrl }
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(r.title, style = MaterialTheme.typography.titleMedium)
                        r.author?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                        Text(
                            r.totalPages?.let { "$it pages" } ?: "Pages unknown",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            "ISBN: ${r.isbn ?: "none listed"}",
                            style = MaterialTheme.typography.bodySmall
                        )

                        val isOpen = expanded.contains(r.key)
                        val isLoading = loadingDescriptions.contains(r.key)
                        TextButton(onClick = { vm.toggleDescription(r) }) {
                            Text(
                                when {
                                    isLoading -> "Loading description..."
                                    isOpen -> "Hide description"
                                    else -> "Read description"
                                }
                            )
                        }

                        if (isOpen && !isLoading) {
                            val text = descriptions[r.key].orEmpty()
                            Text(
                                text.ifBlank { "No description available." },
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }

                        Button(onClick = { vm.addResult(r) { added = r.title } }) {
                            Text("Add")
                        }
                    }
                }
                HorizontalDivider()
            }
        }
    }

    viewerUrl?.let { url ->
        CoverViewer(url = url, onDismiss = { viewerUrl = null })
    }
}