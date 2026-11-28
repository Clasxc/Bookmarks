package com.clasxc.bookmarks.ui.mylist

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.clasxc.bookmarks.data.BookWithProgress
import com.clasxc.bookmarks.ui.common.CoverImage
import com.clasxc.bookmarks.ui.theme.Ink500
import com.clasxc.bookmarks.ui.theme.Ink700
import com.clasxc.bookmarks.ui.theme.Ink900
import com.clasxc.bookmarks.ui.theme.Paper100
import com.clasxc.bookmarks.ui.theme.Paper200
import com.clasxc.bookmarks.ui.theme.Sage600
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun MyListScreen(
    vm: MyListViewModel = viewModel(),
    onBookClick: (Long) -> Unit,
    onAddClick: () -> Unit,
    onSearchClick: () -> Unit
) {
    val books by vm.books.collectAsState()
    var toDelete by remember { mutableStateOf<BookWithProgress?>(null) }

    Column(
        Modifier
            .fillMaxSize()
            .padding(start = 20.dp, end = 20.dp, top = 44.dp, bottom = 16.dp)
    ) {
        Text(
            "My List",
            style = MaterialTheme.typography.headlineLarge
        )
        Text(
            "${books.size} ${if (books.size == 1) "book" else "books"} saved locally · Available offline",
            style = MaterialTheme.typography.bodySmall,
            color = Ink500
        )

        Spacer(Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = onAddClick,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White,
                    contentColor = Ink900
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Add manually", fontWeight = FontWeight.SemiBold)
            }

            Button(
                onClick = onSearchClick,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = Sage600),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
            ) {
                Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Search online", fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(Modifier.height(16.dp))

        if (books.isEmpty()) {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(top = 48.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Your shelf is empty",
                    style = MaterialTheme.typography.titleLarge,
                    color = Ink900
                )
                Text(
                    "Add a book manually or search online to start tracking.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Ink500
                )
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                itemsIndexed(books, key = { _, book -> book.id }) { index, book ->
                    EnterAnimated(index = index, modifier = Modifier.animateItem()) {
                        BookCard(
                            book = book,
                            onClick = { onBookClick(book.id) },
                            onDelete = { toDelete = book }
                        )
                    }
                }
            }
        }
    }

    toDelete?.let { book ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Delete \"${book.title}\"?") },
            text = { Text("The book and its entire reading history will be removed. This can't be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.deleteBook(book.id)
                    toDelete = null
                }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Cancel") } }
        )
    }
}

// Staggered entrance: each row rises and fades in, 35 ms after the one above it.
// Only the first 10 rows are staggered, so long shelves don't wait.
@Composable
private fun EnterAnimated(
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(minOf(index, 10) * 35L)
        shown = true
    }
    val progress by animateFloatAsState(
        targetValue = if (shown) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessLow),
        label = "enter"
    )
    Box(
        modifier.graphicsLayer {
            alpha = progress
            translationY = (1f - progress) * 12.dp.toPx()
        }
    ) {
        content()
    }
}

@Composable
private fun BookCard(
    book: BookWithProgress,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val total = book.totalPages ?: 0
    val current = book.currentPage ?: 0
    val fraction = if (total > 0) (current.toFloat() / total).coerceIn(0f, 1f) else 0f
    val percent = (fraction * 100).roundToInt()

    // Progress bar glides to the new value.
    val animatedFraction by animateFloatAsState(
        targetValue = fraction,
        animationSpec = tween(durationMillis = 700),
        label = "progress"
    )

    // Pulse: the card swells slightly when its page changes, but not on first draw.
    val pulse = remember { Animatable(1f) }
    var firstDraw by remember { mutableStateOf(true) }
    LaunchedEffect(current) {
        if (firstDraw) {
            firstDraw = false
        } else {
            pulse.animateTo(1.03f, tween(120))
            pulse.animateTo(1f, spring(dampingRatio = 0.5f))
        }
    }

    // Press feedback: the card shrinks slightly while it's held down.
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = tween(durationMillis = 120),
        label = "pressScale"
    )

    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Paper200),
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                val s = pressScale * pulse.value
                scaleX = s
                scaleY = s
            }
    ) {
        Row(
            Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CoverImage(
                url = book.coverPath,
                modifier = Modifier
                    .size(width = 56.dp, height = 80.dp)
                    .clip(RoundedCornerShape(12.dp))
            )

            Spacer(Modifier.width(14.dp))

            Column(Modifier.weight(1f)) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Paper100
                ) {
                    Text(
                        book.genre,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = Ink700,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(Modifier.height(6.dp))

                Text(
                    book.title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 18.sp,
                        lineHeight = 22.sp
                    ),
                    color = Ink900,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                book.author?.let {
                    Text(
                        it,
                        style = MaterialTheme.typography.bodySmall,
                        color = Ink500,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(Modifier.height(10.dp))

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        when {
                            total > 0 -> "Page $current of $total"
                            book.currentPage != null -> "Page $current"
                            else -> "No page yet"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = Ink700
                    )
                    if (total > 0) {
                        Text(
                            "${(animatedFraction * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = Sage600,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (total > 0) {
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { animatedFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp),
                        color = Sage600,
                        trackColor = Paper200
                    )
                }
            }

            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Delete ${book.title}",
                    tint = Ink500
                )
            }
        }
    }
}