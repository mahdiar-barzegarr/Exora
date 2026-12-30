package com.example.currencyconverter.core.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun ErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = "Something went wrong"
) {
    EmptyState(title, message, modifier, actionLabel = "Retry", onAction = onRetry)
}