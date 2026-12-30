package com.example.currencyconverter.core.designsystem.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class ExoraColors(val cyan: Color, val up: Color, val down: Color, val warning: Color, val textMuted: Color)

internal val DarkExtra = ExoraColors(Color(0xFF43D9D0), Color(0xFF22C58B), Color(0xFFF16C78), Color(0xFFF2B84B), Color(0xFF91A0B7))
internal val LightExtra = ExoraColors(Color(0xFF08706B), Color(0xFF08714B), Color(0xFFB92D3B), Color(0xFF875500), Color(0xFF4E5D76))

internal val DarkScheme = darkColorScheme(
    primary = Color(0xFF4F8CFF), onPrimary = Color(0xFF0B1220),
    secondary = DarkExtra.cyan, error = DarkExtra.down,
    background = Color(0xFF0B1220), onBackground = Color(0xFFF4F7FC),
    surface = Color(0xFF172438), onSurface = Color(0xFFF4F7FC),
    surfaceVariant = Color(0xFF111C2E), onSurfaceVariant = DarkExtra.textMuted,
    surfaceContainerLow = Color(0xFF111C2E), surfaceContainer = Color(0xFF172438),
    outlineVariant = DarkExtra.textMuted.copy(alpha = 0.18f),
)

internal val LightScheme = lightColorScheme(
    primary = Color(0xFF1D5FD6), onPrimary = Color.White,
    secondary = LightExtra.cyan, error = LightExtra.down,
    background = Color(0xFFF4F6FB), onBackground = Color(0xFF0B1220),
    surface = Color.White, onSurface = Color(0xFF0B1220),
    surfaceVariant = Color(0xFFE9EEF7), onSurfaceVariant = LightExtra.textMuted,
    surfaceContainerLow = Color(0xFFE9EEF7), surfaceContainer = Color.White,
    outlineVariant = LightExtra.textMuted.copy(alpha = 0.18f),
)