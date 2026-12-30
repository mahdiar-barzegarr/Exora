package com.example.currencyconverter.feature.details


import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.currencyconverter.core.component.ErrorState
import com.example.currencyconverter.core.component.ExoraIcons
import com.example.currencyconverter.core.component.symbolOf
import com.example.currencyconverter.core.network.HttpClientFactory
import com.example.currencyconverter.data.remote.HistoryApi
import com.example.currencyconverter.data.remote.HistoryPoint
import com.example.currencyconverter.domain.model.Currency
import com.example.currencyconverter.feature.market.MarketViewModel
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.roundToLong

// history is daily, so there is no 24H range
private enum class Range(val label: String, val days: Int) {
    Week("7D", 7), Month("1M", 30), Quarter("3M", 90), Year("1Y", 365), All("ALL", Int.MAX_VALUE - 1)
}

@Composable
fun DetailsScreen(
    code: String,
    marketViewModel: MarketViewModel,
    onBack: () -> Unit,
    viewModel: DetailsViewModel = viewModel {
        DetailsViewModel(code, HistoryApi(HttpClientFactory.create()))
    }
) {
    val market by marketViewModel.state.collectAsStateWithLifecycle()
    val state by viewModel.state.collectAsStateWithLifecycle()
    var range by rememberSaveable { mutableStateOf(Range.Week) }

    val currency = Currency.fromId(code)
    val rate = market.rates.firstOrNull { it.currency == currency }
    val usd = market.rates.firstOrNull { it.currency.id == "usd" }
    val isPinned = rate != null && rate.currency in market.pinned
    val points = remember(state.points, range) { state.points.takeLast(range.days + 1) }

    val colors = MaterialTheme.colorScheme
    val muted = colors.onSurfaceVariant

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Panel(Modifier.size(48.dp).clickable(onClick = onBack)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(ExoraIcons.Back, contentDescription = "Back")
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "${symbolOf(code)} $code",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(rate?.currency?.displayName.orEmpty(), color = muted)
            }
            if (rate != null) {
                IconButton(onClick = { marketViewModel.togglePin(rate.currency) }) {
                    Icon(
                        if (isPinned) ExoraIcons.Star else ExoraIcons.StarOutline,
                        contentDescription = if (isPinned) "Unpin" else "Pin",
                        tint = if (isPinned) colors.primary else muted
                    )
                }
            }
        }

        Column {
            Text(
                rate?.let { grouped(it.value) } ?: "—",
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold
            )
            val inUsd = if (rate != null && usd != null && code != "USD" && usd.value > 0) {
                " · $" + decimal(rate.value / usd.value)
            } else ""
            Text("Toman per 1 $code$inUsd", color = muted)

            if (points.size > 1 && points.first().toman > 0) {
                val change = (points.last().toman / points.first().toman - 1) * 100
                val up = change >= 0
                Text(
                    (if (up) "▲ +" else "▼ -") + decimal(abs(change), 2) + "% over ${range.label}",
                    color = if (up) Color(0xFF2FD18B) else Color(0xFFFF6B7A)
                )
            }
        }

        when {
            state.isLoading -> Box(Modifier.fillMaxWidth().height(260.dp), Alignment.Center) {
                CircularProgressIndicator()
            }
            state.error != null ->
                ErrorState(message = state.error.orEmpty(), onRetry = viewModel::load)
            points.size < 2 -> Text("Not enough history yet", color = muted)
            else -> ChartCard(points)
        }

        Panel(Modifier.fillMaxWidth()) {
            Row(Modifier.padding(8.dp)) {
                Range.entries.forEach {
                    val selected = it == range
                    Surface(
                        onClick = { range = it },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) colors.primary else Color.Transparent,
                        contentColor = if (selected) colors.onPrimary else muted
                    ) {
                        Text(
                            it.label,
                            Modifier.padding(vertical = 12.dp),
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        if (points.size > 1) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Stat("Minimum", points.minOf { it.toman }, Modifier.weight(1f))
                Stat("Maximum", points.maxOf { it.toman }, Modifier.weight(1f))
            }
        }

        Text(
            (market.updatedAt?.let { "Updated $it UTC · " } ?: "") +
                    "Source: NerkhAra (nerkhara.com) · chart shows daily averages",
            color = muted,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun ChartCard(points: List<HistoryPoint>) {
    val shown = remember(points) {
        if (points.size <= 120) points
        else List(120) { points[it * (points.size - 1) / 119] }
    }
    var index by remember(shown) { mutableStateOf(shown.lastIndex) }
    val line = MaterialTheme.colorScheme.primary
    val dot = MaterialTheme.colorScheme.secondary
    val grid = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)

    Panel(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(
                "${shown[index].date} · ${grouped(shown[index].toman)} Toman",
                color = Color(0xFFF5B54A),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold
            )
            Canvas(Modifier.fillMaxWidth().height(200.dp).padding(vertical = 12.dp)) {
                val min = shown.minOf { it.toman }
                val span = (shown.maxOf { it.toman } - min).takeIf { it > 0 } ?: 1.0
                fun at(i: Int) = Offset(
                    size.width * i / shown.lastIndex,
                    (size.height * (0.95 - 0.9 * (shown[i].toman - min) / span)).toFloat()
                )
                repeat(4) {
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
                drawPath(area, line.copy(alpha = 0.15f))
                drawPath(path, line, style = Stroke(3.dp.toPx()))
                val p = at(index)
                drawLine(
                    grid.copy(alpha = 0.4f), Offset(p.x, 0f), Offset(p.x, size.height),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
                )
                drawCircle(dot, 6.dp.toPx(), p)
            }
            Slider(
                value = index.toFloat(),
                onValueChange = { index = it.roundToInt().coerceIn(0, shown.lastIndex) },
                valueRange = 0f..shown.lastIndex.toFloat()
            )
        }
    }
}

@Composable
private fun Stat(title: String, value: Double, modifier: Modifier) {
    Panel(modifier) {
        Column(Modifier.padding(16.dp)) {
            Text(title, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                grouped(value),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun Panel(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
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