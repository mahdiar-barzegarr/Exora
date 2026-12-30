package com.example.currencyconverter.feature.details


import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.currencyconverter.core.component.ExoraIcons

@Composable
fun DetailsScreen(code: String, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().safeContentPadding().padding(16.dp)) {
        IconButton(onClick = onBack) { Icon(ExoraIcons.Back, contentDescription = "Back") }
        Text(code, style = MaterialTheme.typography.headlineSmall)
    }
}