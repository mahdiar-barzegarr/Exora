package com.example.currencyconverter.feature.market

import com.example.currencyconverter.domain.model.Currency
import com.example.currencyconverter.domain.model.Rate

data class MarketRow(
    val code: String,
    val name: String,
    val valueUsd: Double,
    val changePct: Double?
)

data class MarketUiState(
    val rates: List<Rate> = emptyList(),
    val pinned: Set<Currency> = setOf(
        Currency.USD,
        Currency.USDT,
        Currency.EUR,
        Currency.GBP,
        Currency.AED,
        Currency.TRY
    ),
    val isLoading: Boolean = true,
    val error: String? = null,
    val updatedAt: String? = null
) {
    val pinnedRates get() = rates.filter { it.currency in pinned }
    val otherRates get() = rates.filterNot { it.currency in pinned }
}
