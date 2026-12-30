package com.example.currencyconverter.core.util

import kotlin.math.abs
import kotlin.math.roundToLong

fun formatNumber(value: Double): String {
    val cents = (abs(value) * 100).roundToLong()
    val whole = (cents / 100).toString().reversed().chunked(3).joinToString(",").reversed()
    val fraction = (cents % 100).toString().padStart(2, '0')
    val sign = if (value < 0 && cents != 0L) "-" else ""
    return "$sign$whole.$fraction"
}