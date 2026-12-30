package com.example.currencyconverter.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.savedstate.read
import com.example.currencyconverter.core.component.BottomTab
import com.example.currencyconverter.core.component.ExoraBottomBar
import com.example.currencyconverter.core.network.HttpClientFactory
import com.example.currencyconverter.data.repository.RatesRepositoryImpl
import com.example.currencyconverter.domain.model.remote.RatesApi
import com.example.currencyconverter.feature.details.DetailsScreen
import com.example.currencyconverter.feature.market.MarketScreen
import com.example.currencyconverter.feature.market.MarketViewModel


object Routes {
    const val MARKET = "market"
    const val CONVERTER = "converter"
    const val DETAILS = "details/{code}"

    fun details(code: String) = "details/$code"
}

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val entry by navController.currentBackStackEntryAsState()
    val tab = when (entry?.destination?.route) {
        Routes.MARKET, Routes.DETAILS -> BottomTab.Market
        Routes.CONVERTER -> BottomTab.Converter
        else -> null
    }

    val marketViewModel: MarketViewModel = viewModel {
        MarketViewModel(RatesRepositoryImpl(RatesApi(HttpClientFactory.create())))
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (tab != null) ExoraBottomBar(tab, onSelect = { selected ->
                val route =
                    if (selected == BottomTab.Market) Routes.MARKET else Routes.CONVERTER
                if (tab == BottomTab.Market && selected == BottomTab.Market) {
                    navController.popBackStack(Routes.MARKET, inclusive = false)
                    return@ExoraBottomBar
                }
                navController.navigate(route) {
                    popUpTo(Routes.MARKET) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            })
        }
    ) { padding ->
        NavHost(
            navController,
            startDestination = Routes.MARKET,
            modifier = Modifier.padding(padding).consumeWindowInsets(padding)
        ) {
            composable(Routes.MARKET) {
                MarketScreen(viewModel = marketViewModel, onCurrencyClick = {
                    navController.navigate(Routes.details(it.name))
                })
            }
            composable(Routes.CONVERTER) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Converter")
                }
            }
            composable(Routes.DETAILS) { backStack ->
                val code = backStack.arguments?.read { getStringOrNull("code") }.orEmpty()
                DetailsScreen(code, marketViewModel, onBack = { navController.popBackStack() })
            }
        }
    }
}