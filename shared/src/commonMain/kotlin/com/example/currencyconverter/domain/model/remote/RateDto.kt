package com.example.currencyconverter.domain.model.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RatesResponseDto(val items: List<RateDto>)

@Serializable
data class RateDto(
    val id: String,
    val family: String,
    val name: NameDto,
    val unit: String,
    val price: Double,
    @SerialName("change_pct") val changePct: Double? = null,
    @SerialName("updated_utc") val updatedUtc: String,
    val stale: Boolean = false
)

@Serializable
data class NameDto(val en: String, val fa: String)
