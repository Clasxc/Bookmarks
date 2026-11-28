package com.clasxc.bookmarks.ui.detail

import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import android.app.Application
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlin.math.roundToInt
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableIntStateOf
import com.clasxc.bookmarks.data.Book
@Composable
fun BookDetailScreen(bookId: Long, onBack: () -> Unit) {
    val app = LocalContext.current.applicationContext as Application
    val vm: BookDetailViewModel = viewModel(
        key = "book-$bookId",
        factory = BookDetailViewModelFactory(app, bookId)
    )

    val book by vm.book.collectAsState()
    val current by vm.currentPage.collectAsState()

    val b = book ?: run {
        Text("Loading...", modifier = Modifier.padding(16.dp))
        return
    }

    val total = b.totalPages
    val shown = current ?: 0

    var pageValue by remember(current) { mutableIntStateOf(shown) }
    var pageText by remember(current) { mutableStateOf(shown.toString()) }

    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = onBack) { Text("Back") }

        Text(b.title, style = MaterialTheme.typography.headlineSmall)
        b.author?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }

        Text(
            if (total != null) "Page $shown of $total" else "Page $shown",
            style = MaterialTheme.typography.titleMedium
        )

        if (total != null && total > 0) {
            Slider(
                value = pageValue.toFloat(),
                onValueChange = {
                    pageValue = it.roundToInt()
                    pageText = pageValue.toString()
                },
                valueRange = 0f..total.toFloat(),
                onValueChangeFinished = { vm.savePage(pageValue) },
                modifier = Modifier.fillMaxWidth()
            )
        }

        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            OutlinedTextField(
                value = pageText,
                onValueChange = { input ->
                    pageText = input.filter { it.isDigit() }
                    pageText.toIntOrNull()?.let { if (total == null || it <= total) pageValue = it }
                },
                label = { Text("Page") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { vm.savePage(pageValue) }),
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = { vm.savePage(pageValue) },
                modifier = Modifier.padding(start = 12.dp)
            ) {
                Text("Save")
            }
        }
    }
}