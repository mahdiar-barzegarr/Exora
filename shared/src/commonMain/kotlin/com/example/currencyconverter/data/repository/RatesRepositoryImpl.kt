package com.example.currencyconverter.data.repository

import com.example.currencyconverter.core.util.AppResult
import com.example.currencyconverter.data.mapper.toDomain
import com.example.currencyconverter.domain.model.remote.RatesApi
import com.example.currencyconverter.domain.repositroy.RatesRepository
import kotlin.coroutines.cancellation.CancellationException

class RatesRepositoryImpl(private val api: RatesApi) : RatesRepository {

    private val supported = listOf(
        "usd", "usdt", "eur", "gbp", "aed",
        "try", "cad", "aud", "chf", "jpy", "cny"
    )

    override suspend fun getRates() = try {
        val byId = api.latest().items.associateBy { it.id }
        AppResult.Success(supported.mapNotNull { byId[it]?.toDomain() })
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        AppResult.Error(e.message ?: "Unknown error")
    }
}