package com.example.currencyconverter.core.component

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp


object ExoraIcons {
    val Swap = line("Swap") {
        moveTo(4f, 8f); lineTo(20f, 8f); moveTo(16f, 4f); lineTo(20f, 8f); lineTo(16f, 12f)
        moveTo(20f, 16f); lineTo(4f, 16f); moveTo(8f, 12f); lineTo(4f, 16f); lineTo(8f, 20f)
    }
    val Search = line("Search") {
        moveTo(18f, 11f)
        arcTo(7f, 7f, 0f, true, true, 4f, 11f)
        arcTo(7f, 7f, 0f, true, true, 18f, 11f)
        moveTo(16f, 16f); lineTo(21f, 21f)
    }
    val Close = line("Close") {
        moveTo(6f, 6f); lineTo(18f, 18f); moveTo(18f, 6f); lineTo(6f, 18f)
    }
    val Chart = line("Chart") {
        moveTo(3f, 17f); lineTo(9f, 11f); lineTo(13f, 15f); lineTo(21f, 7f)
    }
    val Refresh = line("Refresh") {
        moveTo(20f, 12f)
        arcTo(8f, 8f, 0f, true, true, 17f, 5.8f)
        moveTo(17f, 2f); lineTo(17f, 6f); lineTo(13f, 6f)
    }
    val Back = line("Back") {
        moveTo(20f, 12f); lineTo(4f, 12f); moveTo(10f, 6f); lineTo(4f, 12f); lineTo(10f, 18f)
    }
    val Sun = line("Sun") {
        moveTo(16f, 12f)
        arcTo(4f, 4f, 0f, true, true, 8f, 12f)
        arcTo(4f, 4f, 0f, true, true, 16f, 12f)
        moveTo(12f, 2f); lineTo(12f, 5f); moveTo(12f, 19f); lineTo(12f, 22f)
        moveTo(2f, 12f); lineTo(5f, 12f); moveTo(19f, 12f); lineTo(22f, 12f)
        moveTo(5f, 5f); lineTo(7f, 7f); moveTo(17f, 17f); lineTo(19f, 19f)
        moveTo(19f, 5f); lineTo(17f, 7f); moveTo(7f, 17f); lineTo(5f, 19f)
    }
    val Moon = line("Moon") {
        moveTo(20f, 14f)
        arcTo(8.5f, 8.5f, 0f, true, true, 10f, 4f)
        arcTo(7f, 7f, 0f, false, false, 20f, 14f)
        close()
    }
    val Star = star("Star", filled = true)
    val StarOutline = star("StarOutline", filled = false)

    private fun builder(name: String) = ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f)

    private fun line(name: String, block: PathBuilder.() -> Unit) = builder(name).path(
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
        pathBuilder = block
    ).build()

    private fun star(name: String, filled: Boolean) = builder(name).path(
        fill = if (filled) SolidColor(Color.Black) else null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.6f,
        strokeLineJoin = StrokeJoin.Round
    ) {
        moveTo(12f, 3f); lineTo(14.7f, 8.8f); lineTo(21f, 9.6f); lineTo(16.4f, 14f)
        lineTo(17.6f, 20.3f); lineTo(12f, 17.2f); lineTo(6.4f, 20.3f); lineTo(7.6f, 14f)
        lineTo(3f, 9.6f); lineTo(9.3f, 8.8f); close()
    }.build()
}