package com.example.currencyconverter.feature.market

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.currencyconverter.core.util.AppResult
import com.example.currencyconverter.domain.model.Currency
import com.example.currencyconverter.domain.model.Rate
import com.example.currencyconverter.domain.repositroy.RatesRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.collections.emptyList

class MarketViewModel(
    private val repository: RatesRepository
) : ViewModel() {

    private val _state = MutableStateFlow(MarketUiState())
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            while (true) {
                load()
                delay(10 * 60 * 1000L)
            }
        }
    }

    fun retry() {
        viewModelScope.launch { load() }
    }

    private suspend fun load() {
        _state.update {
            it.copy(
                isLoading = it.rates.isEmpty(),
                error = null
            )
        }

        when (val result = repository.getRates()) {

            is AppResult.Error -> {
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
            }

            is AppResult.Success -> {

                val rates = result.data.mapNotNull { item ->

                    val currency = Currency.entries.firstOrNull {
                        it.name.equals(item.code, ignoreCase = true)
                    } ?: return@mapNotNull null

                    Rate(
                        currency = currency,
                        value = item.priceToman,
                        changePercent = item.changePct
                    )
                }

                _state.update {
                    it.copy(
                        isLoading = false,
                        rates = rates,
                        updatedAt = result.data.firstOrNull()?.updatedUtc
                            ?.substring(11, 16)
                    )
                }
            }
        }
    }

    fun togglePin(currency: Currency) = _state.update {
        val pinned = if (currency in it.pinned) {
            it.pinned - currency
        } else {
            it.pinned + currency
        }

        it.copy(pinned = pinned)
    }
}