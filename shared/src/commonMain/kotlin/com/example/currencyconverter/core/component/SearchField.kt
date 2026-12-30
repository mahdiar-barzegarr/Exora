package com.example.currencyconverter.core.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Search currency"
) {
    val iconColor = MaterialTheme.colorScheme.onSurfaceVariant
    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        shape = MaterialTheme.shapes.large,
        placeholder = { Text(placeholder) },
        leadingIcon = {
            Canvas(Modifier.size(20.dp)) {
                val stroke = 2.dp.toPx()
                drawCircle(iconColor, size.width * 0.32f, Offset(size.width * 0.42f, size.height * 0.42f), style = Stroke(stroke))
                drawLine(iconColor, Offset(size.width * 0.66f, size.height * 0.66f), Offset(size.width * 0.9f, size.height * 0.9f), stroke)
            }
        },
        trailingIcon = if (query.isNotEmpty()) {
            { IconButton(onClick = { onQueryChange("") }) { Text("✕") } }
        } else null,
        colors = TextFieldDefaults.colors(
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        )
    )
}