package com.clasxc.bookmarks.ui.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun SearchScreen(onBack: () -> Unit, vm: SearchViewModel = viewModel()) {
    var query by rememberSaveable { mutableStateOf("") }
    val results by vm.results.collectAsState()
    val status by vm.status.collectAsState()
    val loading by vm.loading.collectAsState()
    var added by remember { mutableStateOf<String?>(null) }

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
                Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    Text(r.title, style = MaterialTheme.typography.titleMedium)
                    r.author?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                    Text(
                        r.totalPages?.let { "$it pages" } ?: "Pages unknown",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Button(onClick = { vm.addResult(r) { added = r.title } }) {
                        Text("Add")
                    }
                }
                HorizontalDivider()
            }
        }
    }
}