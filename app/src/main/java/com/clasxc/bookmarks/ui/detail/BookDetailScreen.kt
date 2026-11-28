package com.clasxc.bookmarks.ui.detail

import android.app.Application
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.clasxc.bookmarks.ui.common.CoverImage
import com.clasxc.bookmarks.ui.common.CoverViewer
import com.clasxc.bookmarks.ui.common.DescriptionBlock
import com.clasxc.bookmarks.ui.common.ReadingTimeFields
import com.clasxc.bookmarks.ui.theme.Ink500
import com.clasxc.bookmarks.ui.theme.Ink700
import com.clasxc.bookmarks.ui.theme.Paper100
import com.clasxc.bookmarks.ui.theme.Paper200
import com.clasxc.bookmarks.ui.theme.Sage600
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun BookDetailScreen(
    bookId: Long,
    onBack: () -> Unit,
    onHistory: () -> Unit,
    onDeleted: () -> Unit
) {
    val app = LocalContext.current.applicationContext as Application
    val vm: BookDetailViewModel = viewModel(
        key = "book-$bookId",
        factory = BookDetailViewModelFactory(app, bookId)
    )

    val book by vm.book.collectAsState()
    val current by vm.currentPage.collectAsState()

    // These survive recomposition and are NOT reset when a page is logged.
    var pageValue by rememberSaveable(bookId) { mutableStateOf<Int?>(null) }
    var pageText by rememberSaveable(bookId) { mutableStateOf("") }
    var readingTime by rememberSaveable(bookId) { mutableStateOf(System.currentTimeMillis()) }
    var confirmReset by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var showCover by remember { mutableStateOf(false) }
    var justLogged by remember { mutableStateOf(false) }

    // Load the saved page once, when it first arrives from the database.
    LaunchedEffect(current) {
        if (pageValue == null && current != null) {
            pageValue = current
            pageText = current.toString()
        }
    }

    // Show "Logged ✓" for 1.5 seconds, then go back to "Log".
    LaunchedEffect(justLogged) {
        if (justLogged) {
            delay(1500)
            justLogged = false
        }
    }

    val b = book
    if (b == null) {
        Text("Loading...", modifier = Modifier.padding(16.dp))
        return
    }

    val total = b.totalPages
    val shownPage = pageValue ?: 0
    val fraction = if (total != null && total > 0) {
        (shownPage.toFloat() / total).coerceIn(0f, 1f)
    } else 0f

    val animatedFraction by animateFloatAsState(
        targetValue = fraction,
        animationSpec = spring(dampingRatio = 0.9f, stiffness = 300f),
        label = "detailProgress"
    )

    // Press compression on the Log button, and a small swell on the page label.
    val logScale by animateFloatAsState(
        targetValue = if (justLogged) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.6f),
        label = "logScale"
    )
    val labelScale by animateFloatAsState(
        targetValue = if (justLogged) 1.06f else 1f,
        animationSpec = spring(dampingRatio = 0.5f),
        label = "labelScale"
    )

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Ink700)
            }
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onHistory) { Text("History") }
        }

        // Hero: cover, genre, title, author.
        Row(verticalAlignment = Alignment.Top) {
            b.coverPath?.let { url ->
                CoverImage(
                    url = url,
                    modifier = Modifier
                        .size(width = 96.dp, height = 136.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { showCover = true }
                )
                Spacer(Modifier.width(16.dp))
            }
            Column(Modifier.weight(1f)) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Paper100
                ) {
                    Text(
                        b.genre,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = Ink700
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    b.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                b.author?.let {
                    Text(
                        it,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Ink500
                    )
                }
            }
        }

        DescriptionBlock(b.description)

        // Logging card: page, progress, slider, date, time, and the Log button.
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "CURRENT PAGE",
                    style = MaterialTheme.typography.labelSmall,
                    color = Ink500
                )
                Text(
                    if (total != null) "Page $shownPage of $total" else "Page $shownPage",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.graphicsLayer {
                        scaleX = labelScale
                        scaleY = labelScale
                    }
                )

                if (total != null && total > 0) {
                    LinearProgressIndicator(
                        progress = { animatedFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp),
                        color = Sage600,
                        trackColor = Paper200
                    )

                    Slider(
                        value = shownPage.toFloat(),
                        onValueChange = {
                            val v = it.roundToInt()
                            pageValue = v
                            pageText = v.toString()
                        },
                        valueRange = 0f..total.toFloat(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                ReadingTimeFields(
                    readingTime = readingTime,
                    onChange = { readingTime = it },
                    modifier = Modifier.fillMaxWidth()
                )
                TextButton(onClick = { readingTime = System.currentTimeMillis() }) {
                    Text("Reset to current time")
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = pageText,
                        onValueChange = { input ->
                            pageText = input.filter { it.isDigit() }
                            pageText.toIntOrNull()?.let {
                                if (total == null || it <= total) pageValue = it
                            }
                        },
                        label = { Text("Page") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            pageValue?.let {
                                vm.savePage(it, readingTime)
                                justLogged = true
                            }
                        },
                        enabled = pageValue != null,
                        modifier = Modifier
                            .padding(start = 12.dp)
                            .graphicsLayer {
                                scaleX = logScale
                                scaleY = logScale
                            }
                    ) {
                        AnimatedContent(
                            targetState = justLogged,
                            transitionSpec = {
                                (fadeIn() + slideInVertically { it / 2 }) togetherWith
                                        (fadeOut() + slideOutVertically { -it / 2 })
                            },
                            label = "logLabel"
                        ) { logged ->
                            Text(if (logged) "Logged ✓" else "Log")
                        }
                    }
                }
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = { confirmReset = true }) {
                Text("Reset progress", color = MaterialTheme.colorScheme.error)
            }
            TextButton(onClick = { confirmDelete = true }) {
                Text("Delete book", color = MaterialTheme.colorScheme.error)
            }
        }
    }

    if (showCover) {
        b.coverPath?.let { CoverViewer(url = it, onDismiss = { showCover = false }) }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Reset progress?") },
            text = { Text("This deletes every history entry for this book and sets it back to page 0.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.resetProgress()
                    pageValue = 0
                    pageText = "0"
                    readingTime = System.currentTimeMillis()
                    confirmReset = false
                }) { Text("Reset") }
            },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text("Cancel") } }
        )
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete this book?") },
            text = { Text("The book and its entire reading history will be removed. This can't be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    vm.deleteBook(onDone = onDeleted)
                }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } }
        )
    }
}