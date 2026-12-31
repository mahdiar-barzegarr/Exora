package com.example.currencyconverter.core.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.russhwolf.settings.Settings

object ThemeController {
    var isDark by mutableStateOf(true)
        private set
    fun toggle() { isDark = !isDark }
}