package com.example.currencyconverter.domain.model.remote

data class Rate(
    val code: String,
    val name: String,
    val priceToman: Double,
    val changePct: Double?,
    val updatedUtc: String,
    val isStale: Boolean
)
