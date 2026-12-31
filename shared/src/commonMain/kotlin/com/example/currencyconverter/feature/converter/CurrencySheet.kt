package com.example.currencyconverter.feature.converter

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.currencyconverter.core.local.matches
import com.example.currencyconverter.core.local.subtitle
import com.example.currencyconverter.core.local.title
import com.example.currencyconverter.core.local.tr
import com.example.currencyconverter.domain.model.Currency
import com.example.currencyconverter.feature.CurrencyIcon

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencySheet(
    currencies: List<Currency>,
    selected: Currency,
    onSelect: (Currency) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }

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
                shape = RoundedCornerShape(16.dp)
            )
            LazyColumn {
                items(currencies.filter { it.matches(query) }, key = { it.name }) { currency ->
                    val isSelected = currency == selected
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(currency) }
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CurrencyIcon(currency)
                        Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                            Text(currency.title, fontWeight = FontWeight.Bold)
                            Text(
                                currency.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (isSelected) Text("✓", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}