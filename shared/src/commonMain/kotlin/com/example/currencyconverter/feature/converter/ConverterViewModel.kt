package com.example.currencyconverter.feature.converter

import androidx.lifecycle.ViewModel
import com.example.currencyconverter.domain.model.Currency
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class ConverterViewModel : ViewModel() {
    private val _state = MutableStateFlow(ConverterUiState())
    val state = _state.asStateFlow()

    fun onAmountChange(input: String) {
        // accepts Persian and Arabic digits too
        val latin = input.map {
            when (it) {
                in '۰'..'۹' -> '0' + (it - '۰')
                in '٠'..'٩' -> '0' + (it - '٠')
                '٫' -> '.'
                else -> it
            }
        }.joinToString("").filter { it in '0'..'9' || it == '.' }

        if (latin.length <= 15 && latin.count { it == '.' } <= 1) {
            _state.update { it.copy(amount = latin) }
        }
    }

    fun selectFrom(currency: Currency) = _state.update {
        it.copy(from = currency, to = if (currency == it.to) it.from else it.to)
    }

    fun selectTo(currency: Currency) = _state.update {
        it.copy(to = currency, from = if (currency == it.from) it.to else it.from)
    }

    fun swap() = _state.update { it.copy(from = it.to, to = it.from) }
}