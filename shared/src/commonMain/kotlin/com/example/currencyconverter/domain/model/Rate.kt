package com.example.currencyconverter.domain.model

data class Rate(
    val currency: Currency,
    val value: Double,
    val changePercent: Double?
)