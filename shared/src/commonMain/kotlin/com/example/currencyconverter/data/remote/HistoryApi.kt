package com.example.currencyconverter.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.double
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

data class HistoryPoint(val date: String, val toman: Double)

class HistoryApi(private val client: HttpClient) {
    suspend fun getHistory(code: String): List<HistoryPoint> {
        val response = client.get("https://nerkhara.com/api/v1/history/${code.lowercase()}.json")
        check(response.status.isSuccess()) { "No history (${response.status.value})" }
        return Json.parseToJsonElement(response.bodyAsText())
            .jsonObject.getValue("points").jsonArray
            .map {
                val (date, value) = it.jsonArray
                HistoryPoint(date.jsonPrimitive.content, value.jsonPrimitive.double)
            }
    }
}