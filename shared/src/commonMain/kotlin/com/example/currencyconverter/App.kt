package com.example.currencyconverter

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.currencyconverter.core.component.CurrencyRow
import com.example.currencyconverter.core.component.CurrencyRowSkeleton
import com.example.currencyconverter.core.component.DataStatus
import com.example.currencyconverter.core.component.EmptyState
import com.example.currencyconverter.core.component.ErrorState
import com.example.currencyconverter.core.component.SearchField
import com.example.currencyconverter.core.component.StatusBadge
import com.example.currencyconverter.core.designsystem.theme.ExoraTheme
import com.example.currencyconverter.core.designsystem.theme.Spacing
import com.example.currencyconverter.core.local.AppEnvironment
import com.example.currencyconverter.core.theme.ThemeController
import com.example.currencyconverter.navigation.AppNavHost


@Composable
@Preview
fun App() {
    AppEnvironment {
        ExoraTheme(darkTheme = ThemeController.isDark) {
            AppNavHost()
        }
    }
}
