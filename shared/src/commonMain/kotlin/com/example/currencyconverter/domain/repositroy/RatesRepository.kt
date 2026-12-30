package com.example.currencyconverter.domain.repositroy

import com.example.currencyconverter.core.util.AppResult
import com.example.currencyconverter.domain.model.Rate
import com.example.currencyconverter.domain.model.TomanRate

interface RatesRepository {
    suspend fun getRates(): AppResult<List<TomanRate>>
}