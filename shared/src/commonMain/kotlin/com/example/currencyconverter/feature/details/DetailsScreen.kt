package com.example.currencyconverter.feature.details


import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.currencyconverter.core.component.ExoraIcons
import com.example.currencyconverter.core.local.S
import com.example.currencyconverter.core.local.subtitle
import com.example.currencyconverter.core.local.title
import com.example.currencyconverter.core.local.tr
import com.example.currencyconverter.core.network.HttpClientFactory
import com.example.currencyconverter.data.remote.HistoryApi
import com.example.currencyconverter.data.remote.HistoryPoint
import com.example.currencyconverter.domain.model.Currency
import com.example.currencyconverter.feature.market.ChangeChip
import com.example.currencyconverter.feature.market.MarketViewModel
import com.example.currencyconverter.feature.market.TrendCard
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.roundToLong

private val Up = Color(0xFF12B76A)
private val Down = Color(0xFFF04461)

private enum class Range(val en: String, val fa: String, val days: Int) {
    Week("7D", "۷ روز", 7), Month("1M", "۱ ماه", 30), Quarter("3M", "۳ ماه", 90),
    Year("1Y", "۱ سال", 365), All("ALL", "همه", Int.MAX_VALUE - 1)
}

@Composable
fun DetailsScreen(
    code: String,
    marketViewModel: MarketViewModel,
    onBack: () -> Unit,
    viewModel: DetailsViewModel = viewModel {
        DetailsViewModel(Currency.valueOf(code).id, HistoryApi(HttpClientFactory.create()))
    }
) {
    val market by marketViewModel.state.collectAsStateWithLifecycle()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val currency = Currency.valueOf(code)
    var range by rememberSaveable { mutableStateOf(Range.Week) }

    val rate = market.rates.firstOrNull { it.currency == currency }
    val usd = market.rates.firstOrNull { it.currency == Currency.USD }
    val isPinned = currency in market.pinned
    val points = remember(state.points, range) { state.points.takeLast(range.days + 1) }
    val change =
        if (points.size > 1 && points.first().toman > 0) {
            (points.last().toman / points.first().toman - 1) * 100
        } else null
    val trend = if ((change ?: 0.0) >= 0) Up else Down

    val colors = MaterialTheme.colorScheme
    val muted = colors.onSurfaceVariant

    // همان درصدی که در صفحه مارکت نمایش داده می‌شود
    val current = rate?.changePercent

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // نوار بالا
        Row(verticalAlignment = Alignment.CenterVertically) {
            RoundButton(ExoraIcons.Back, S.back, colors.onSurface, onBack)
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(currency.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(currency.subtitle, color = muted, style = MaterialTheme.typography.bodySmall)
            }
            RoundButton(
                if (isPinned) ExoraIcons.Star else ExoraIcons.StarOutline,
                if (isPinned) S.unpin else S.pin,
                if (isPinned) colors.primary else muted
            ) { marketViewModel.togglePin(currency) }
        }

        TrendCard(current) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(42.dp)
                        .background(colors.primary.copy(alpha = 0.18f), CircleShape),
                    Alignment.Center
                ) {
                    Text(currency.symbol, color = colors.primary, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(12.dp))
                Text(S.currentPrice, Modifier.weight(1f), color = muted, style = MaterialTheme.typography.labelLarge)
                current?.let {
                    ChangeChip(
                        (if (it >= 0) "\u200E▲ +" else "\u200E▼ -") + decimal(abs(it), 2) + "%",
                        isUp = it >= 0
                    )
                }
            }

            Text(
                rate?.let { S.toman(grouped(it.value)) } ?: "—",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold
            )

            if (rate != null && usd != null && currency != Currency.USD && usd.value > 0) {
                Text("$" + decimal(rate.value / usd.value), color = muted, fontWeight = FontWeight.Medium)
            }
        }

        // کارت نمودار
        Card {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                when {
                    state.isLoading -> Box(Modifier.fillMaxWidth().height(240.dp), Alignment.Center) {
                        CircularProgressIndicator()
                    }
                    state.error != null || points.size < 2 ->
                        Box(Modifier.fillMaxWidth().height(160.dp), Alignment.Center) {
                            Text(S.noChart, color = muted)
                        }
                    else -> {
                        Chart(points, trend)
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .background(colors.surfaceVariant.copy(alpha = 0.4f), CircleShape)
                                .padding(4.dp)
                        ) {
                            Range.entries
                                .filter { it == Range.All || state.points.size > it.days }
                                .forEach {
                                    val selected = it == range
                                    Surface(
                                        onClick = { range = it },
                                        modifier = Modifier.weight(1f),
                                        shape = CircleShape,
                                        color = if (selected) colors.primary else Color.Transparent,
                                        contentColor = if (selected) colors.onPrimary else muted
                                    ) {
                                        Text(
                                            tr(it.en, it.fa),
                                            Modifier.padding(vertical = 10.dp),
                                            textAlign = TextAlign.Center,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                        }
                    }
                }
            }
        }

        // آمار بیشترین، کمترین و میانگین
        if (points.size > 1) {
            val min = points.minOf { it.toman }
            val max = points.maxOf { it.toman }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Stat(S.lowest, grouped(min), Down, Modifier.weight(1f))
                Stat(S.highest, grouped(max), Up, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Stat(S.average, grouped(points.sumOf { it.toman } / points.size), colors.primary, Modifier.weight(1f))
                val diff = points.last().toman - points.first().toman
                Stat(
                    S.difference,
                    (if (diff >= 0) "\u200E+" else "\u200E-") + grouped(abs(diff)),
                    trend,
                    Modifier.weight(1f)
                )
            }
        }

        Text(
            (market.updatedAt?.let { S.updated(it) + " · " } ?: "") + S.chartDaily,
            Modifier.fillMaxWidth(),
            color = muted,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun Chart(points: List<HistoryPoint>, color: Color) {
    val shown = remember(points) {
        if (points.size <= 120) points
        else List(120) { points[it * (points.size - 1) / 119] }
    }
    var index by remember(shown) { mutableStateOf(shown.lastIndex) }
    val grid = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
    val guide = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
    val surface = MaterialTheme.colorScheme.surface

    fun indexAt(x: Float, width: Int) =
        (x / width * shown.lastIndex).roundToInt().coerceIn(0, shown.lastIndex)

    Column {
        Text(
            S.toman(grouped(shown[index].toman)),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            shown[index].date,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall
        )
    }
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(200.dp)
            .pointerInput(shown) { detectTapGestures { index = indexAt(it.x, size.width) } }
            .pointerInput(shown) {
                detectHorizontalDragGestures { change, _ ->
                    index = indexAt(change.position.x, size.width)
                }
            }
    ) {
        val min = shown.minOf { it.toman }
        val span = (shown.maxOf { it.toman } - min).takeIf { it > 0 } ?: 1.0
        fun at(i: Int) = Offset(
            size.width * i / shown.lastIndex,
            (size.height * (0.92 - 0.84 * (shown[i].toman - min) / span)).toFloat()
        )
        repeat(3) {
            val y = size.height * (it + 1) / 4
            drawLine(grid, Offset(0f, y), Offset(size.width, y))
        }
        val path = Path().apply {
            moveTo(at(0).x, at(0).y)
            for (i in 1..shown.lastIndex) {
                val a = at(i - 1)
                val b = at(i)
                val mid = (a.x + b.x) / 2
                cubicTo(mid, a.y, mid, b.y, b.x, b.y)
            }
        }
        val area = Path().apply {
            addPath(path)
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        }
        drawPath(area, Brush.verticalGradient(listOf(color.copy(alpha = 0.28f), Color.Transparent)))
        drawPath(path, color, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
        val p = at(index)
        drawLine(
            guide, Offset(p.x, 0f), Offset(p.x, size.height),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
        )
        drawCircle(color.copy(alpha = 0.25f), 12.dp.toPx(), p)
        drawCircle(color, 6.dp.toPx(), p)
        drawCircle(surface, 3.dp.toPx(), p)
    }
}

@Composable
private fun RoundButton(icon: ImageVector, label: String, tint: Color, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.size(46.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
    ) {
        Box(contentAlignment = Alignment.Center) { Icon(icon, contentDescription = label, tint = tint) }
    }
}

@Composable
private fun Stat(title: String, value: String, accent: Color, modifier: Modifier) {
    Card(modifier) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(8.dp).background(accent, CircleShape))
                Spacer(Modifier.width(8.dp))
                Text(title, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun Card(modifier: Modifier = Modifier.fillMaxWidth(), content: @Composable () -> Unit) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
        content = content
    )
}

private fun grouped(value: Double): String =
    if (value < 100) decimal(value, 1)
    else value.roundToLong().toString().reversed().chunked(3).joinToString(",").reversed()

private fun decimal(value: Double, places: Int = 4): String {
    var factor = 1L
    repeat(places) { factor *= 10 }
    val scaled = (value * factor).roundToLong()
    return "${scaled / factor}." + (scaled % factor).toString().padStart(places, '0')
}