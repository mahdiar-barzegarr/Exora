package com.example.currencyconverter.core.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.currencyconverter.core.designsystem.theme.ExoraTheme

enum class DataStatus(val label: String) {
    Live("Live"), PeriodicRefresh("Periodic refresh"), Cached("Cached"), Offline("Offline")
}

@Composable
fun StatusBadge(status: DataStatus, modifier: Modifier = Modifier, detail: String? = null) {
    val color = when (status) {
        DataStatus.Live -> ExoraTheme.colors.up
        DataStatus.PeriodicRefresh -> ExoraTheme.colors.cyan
        DataStatus.Cached, DataStatus.Offline -> ExoraTheme.colors.warning
    }
    Text(
        text = "● ${status.label}" + (detail?.let { " · $it" } ?: ""),
        modifier = modifier,
        color = color,
        style = MaterialTheme.typography.labelLarge,
    )
}