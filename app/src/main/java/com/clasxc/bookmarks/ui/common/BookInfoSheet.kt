package com.clasxc.bookmarks.ui.common

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import com.clasxc.bookmarks.ui.theme.Ink500
import com.clasxc.bookmarks.ui.theme.Ink700

@Composable
fun DescriptionBlock(text: String?) {
    if (text.isNullOrBlank()) return
    var expanded by rememberSaveable { mutableStateOf(false) }

    // animateContentSize smooths the height change when the text grows or shrinks.
    Column(
        Modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = spring(dampingRatio = 0.9f))
    ) {
        Text(
            "About this book",
            style = MaterialTheme.typography.titleSmall,
            color = Ink500
        )
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            color = Ink700,
            maxLines = if (expanded) Int.MAX_VALUE else 4,
            overflow = TextOverflow.Ellipsis
        )
        TextButton(onClick = { expanded = !expanded }) {
            AnimatedContent(
                targetState = expanded,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "descLabel"
            ) { isOpen ->
                Text(
                    if (isOpen) "Show less" else "Show more",
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}