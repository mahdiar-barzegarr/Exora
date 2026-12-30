package com.example.currencyconverter.data.mapper

import com.example.currencyconverter.domain.model.TomanRate
import com.example.currencyconverter.domain.model.remote.RateDto

fun RateDto.toDomain() = TomanRate(
    code = id.uppercase(),
    name = name.en,
    priceToman = price,
    changePct = changePct,
    updatedUtc = updatedUtc,
    isStale = stale
)