package com.clasxc.bookmarks.ui.common

import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.clasxc.bookmarks.data.ConnStatus
import com.clasxc.bookmarks.ui.theme.Amber500
import com.clasxc.bookmarks.ui.theme.Emerald600
import com.clasxc.bookmarks.ui.theme.Rose600

@Composable
fun ConnectionStatusLine(status: ConnStatus, modifier: Modifier = Modifier) {
    val target = when (status) {
        ConnStatus.ONLINE -> Emerald600
        ConnStatus.LIMITED -> Amber500
        ConnStatus.OFFLINE -> Rose600
    }
    val color by animateColorAsState(
        targetValue = target,
        animationSpec = tween(300),
        label = "connectionColor"
    )
    val context = LocalContext.current

    Box(
        modifier
            .fillMaxWidth()
            .height(3.dp)
            .background(color)
            .clickable {
                val label = when (status) {
                    ConnStatus.ONLINE -> "Online"
                    ConnStatus.LIMITED -> "Limited"
                    ConnStatus.OFFLINE -> "Offline"
                }
                Toast.makeText(context, label, Toast.LENGTH_SHORT).show()
            }
    )
}