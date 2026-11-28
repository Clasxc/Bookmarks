package com.clasxc.bookmarks.ui.discover

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.clasxc.bookmarks.data.GenreMapper
import com.clasxc.bookmarks.data.SearchResult
import com.clasxc.bookmarks.ui.common.CoverImage
import com.clasxc.bookmarks.ui.theme.Ink500
import com.clasxc.bookmarks.ui.theme.Ink700
import com.clasxc.bookmarks.ui.theme.Ink900
import com.clasxc.bookmarks.ui.theme.Paper200
import com.clasxc.bookmarks.ui.theme.Sage600

@Composable
fun DiscoverScreen(
    vm: DiscoverViewModel = viewModel(),
    onSearchClick: () -> Unit
) {
    val genre by vm.genre.collectAsState()
    val results by vm.results.collectAsState()
    val loading by vm.loading.collectAsState()
    val status by vm.status.collectAsState()
    val added by vm.added.collectAsState()

    Column(
        Modifier
            .fillMaxSize()
            .padding(start = 20.dp, end = 20.dp, top = 44.dp, bottom = 16.dp)
    ) {
        Text("Discover", style = MaterialTheme.typography.headlineLarge)
        Text(
            "Browse by genre",
            style = MaterialTheme.typography.bodySmall,
            color = Ink500
        )

        Spacer(Modifier.height(16.dp))

        OutlinedButton(
            onClick = onSearchClick,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.White,
                contentColor = Ink900
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Search online", fontWeight = FontWeight.SemiBold)
        }

        Spacer(Modifier.height(16.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(GenreMapper.GENRES) { g ->
                GenrePill(
                    label = g,
                    selected = g == genre,
                    onClick = { vm.selectGenre(g) }
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Text(
            genre.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = Ink500
        )

        status?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, style = MaterialTheme.typography.bodySmall, color = Ink700)
        }

        if (loading) {
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = Sage600,
                trackColor = Paper200
            )
        }

        Spacer(Modifier.height(12.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(results, key = { it.key }) { r ->
                DiscoverCard(
                    result = r,
                    isAdded = added.contains(r.key),
                    onAdd = { vm.add(r) }
                )
            }
        }
    }
}

@Composable
private fun GenrePill(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) Sage600 else Color.White,
        border = if (selected) null else BorderStroke(1.dp, Paper200)
    ) {
        Text(
            label,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) Color.White else Ink700,
            maxLines = 1
        )
    }
}

@Composable
private fun DiscoverCard(result: SearchResult, isAdded: Boolean, onAdd: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Paper200),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CoverImage(
                url = result.coverUrl,
                modifier = Modifier
                    .size(width = 56.dp, height = 80.dp)
                    .clip(RoundedCornerShape(12.dp))
            )

            Spacer(Modifier.width(14.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    result.title,
                    style = MaterialTheme.typography.titleMedium,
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
                Text(
                    result.totalPages?.let { "$it pages" } ?: "Pages unknown",
                    style = MaterialTheme.typography.labelMedium,
                    color = Ink500
                )
            }

            Spacer(Modifier.width(8.dp))

            if (isAdded) {
                Text(
                    "Added",
                    style = MaterialTheme.typography.labelLarge,
                    color = Sage600,
                    fontWeight = FontWeight.Bold
                )
            } else {
                Button(
                    onClick = onAdd,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = Sage600)
                ) {
                    Text("Add")
                }
            }
        }
    }
}