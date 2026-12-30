package com.example.currencyconverter.domain.model.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get

class RatesApi(private val client: HttpClient) {
    suspend fun latest(): RatesResponseDto =
        client.get("https://nerkhara.com/api/v1/latest.json").body()
}