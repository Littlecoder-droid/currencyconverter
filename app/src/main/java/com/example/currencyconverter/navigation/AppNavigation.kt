package com.example.currencyconverter.ui.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.CurrencyBitcoin
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.currencyconverter.ui.screens.CryptoConverterScreen
import com.example.currencyconverter.ui.screens.FavoritesScreen
import com.example.currencyconverter.ui.screens.FiatConverterScreen
import com.example.currencyconverter.viewmodel.CurrencyViewModel
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable
data object FiatConverterRoute : NavKey

@Serializable
data object CryptoConverterRoute : NavKey

@Serializable
data object FavoritesRoute : NavKey

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencyApp() {
    val backStack = rememberNavBackStack(FiatConverterRoute)
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val viewModel: CurrencyViewModel = viewModel()

    val items = listOf(
        Triple("Валюты", Icons.Default.CurrencyExchange, FiatConverterRoute),
        Triple("Крипта", Icons.Default.CurrencyBitcoin, CryptoConverterRoute),
        Triple("Избранное", Icons.Default.Favorite, FavoritesRoute)
    )

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(Modifier.height(16.dp))
                Text(
                    "Конвертер",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(16.dp)
                )
                HorizontalDivider()
                items.forEach { (title, icon, route) ->
                    NavigationDrawerItem(
                        label = { Text(title) },
                        selected = backStack.lastOrNull() == route,
                        onClick = {
                            scope.launch { drawerState.close() }
                            if (backStack.lastOrNull() != route) {
                                backStack.clear()
                                backStack.add(FiatConverterRoute)
                                if (route != FiatConverterRoute) backStack.add(route)
                            }
                        },
                        icon = { Icon(icon, contentDescription = null) },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )
                }
            }
        }
    ) {
        NavDisplay(
            backStack = backStack,
            onBack = { backStack.removeLastOrNull() },
            entryProvider = entryProvider {
                entry<FiatConverterRoute> {
                    FiatConverterScreen(
                        viewModel = viewModel,
                        onOpenDrawer = { scope.launch { drawerState.open() } }
                    )
                }
                entry<CryptoConverterRoute> {
                    CryptoConverterScreen(
                        viewModel = viewModel,
                        onOpenDrawer = { scope.launch { drawerState.open() } }
                    )
                }
                entry<FavoritesRoute> {
                    FavoritesScreen(
                        viewModel = viewModel,
                        onOpenDrawer = { scope.launch { drawerState.open() } }
                    )
                }
            }
        )
    }
}