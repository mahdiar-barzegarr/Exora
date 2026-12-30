package com.example.currencyconverter.feature.market
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.currencyconverter.core.component.CurrencyRow
import com.example.currencyconverter.core.component.CurrencyRowSkeleton
import com.example.currencyconverter.core.component.EmptyState
import com.example.currencyconverter.core.component.ErrorState
import com.example.currencyconverter.core.component.ExoraIcons
import com.example.currencyconverter.core.component.ScreenContainer
import com.example.currencyconverter.core.designsystem.theme.Spacing
import com.example.currencyconverter.core.network.HttpClientFactory
import com.example.currencyconverter.data.repository.RatesRepositoryImpl
import com.example.currencyconverter.domain.model.Currency
import com.example.currencyconverter.domain.model.Rate
import com.example.currencyconverter.domain.model.remote.RatesApi
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.roundToLong
import kotlinx.coroutines.launch

@Composable
fun MarketScreen(
    onCurrencyClick: (Currency) -> Unit = {},
    viewModel: MarketViewModel = viewModel {
        MarketViewModel(RatesRepositoryImpl(RatesApi(HttpClientFactory.create())))
    }
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var searching by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    // USD is the base for every price, as in the design
    val usd = state.rates.firstOrNull { it.currency.name == "USD" }
    val pinned = state.pinnedRates.map { it.currency }.toSet()
    val results = state.rates.filter {
        it.currency.name.contains(query.trim(), ignoreCase = true) ||
                it.currency.displayName.contains(query.trim(), ignoreCase = true)
    }

    val row: @Composable (Rate, Boolean, Boolean) -> Unit = { rate, isPinned, iconBox ->
        val change = changeInUsd(rate, usd)
        CurrencyRow(
            code = rate.currency.name,
            name = rate.currency.displayName,
            price = formatPrice(rate, usd),
            change = change?.let(::formatChange),
            isUp = (change ?: 0.0) >= 0,
            isPinned = isPinned,
            onPinClick = { viewModel.togglePin(rate.currency) },
            onClick = { onCurrencyClick(rate.currency) },
            showIconBox = iconBox
        )
    }

    ScreenContainer { padding ->
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = padding,
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            item {
                TopBar(searching) {
                    searching = !searching
                    query = ""
                }
            }
            if (searching) {
                item { SearchInput(query) { query = it } }
            } else {
                item { HeaderCard(state.updatedAt, inUsd = usd != null) }
            }

            when {
                state.isLoading -> items(5) { CurrencyRowSkeleton() }
                state.rates.isEmpty() && state.error != null ->
                    item { ErrorState(message = state.error.orEmpty(), onRetry = viewModel::retry) }

                state.rates.isEmpty() ->
                    item { EmptyState(title = "No rates", message = "Nothing to show yet") }

                searching && results.isEmpty() ->
                    item { EmptyState(title = "No results", message = "Try another name or code") }

                searching -> items(results, key = { it.currency.name }) { rate ->
                    Column {
                        row(rate, rate.currency in pinned, false)
                        HorizontalDivider()
                    }
                }

                else -> {
                    if (state.error != null) item {
                        Text(
                            "Couldn't refresh. Showing older rates.",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    if (state.pinnedRates.isNotEmpty()) {
                        item {
                            SectionTitle("Pinned", action = "Edit favorites") {
                                // jumps to the full list, where stars add favorites
                                val index = 3 + state.pinnedRates.size +
                                        if (state.error != null) 1 else 0
                                scope.launch { listState.animateScrollToItem(index) }
                            }
                        }
                        items(state.pinnedRates, key = { it.currency.name }) { rate ->
                            Panel(Modifier.animateItem(), radius = 16) { row(rate, true, true) }
                        }
                    }
                    item { SectionTitle("All currencies") }
                    items(state.otherRates, key = { it.currency.name }) { rate ->
                        Column(Modifier.animateItem()) {
                            row(rate, false, false)
                            HorizontalDivider()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopBar(searching: Boolean, onSearchClick: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Surface(color = MaterialTheme.colorScheme.primary, shape = RoundedCornerShape(12.dp)) {
            Icon(ExoraIcons.Swap, contentDescription = null, Modifier.padding(8.dp).size(24.dp))
        }
        Spacer(Modifier.width(12.dp))
        Text(
            "Exora",
            Modifier.weight(1f),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        IconTile(
            icon = if (searching) ExoraIcons.Close else ExoraIcons.Search,
            label = if (searching) "Close search" else "Search",
            onClick = onSearchClick
        )
    }
}

@Composable
private fun IconTile(icon: ImageVector, label: String, onClick: () -> Unit) {
    Panel(radius = 14) {
        Box(Modifier.size(48.dp).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = label)
        }
    }
}

@Composable
private fun SearchInput(query: String, onChange: (String) -> Unit) {
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    OutlinedTextField(
        value = query,
        onValueChange = onChange,
        modifier = Modifier.fillMaxWidth().focusRequester(focus),
        placeholder = { Text("Search currency") },
        singleLine = true,
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
private fun Panel(modifier: Modifier = Modifier, radius: Int, content: @Composable () -> Unit) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(radius.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
        content = content
    )
}

@Composable
private fun HeaderCard(updatedAt: String?, inUsd: Boolean) {
    val uriHandler = LocalUriHandler.current
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val cyan = MaterialTheme.colorScheme.secondary

    Panel(Modifier.fillMaxWidth(), radius = 20) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                "Currency Market",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Exchange rates · value of each currency in " + if (inUsd) "USD" else "Toman",
                color = muted
            )
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Icon(ExoraIcons.Refresh, contentDescription = null, Modifier.size(16.dp), tint = cyan)
                Spacer(Modifier.width(6.dp))
                Text(
                    "Periodic refresh",
                    Modifier.weight(1f),
                    color = cyan,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    updatedAt?.let { "Updated $it UTC" } ?: "—",
                    color = muted,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            HorizontalDivider()
            Text(
                "Source: NerkhAra (nerkhara.com) · Tehran free market",
                Modifier.clickable { uriHandler.openUri("https://nerkhara.com") },
                color = muted,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String, action: String? = null, onAction: () -> Unit = {}) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text,
            Modifier.weight(1f),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        action?.let { TextButton(onClick = onAction) { Text(it, fontWeight = FontWeight.Bold) } }
    }
}

private fun formatPrice(rate: Rate, usd: Rate?): String =
    if (usd == null || usd.value == 0.0) {
        fixed(rate.value, 0) + " Toman"
    } else {
        val value = rate.value / usd.value
        fixed(value, if (value < 0.01) 6 else 4)
    }

private fun changeInUsd(rate: Rate, usd: Rate?): Double? {
    val own = rate.changePercent ?: return null
    if (usd == null) return own
    val base = usd.changePercent ?: return null
    return ((1 + own / 100) / (1 + base / 100) - 1) * 100
}

private fun formatChange(value: Double): String {
    val sign = if (value >= 0) "+" else "-"
    return sign + fixed(abs(value), 2) + "%"
}

private fun fixed(value: Double, decimals: Int): String {
    val factor = 10.0.pow(decimals).toLong()
    val scaled = (abs(value) * factor).roundToLong()
    val whole = (scaled / factor).toString().reversed().chunked(3).joinToString(",").reversed()
    if (decimals == 0) return whole
    return whole + "." + (scaled % factor).toString().padStart(decimals, '0')
}