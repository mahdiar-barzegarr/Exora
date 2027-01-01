package com.example.currencyconverter.feature.converter



import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.currencyconverter.core.local.matches
import com.example.currencyconverter.core.local.subtitle
import com.example.currencyconverter.core.local.title
import com.example.currencyconverter.core.local.tr
import com.example.currencyconverter.domain.model.Currency
import com.example.currencyconverter.feature.CurrencyIcon

private val recentCurrencies = mutableStateListOf<Currency>()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencySheet(
    currencies: List<Currency>,
    selected: Currency,
    onSelect: (Currency) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val colors = MaterialTheme.colorScheme
    val recents = recentCurrencies.filter { it in currencies }

    val pick: (Currency) -> Unit = {
        recentCurrencies.remove(it)
        recentCurrencies.add(0, it)
        while (recentCurrencies.size > 6) recentCurrencies.removeAt(recentCurrencies.lastIndex)
        onSelect(it)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(Modifier.fillMaxHeight(0.85f)) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                placeholder = { Text(tr("Search currency", "جستجوی ارز")) },
                singleLine = true,
                shape = RoundedCornerShape(18.dp)
            )

            if (query.isBlank() && recents.isNotEmpty()) {
                Row(
                    Modifier.fillMaxWidth().padding(start = 20.dp, end = 12.dp, top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(tr("Recent", "جست‌وجوهای اخیر"), Modifier.weight(1f), fontWeight = FontWeight.Bold)
                    TextButton(onClick = { recentCurrencies.clear() }) { Text(tr("Clear", "پاک کردن")) }
                }
                Row(
                    Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    recents.forEach { currency ->
                        Surface(
                            onClick = { pick(currency) },
                            shape = RoundedCornerShape(18.dp),
                            color = colors.primary.copy(alpha = 0.1f),
                            border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.25f))
                        ) {
                            Column(
                                Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                CurrencyIcon(currency)
                                Text(currency.title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            LazyColumn {
                items(currencies.filter { it.matches(query) }, key = { it.name }) { currency ->
                    val isSelected = currency == selected
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { pick(currency) }
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CurrencyIcon(currency)
                        Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                            Text(currency.title, fontWeight = FontWeight.Bold)
                            Text(currency.subtitle, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                        }
                        if (isSelected) Text("✓", color = colors.primary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}