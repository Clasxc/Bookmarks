package com.clasxc.bookmarks.ui.search

import androidx.compose.ui.unit.sp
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.clasxc.bookmarks.ui.common.CoverImage
import com.clasxc.bookmarks.ui.common.CoverViewer
import com.clasxc.bookmarks.ui.theme.Ink500
import com.clasxc.bookmarks.ui.theme.Ink700
import com.clasxc.bookmarks.ui.theme.Ink900
import com.clasxc.bookmarks.ui.theme.Paper200
import com.clasxc.bookmarks.ui.theme.Sage600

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
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Ink700)
            }
            Text(
                "Search online",
                style = MaterialTheme.typography.headlineLarge
            )
        }

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Title, author or ISBN") },
            singleLine = true,
            shape = RoundedCornerShape(50),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { vm.search(query) }),
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(10.dp))

        Button(
            onClick = { vm.search(query) },
            enabled = !loading && query.isNotBlank(),
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(containerColor = Sage600),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text(if (loading) "Searching..." else "Search", fontWeight = FontWeight.SemiBold)
        }

        if (loading) {
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = Sage600,
                trackColor = Paper200
            )
        }

        status?.let {
            Spacer(Modifier.height(10.dp))
            Text(it, style = MaterialTheme.typography.bodySmall, color = Ink700)
        }

        added?.let {
            Spacer(Modifier.height(10.dp))
            Text(
                "Added: $it",
                style = MaterialTheme.typography.bodySmall,
                color = Sage600,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(Modifier.height(12.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(results, key = { it.key }) { r ->
                ResultCard(
                    result = r,
                    isOpen = expanded.contains(r.key),
                    isLoading = loadingDescriptions.contains(r.key),
                    description = descriptions[r.key],
                    onCover = { viewerUrl = r.coverUrl },
                    onToggleDescription = { vm.toggleDescription(r) },
                    onAdd = { vm.addResult(r) { added = r.title } }
                )
            }
        }
    }

    viewerUrl?.let { url ->
        CoverViewer(url = url, onDismiss = { viewerUrl = null })
    }
}

@Composable
private fun ResultCard(
    result: com.clasxc.bookmarks.data.SearchResult,
    isOpen: Boolean,
    isLoading: Boolean,
    description: String?,
    onCover: () -> Unit,
    onToggleDescription: () -> Unit,
    onAdd: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = androidx.compose.ui.graphics.Color.White,
        border = BorderStroke(1.dp, Paper200),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                CoverImage(
                    url = result.coverUrl,
                    modifier = Modifier
                        .size(width = 56.dp, height = 80.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onCover)
                )

                Spacer(Modifier.width(14.dp))

                Column(Modifier.weight(1f)) {
                    Text(
                        result.title,
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp, lineHeight = 22.sp),
                        color = Ink900,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    result.author?.let {
                        Text(
                            it,
                            style = MaterialTheme.typography.bodySmall,
                            color = Ink500,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        listOfNotNull(
                            result.totalPages?.let { "$it pages" } ?: "Pages unknown",
                            "ISBN ${result.isbn ?: "none"}"
                        ).joinToString("  ·  "),
                        style = MaterialTheme.typography.labelMedium,
                        color = Ink500
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(onClick = onToggleDescription) {
                    Text(
                        when {
                            isLoading -> "Loading..."
                            isOpen -> "Hide description"
                            else -> "Read description"
                        },
                        color = Sage600
                    )
                }

                Button(
                    onClick = onAdd,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = Sage600)
                ) {
                    Text("Add")
                }
            }

            if (isOpen && !isLoading) {
                Spacer(Modifier.height(6.dp))
                Text(
                    description?.ifBlank { null } ?: "No description available.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Ink700
                )
            }
        }
    }
}