package com.example.currencyconverter.domain.model

data class TomanRate(
    val code: String,
    val name: String,
    val priceToman: Double,
    val changePct: Double?,
    val updatedUtc: String,
    val isStale: Boolean
)
