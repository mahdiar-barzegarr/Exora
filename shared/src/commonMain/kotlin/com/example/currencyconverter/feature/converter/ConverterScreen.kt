package com.example.currencyconverter.feature


import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.currencyconverter.core.component.ExoraIcons
import com.example.currencyconverter.core.component.ScreenContainer
import com.example.currencyconverter.core.local.AppLanguage
import com.example.currencyconverter.core.local.S
import com.example.currencyconverter.core.local.subtitle
import com.example.currencyconverter.core.local.title
import com.example.currencyconverter.core.local.tr
import com.example.currencyconverter.domain.model.Currency
import com.example.currencyconverter.feature.converter.ConverterViewModel
import com.example.currencyconverter.feature.converter.CurrencySheet
import com.example.currencyconverter.feature.converter.convert
import com.example.currencyconverter.feature.market.MarketViewModel
import com.example.currencyconverter.feature.market.updatedText
import kotlin.math.roundToLong

private const val TOMAN_PER_TOMAN = 1.0
@Composable
fun ConverterScreen(
    marketViewModel: MarketViewModel,
    viewModel: ConverterViewModel = viewModel { ConverterViewModel() }
) {
    val market by marketViewModel.state.collectAsStateWithLifecycle()
    val state by viewModel.state.collectAsStateWithLifecycle()
    var pickingFrom by rememberSaveable { mutableStateOf<Boolean?>(null) }

    val toman = market.rates.associate { it.currency to it.value } + (Currency.IRR to TOMAN_PER_TOMAN)
    val currencies = listOf(Currency.IRR) + Currency.entries.filter { it != Currency.IRR && it in toman }

    val result = convert(state.amount.toDoubleOrNull() ?: 0.0, toman[state.from], toman[state.to])
    val unitRate = convert(1.0, toman[state.from], toman[state.to])

    var initialized by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!initialized) {
            viewModel.selectFrom(Currency.USD)
            viewModel.selectTo(Currency.IRR)
            viewModel.onAmountChange("1")
            initialized = true
        }
    }

    val colors = MaterialTheme.colorScheme
    val muted = colors.onSurfaceVariant

    ScreenContainer { padding ->
        LazyColumn(Modifier.fillMaxSize(), contentPadding = padding) {
            item {
                Text(
                    tr("Converter", "تبدیل ارز"),
                    Modifier.padding(vertical = 20.dp),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy((-10).dp)) {
                    ConverterCard {
                        Text(tr("Amount", "مقدار"), color = muted, style = MaterialTheme.typography.labelLarge)
                        AmountField(state.amount, viewModel::onAmountChange)
                        Row(
                            Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val presets = if (state.from == Currency.IRR) listOf("100000", "1000000", "10000000")
                            else listOf("1", "10", "100", "1000")
                            presets.forEach { preset ->
                                val selected = state.amount == preset
                                Surface(
                                    onClick = { viewModel.onAmountChange(preset) },
                                    shape = CircleShape,
                                    color = if (selected) colors.primary else colors.primary.copy(alpha = 0.12f),
                                    contentColor = if (selected) colors.onPrimary else colors.primary
                                ) {
                                    Text(
                                        formatAmount(preset.toDouble()),
                                        Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        HorizontalDivider(thickness = 2.dp, color = colors.primary)
                        CurrencySelector(tr("From", "از"), state.from) { pickingFrom = true }
                    }

                    Surface(
                        onClick = {
                            // نتیجه قبلی می‌شود مقدار جدید
                            viewModel.swap()
                            result?.let { viewModel.onAmountChange(plainAmount(it)) }
                        },
                        modifier = Modifier.size(52.dp).align(Alignment.CenterHorizontally).zIndex(1f),
                        shape = CircleShape,
                        color = colors.primary,
                        border = BorderStroke(4.dp, colors.background)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                ExoraIcons.Swap,
                                contentDescription = tr("Swap", "جابه‌جایی"),
                                modifier = Modifier.size(22.dp).rotate(90f),
                                tint = colors.onPrimary
                            )
                        }
                    }

                    ConverterCard {
                        CurrencySelector(tr("To", "به"), state.to) { pickingFrom = false }
                        Text(
                            tr("Converted amount", "مقدار تبدیل‌شده"),
                            color = muted,
                            style = MaterialTheme.typography.labelLarge
                        )
                        val number = result?.let(::formatAmount) ?: "—"
                        val unit = if (AppLanguage.isFa) state.to.title else state.to.label
                        Text(
                            "$number $unit",
                            color = colors.secondary,
                            style = if (number.length + unit.length > 16) MaterialTheme.typography.headlineMedium
                            else MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            item {
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = colors.surface
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (unitRate != null) {
                            // show the direction that gives a readable number
                            val forward = unitRate >= 1
                            val one = if (forward) state.from else state.to
                            val other = if (forward) state.to else state.from
                            val value = if (forward) unitRate else 1 / unitRate
                            Text(
                                "1 ${one.title} = ${formatAmount(value)} ${other.title}",
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            market.updatedAt?.let { updatedText(it) } ?: "—",
                            color = muted,
                            style = MaterialTheme.typography.bodySmall
                        )
                        if (market.error != null) {
                            Text(S.refreshFailed, color = colors.error, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }

    pickingFrom?.let { isFrom ->
        CurrencySheet(
            currencies = currencies,
            selected = if (isFrom) state.from else state.to,
            onSelect = {
                val newFrom = if (isFrom) it else if (it == state.from) state.to else state.from
                val newTo = if (!isFrom) it else if (it == state.to) state.from else state.to
                if (isFrom) viewModel.selectFrom(it) else viewModel.selectTo(it)
                // ۱ واحد ارز خارجی، یا معادل تومانی آن
                val amount = if (newFrom == Currency.IRR) toman[newTo]?.let(::plainAmount) ?: "1" else "1"
                viewModel.onAmountChange(amount)
                pickingFrom = null
            },
            onDismiss = { pickingFrom = null }
        )
    }
}


@Composable
private fun ConverterCard(content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) { content() }
    }
}

@Composable
private fun AmountField(amount: String, onChange: (String) -> Unit) {
    BasicTextField(
        value = amount,
        onValueChange = onChange,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        textStyle = MaterialTheme.typography.displaySmall.copy(
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold,
            textDirection = TextDirection.Ltr,
            textAlign = if (AppLanguage.isFa) TextAlign.Right else TextAlign.Left
        ),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        visualTransformation = ThousandsSeparator
    )
}

@Composable
private fun CurrencySelector(label: String, currency: Currency, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CurrencyIcon(currency)
        Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
            Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
            Text(currency.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(currency.subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        }
        Text("▾")
    }
}

@Composable
internal fun CurrencyIcon(currency: Currency) {
    Surface(
        modifier = Modifier.size(44.dp),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(currency.symbol, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
        }
    }
}

private object ThousandsSeparator : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        val whole = raw.indexOf('.').let { if (it < 0) raw.length else it }
        val commas = (1 until whole).filter { (whole - it) % 3 == 0 }
        val shown = buildString {
            raw.forEachIndexed { i, c ->
                if (i in commas) append(',')
                append(c)
            }
        }
        val mapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int) = offset + commas.count { it < offset }
            override fun transformedToOriginal(offset: Int) =
                offset - commas.indices.count { commas[it] + it < offset }
        }
        return TransformedText(AnnotatedString(shown), mapping)
    }
}

private fun plainAmount(value: Double): String {
    val decimals = if (value >= 1) 4 else 8
    var factor = 1L
    repeat(decimals) { factor *= 10 }
    val scaled = (value * factor).roundToLong()
    val text = "${scaled / factor}." + (scaled % factor).toString().padStart(decimals, '0')
    return text.trimEnd('0').trimEnd('.')
}

private fun formatAmount(value: Double): String {
    val decimals = when {
        value >= 1000 -> 0
        value >= 1 -> 2
        value >= 0.01 -> 4
        else -> 8
    }
    var factor = 1L
    repeat(decimals) { factor *= 10 }
    val scaled = (value * factor).roundToLong()
    val whole = (scaled / factor).toString().reversed().chunked(3).joinToString(",").reversed()
    val fraction = if (decimals == 0) "" else (scaled % factor).toString().padStart(decimals, '0').trimEnd('0')
    return if (fraction.isEmpty()) whole else "$whole.$fraction"
}