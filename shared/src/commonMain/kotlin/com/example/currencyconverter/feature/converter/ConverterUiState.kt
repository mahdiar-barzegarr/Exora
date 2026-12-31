package com.example.currencyconverter.feature.converter

import com.example.currencyconverter.domain.model.Currency

data class ConverterUiState(
    val amount: String = "1000000",
    val from: Currency = Currency.IRR,
    val to: Currency = Currency.USD
)

/** Values are Toman per one unit. */
fun convert(amount: Double, fromToman: Double?, toToman: Double?): Double? {
    if (fromToman == null || toToman == null || toToman <= 0.0) return null
    return amount * fromToman / toToman
}
