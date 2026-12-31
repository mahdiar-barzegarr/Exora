package com.example.currencyconverter.core.util

import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.todayIn

private val faMonths = listOf("فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
    "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند")

@OptIn(ExperimentalTime::class)
fun todayText(): Pair<String, String> {
    val d = Clock.System.todayIn(TimeZone.currentSystemDefault())
    val gy = d.year
    val gm = d.month.number
    val before = listOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
    val y = if (gm > 2) gy + 1 else gy
    var days = 355666 + 365 * gy + (y + 3) / 4 - (y + 99) / 100 + (y + 399) / 400 + d.day + before[gm - 1]
    var jy = -1595 + 33 * (days / 12053)
    days %= 12053
    jy += 4 * (days / 1461)
    days %= 1461
    if (days > 365) {
        jy += (days - 1) / 365
        days = (days - 1) % 365
    }
    val jm = if (days < 186) 1 + days / 31 else 7 + (days - 186) / 30
    val jd = 1 + if (days < 186) days % 31 else (days - 186) % 30

    val shamsi = "$jd ${faMonths[jm - 1]} $jy".map { if (it in '0'..'9') '۰' + (it - '0') else it }.joinToString("")
    val month = d.month.name.lowercase().replaceFirstChar { it.uppercase() }
    return "\u2067$shamsi\u2069" to "${d.day} $month $gy"
}