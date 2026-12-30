package com.example.currencyconverter.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private fun style(size: Int, weight: Int) =
    TextStyle(fontSize = size.sp, fontWeight = FontWeight(weight))

internal val ExoraTypography = Typography(
    displayMedium = style(44, 700),  // Display
    headlineSmall = style(24, 700),  // Title
    titleMedium = style(16, 700),    // Section
    bodyLarge = style(15, 500),      // Body
    bodyMedium = style(15, 500),
    labelLarge = style(13, 600),     // Label
    bodySmall = style(12, 400),      // Caption
)