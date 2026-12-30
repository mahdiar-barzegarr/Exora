package com.example.currencyconverter.core.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.currencyconverter.core.designsystem.theme.Spacing

@Composable
fun ScreenContainer(
    modifier: Modifier = Modifier,
    content: @Composable (PaddingValues) -> Unit,
) {
    BoxWithConstraints(
        modifier = modifier.fillMaxSize().safeDrawingPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        val horizontal = when {
            maxWidth < 600.dp -> Spacing.md
            maxWidth < 840.dp -> Spacing.xl
            else -> Spacing.xxl
        }
        Box(Modifier.widthIn(max = 840.dp).fillMaxSize()) {
            content(PaddingValues(horizontal = horizontal, vertical = Spacing.md))
        }
    }
}