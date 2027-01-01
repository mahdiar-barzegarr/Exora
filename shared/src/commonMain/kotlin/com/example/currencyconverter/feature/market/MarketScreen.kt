package com.example.currencyconverter.feature.market



import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.currencyconverter.core.local.AppLanguage
import com.example.currencyconverter.core.local.S
import com.example.currencyconverter.core.local.matches
import com.example.currencyconverter.core.local.subtitle
import com.example.currencyconverter.core.local.title
import com.example.currencyconverter.core.network.HttpClientFactory
import com.example.currencyconverter.core.theme.ThemeController
import com.example.currencyconverter.core.util.todayText
import com.example.currencyconverter.data.repository.RatesRepositoryImpl
import com.example.currencyconverter.domain.model.Currency
import com.example.currencyconverter.domain.model.Rate
import com.example.currencyconverter.domain.model.remote.RatesApi
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.roundToLong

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
    var showAll by rememberSaveable { mutableStateOf(false) }
    val usd = state.rates.firstOrNull { it.currency.name == "USD" }
    var heroName by rememberSaveable { mutableStateOf("USD") }
    val hero = state.rates.firstOrNull { it.currency.name == heroName } ?: usd
    val pinned = state.pinnedRates.map { it.currency }.toSet()
    val others = state.otherRates.filter { showAll || it.currency.main }
    val results = state.rates.filter { it.currency.matches(query) }

    val row: @Composable (Rate, Boolean, Boolean) -> Unit = { rate, isPinned, iconBox ->
        val change = rate.changePercent
        CurrencyRow(
            code = rate.currency.title,
            name = rate.currency.subtitle,
            symbol = rate.currency.symbol,
            price = formatToman(rate.value),
            usdPrice = formatUsd(rate, usd),
            change = change?.let(::formatChange),
            isUp = (change ?: 0.0) >= 0,
            isPinned = isPinned,
            onPinClick = { viewModel.togglePin(rate.currency) },
            onClick = { onCurrencyClick(rate.currency) },
            showIconBox = iconBox
        )
    }

    ScreenContainer { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = padding) {
            item {
                TopBar(searching = searching) {
                    searching = !searching
                    query = ""
                }
            }

            item {
                Box(Modifier.padding(vertical = Spacing.md)) {
                    if (searching) {
                        SearchInput(query, onChange = { query = it }, onClear = { query = "" })
                    } else if (hero != null) {
                        HeroCard(
                            rate = hero,
                            all = state.rates,
                            updatedAt = state.updatedAt,
                            onSelect = { heroName = it.currency.name },
                            onClick = { onCurrencyClick(hero.currency) }
                        )
                    }
                }
            }

            when {
                state.isLoading -> items(6) {
                    Box(Modifier.padding(bottom = 8.dp)) {
                        Panel(radius = 18) { CurrencyRowSkeleton() }
                    }
                }

                state.rates.isEmpty() && state.error != null ->
                    item { ErrorState(message = state.error.orEmpty(), onRetry = viewModel::retry) }

                state.rates.isEmpty() ->
                    item { EmptyState(title = S.emptyRatesTitle, message = S.emptyRatesMessage) }

                searching && results.isEmpty() ->
                    item { EmptyState(title = S.noResultsTitle, message = S.noResultsMessage) }

                searching -> itemsIndexed(results, key = { _, it -> it.currency.name }) { index, rate ->
                    GroupItem(index, results.lastIndex) { row(rate, rate.currency in pinned, true) }
                }

                else -> {
                    if (state.error != null) item {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                S.refreshFailed,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }

                    if (state.pinnedRates.isNotEmpty()) {
                        item { SectionTitle(S.pinned, hint = S.holdToUnpin) }
                        items(state.pinnedRates.chunked(2), key = { it.first().currency.name }) { pair ->
                            Row(
                                Modifier.padding(bottom = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                pair.forEach { rate ->
                                    PinnedCard(
                                        rate = rate,
                                        usd = usd,
                                        modifier = Modifier.weight(1f),
                                        onClick = { onCurrencyClick(rate.currency) },
                                        onUnpin = { viewModel.togglePin(rate.currency) }
                                    )
                                }
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }

                    item { SectionTitle(S.market) }
                    itemsIndexed(others, key = { _, it -> it.currency.name }) { index, rate ->
                        GroupItem(index, others.lastIndex, Modifier.animateItem()) {
                            row(rate, rate.currency in pinned, true)
                        }
                    }

                    if (state.otherRates.any { !it.currency.main }) item {
                        TextButton(
                            onClick = { showAll = !showAll },
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                        ) {
                            Text(if (showAll) S.showLess else S.showMore, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun TopBar(searching: Boolean, onSearchClick: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Surface(
            color = MaterialTheme.colorScheme.primary,
            shape = RoundedCornerShape(14.dp),
            shadowElevation = 4.dp
        ) {
            Icon(
                ExoraIcons.Swap,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.padding(10.dp).size(22.dp)
            )
        }
        Spacer(Modifier.width(14.dp))
        val (shamsi, miladi) = remember { todayText() }
        Column(Modifier.weight(1f)) {
            Text(
                S.appName,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold
            )
            Text(shamsi, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(miladi, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        LanguageButton()
        Spacer(Modifier.width(8.dp))
        IconTile(
            icon = if (ThemeController.isDark) ExoraIcons.Sun else ExoraIcons.Moon,
            label = if (ThemeController.isDark) S.lightTheme else S.darkTheme,
            onClick = ThemeController::toggle
        )
        Spacer(Modifier.width(8.dp))
        IconTile(
            icon = if (searching) ExoraIcons.Close else ExoraIcons.Search,
            label = if (searching) S.closeSearch else S.search,
            active = searching,
            onClick = onSearchClick
        )
    }
}

@Composable
private fun LanguageButton() {
    val isFa = AppLanguage.isFa
    Surface(
        onClick = { AppLanguage.isFa = !isFa },
        modifier = Modifier.size(44.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(if (isFa) "EN" else "فا", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun IconTile(icon: ImageVector, label: String, active: Boolean = false, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.size(44.dp),
        shape = CircleShape,
        color = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
        )
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                icon,
                contentDescription = label,
                tint = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun SearchInput(query: String, onChange: (String) -> Unit, onClear: () -> Unit) {
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    OutlinedTextField(
        value = query,
        onValueChange = onChange,
        modifier = Modifier
            .fillMaxWidth()
            .focusRequester(focus),
        placeholder = { Text(S.searchHint) },
        singleLine = true,
        leadingIcon = {
            Icon(ExoraIcons.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        },
        trailingIcon = {
            AnimatedVisibility(visible = query.isNotEmpty(), enter = fadeIn(), exit = fadeOut()) {
                Icon(
                    ExoraIcons.Close,
                    contentDescription = S.clear,
                    modifier = Modifier.clip(CircleShape).clickable(onClick = onClear).padding(8.dp)
                )
            }
        },
        shape = RoundedCornerShape(18.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f),
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface
        )
    )
}

@Composable
private fun HeroCard(
    rate: Rate,
    all: List<Rate>,
    updatedAt: String?,
    onSelect: (Rate) -> Unit,
    onClick: () -> Unit
) {
    var menu by remember { mutableStateOf(false) }
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val change = rate.changePercent

    TrendCard(change, Modifier.clip(RoundedCornerShape(24.dp)).clickable(onClick = onClick)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) {
                TextButton(onClick = { menu = true }) {
                    Text(rate.currency.title + "  ▾", fontWeight = FontWeight.Bold)
                }
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    all.forEach { item ->
                        DropdownMenuItem(
                            text = { Text(item.currency.title) },
                            onClick = {
                                onSelect(item)
                                menu = false
                            }
                        )
                    }
                }
            }
            change?.let { ChangeChip(formatChange(it), it >= 0) }
        }
        Text(
            formatToman(rate.value),
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            updatedAt?.let { updatedText(it) } ?: "—",
            color = muted,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PinnedCard(rate: Rate, usd: Rate?, modifier: Modifier, onClick: () -> Unit, onUnpin: () -> Unit) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .combinedClickable(onClick = onClick, onLongClick = onUnpin),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.18f))
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(rate.currency.title, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, maxLines = 2, minLines = 2)
            Text(rate.currency.subtitle, style = MaterialTheme.typography.labelSmall, color = muted)
            Text(formatToman(rate.value), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(formatUsd(rate, usd) ?: "—", style = MaterialTheme.typography.bodySmall, color = muted)
            rate.changePercent?.let { ChangeChip(formatChange(it), it >= 0) }
        }
    }
}

@Composable
private fun GroupItem(index: Int, lastIndex: Int, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val top = if (index == 0) 22.dp else 0.dp
    val bottom = if (index == lastIndex) 22.dp else 0.dp
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = top, topEnd = top, bottomStart = bottom, bottomEnd = bottom)
    ) {
        Column {
            content()
            if (index < lastIndex) HorizontalDivider(
                Modifier.padding(horizontal = 16.dp),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)
            )
        }
    }
}

@Composable
private fun Panel(
    modifier: Modifier = Modifier,
    radius: Int,
    borderColor: Color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(radius.dp),
        border = BorderStroke(1.dp, borderColor),
        content = content
    )
}

@Composable
private fun SectionTitle(text: String, hint: String? = null) {
    Row(
        Modifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp, top = 20.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        hint?.let {
            Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun formatToman(value: Double): String {
    val number = if (value < 100) "${(value * 10).toInt() / 10.0}"
    else value.toLong().toString().reversed().chunked(3).joinToString(",").reversed()
    return S.toman(number)
}

@Composable
fun updatedText(raw: String): String {
    val match = Regex("""(\d{1,2}):(\d{2})""").find(raw) ?: return S.updated(raw)
    val (h, m) = match.destructured

    val utcMinutes = h.toInt() * 60 + m.toInt()
    val iranMinutes = (utcMinutes + 210) % 1440 // UTC+3:30

    fun format(total: Int) =
        "${(total / 60).toString().padStart(2, '0')}:${(total % 60).toString().padStart(2, '0')}"

    val utc = format(utcMinutes)
    val iran = format(iranMinutes)

    return if (AppLanguage.isFa) "به‌روزرسانی: $iran ایران · $utc جهانی"
    else "Updated $iran Iran · $utc UTC"
}

private fun formatUsd(rate: Rate, usd: Rate?): String? {
    if (usd == null || usd.value == 0.0) return null
    val value = rate.value / usd.value
    return "$" + fixed(value, if (value < 0.01) 6 else 4)
}

private fun formatChange(value: Double): String {
    val sign = if (value >= 0) "+" else "-"
    return "\u200E" + sign + fixed(abs(value), 2) + "%"
}

private fun fixed(value: Double, decimals: Int): String {
    val factor = 10.0.pow(decimals).toLong()
    val scaled = (abs(value) * factor).roundToLong()
    val whole = (scaled / factor).toString().reversed().chunked(3).joinToString(",").reversed()
    if (decimals == 0) return whole
    return whole + "." + (scaled % factor).toString().padStart(decimals, '0')
}