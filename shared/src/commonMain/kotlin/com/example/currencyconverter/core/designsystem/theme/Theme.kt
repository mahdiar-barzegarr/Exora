package com.example.currencyconverter.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf

private val LocalExoraColors = staticCompositionLocalOf { DarkExtra }

object ExoraTheme {
    val colors: ExoraColors
        @Composable get() = LocalExoraColors.current
}

@Composable
fun ExoraTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalExoraColors provides if (darkTheme) DarkExtra else LightExtra) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkScheme else LightScheme,
            typography = ExoraTypography,
            shapes = ExoraShapes,
            content = content,
        )
    }
}