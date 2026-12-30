package com.example.currencyconverter.feature.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.currencyconverter.data.remote.HistoryApi
import com.example.currencyconverter.data.remote.HistoryPoint
import com.example.currencyconverter.domain.model.Currency
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DetailsUiState(
    val isLoading: Boolean = true,
    val points: List<HistoryPoint> = emptyList(),
    val error: String? = null
)

class DetailsViewModel(
    code: String,
    private val api: HistoryApi
) : ViewModel() {


    private val apiCode: String = Currency.fromId(code)?.id ?: code.lowercase()

    private val _state = MutableStateFlow(DetailsUiState())
    val state = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        _state.value = DetailsUiState()
        viewModelScope.launch {
            _state.value = try {
                DetailsUiState(isLoading = false, points = api.getHistory(apiCode))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                DetailsUiState(isLoading = false, error = e.message ?: "Couldn't load history")
            }
        }
    }
}