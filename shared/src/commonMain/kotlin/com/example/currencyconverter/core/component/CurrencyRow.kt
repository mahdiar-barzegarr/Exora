package com.example.currencyconverter.core.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val Up = Color(0xFF2FD18B)
private val Down = Color(0xFFFF6B7A)

@Composable
fun CurrencyRow(
    code: String,
    name: String,
    price: String,
    change: String?,
    isUp: Boolean,
    isPinned: Boolean,
    onPinClick: () -> Unit,
    onClick: () -> Unit,
    tomanPrice: String? = null,
    modifier: Modifier = Modifier,
    showIconBox: Boolean = false
) {
    val colors = MaterialTheme.colorScheme
    val muted = colors.onSurfaceVariant

    Row(
        modifier.fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(start = if (showIconBox) 14.dp else 4.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(44.dp).then(
                if (showIconBox) Modifier.background(colors.background, RoundedCornerShape(12.dp))
                else Modifier
            ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                symbolOf(code),
                color = colors.secondary,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(code, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(name, color = muted, style = MaterialTheme.typography.bodySmall)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(price, style = MaterialTheme.typography.titleMedium)
            tomanPrice?.let { Text(it, color = muted, style = MaterialTheme.typography.bodySmall) }
            change?.let {
                val flat = it.all { c -> c in "+-0.%" }
                Text(
                    when {
                        flat -> "• 0.00%"
                        isUp -> "▲ $it"
                        else -> "▼ $it"
                    },
                    color = if (flat) muted else if (isUp) Up else Down,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
        IconButton(onClick = onPinClick) {
            Icon(
                if (isPinned) ExoraIcons.Star else ExoraIcons.StarOutline,
                contentDescription = if (isPinned) "Unpin $code" else "Pin $code",
                tint = if (isPinned) colors.primary else muted,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

private fun symbolOf(code: String) = when (code) {
    "USD" -> "\$"
    "EUR" -> "€"
    "GBP" -> "£"
    "TRY" -> "₺"
    "AED" -> "د.إ"
    "CAD" -> "C\$"
    "AUD" -> "A\$"
    "CHF" -> "Fr"
    "JPY", "CNY" -> "¥"
    "IRR" -> "﷼"
    else -> code.take(2)
}