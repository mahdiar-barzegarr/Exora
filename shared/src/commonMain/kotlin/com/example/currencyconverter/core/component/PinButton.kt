package com.example.currencyconverter.core.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.graphicsLayer
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.currencyconverter.core.designsystem.theme.ExoraTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
fun PinButton(isPinned: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val scale = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()
    IconButton(
        onClick = {
            onClick()
            scope.launch {
                scale.animateTo(1.25f, spring())
                scale.animateTo(1f, spring())
            }
        },
        modifier = modifier.semantics { contentDescription = if (isPinned) "Unpin" else "Pin" },
    ) {
        Text(
            text = if (isPinned) "★" else "☆",
            color = if (isPinned) MaterialTheme.colorScheme.primary else ExoraTheme.colors.textMuted,
            modifier = Modifier.graphicsLayer { scaleX = scale.value; scaleY = scale.value },
        )
    }
}