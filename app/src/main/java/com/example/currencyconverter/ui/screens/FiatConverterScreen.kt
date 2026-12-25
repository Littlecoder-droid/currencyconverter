package com.example.currencyconverter.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.currencyconverter.data.local.FavoritePairEntity
import com.example.currencyconverter.ui.theme.isLandscape
import com.example.currencyconverter.viewmodel.CurrencyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FiatConverterScreen(
    viewModel: CurrencyViewModel,
    onOpenDrawer: () -> Unit
) {
    val fromCurrencies by viewModel.fiatCurrencies.observeAsState(emptyMap())
    val toCurrencies by viewModel.allTargets.observeAsState(emptyMap())
    val converted by viewModel.fiatConverted.observeAsState()
    val loading by viewModel.fiatLoading.observeAsState(false)
    val error by viewModel.error.observeAsState()
    val favorites by viewModel.favorites.observeAsState(emptyList())

    var amount by remember { mutableStateOf("1") }
    var fromCurrency by remember { mutableStateOf("USD") }
    var toCurrency by remember { mutableStateOf("RUB") }
    var showFromPicker by remember { mutableStateOf(false) }
    var showToPicker by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (fromCurrencies.isEmpty()) viewModel.loadFiatCurrencies()
        if (toCurrencies.isEmpty()) viewModel.loadCryptoCurrencies()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Валюты") },
                navigationIcon = {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(Icons.Default.Menu, contentDescription = "Меню")
                    }
                }
            )
        }
    ) { padding ->
        val content: @Composable () -> Unit = {
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                label = { Text("Сумма") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CurrencySelector("Из", fromCurrency, { showFromPicker = true }, Modifier.weight(1f))
                IconButton(onClick = {
                    val temp = fromCurrency
                    fromCurrency = toCurrency
                    toCurrency = temp
                }) {
                    Icon(Icons.Default.SwapHoriz, contentDescription = "Поменять")
                }
                CurrencySelector("В", toCurrency, { showToPicker = true }, Modifier.weight(1f))
            }
            ConvertButton(loading) {
                viewModel.convertFiat(amount.toDoubleOrNull() ?: 0.0, fromCurrency, toCurrency)
            }
            converted?.let { ResultCard(it, toCurrency) }
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            FavoriteButton(fromCurrency, toCurrency, favorites, viewModel)
        }

        if (isLandscape()) {
            Row(
                modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = amount,
                        onValueChange = { amount = it },
                        label = { Text("Сумма") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                    CurrencySelector("Из", fromCurrency, { showFromPicker = true }, Modifier.fillMaxWidth())
                    CurrencySelector("В", toCurrency, { showToPicker = true }, Modifier.fillMaxWidth())
                    IconButton(
                        onClick = {
                            val temp = fromCurrency
                            fromCurrency = toCurrency
                            toCurrency = temp
                        },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Icon(Icons.Default.SwapHoriz, contentDescription = "Поменять")
                    }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ConvertButton(loading) {
                        viewModel.convertFiat(amount.toDoubleOrNull() ?: 0.0, fromCurrency, toCurrency)
                    }
                    converted?.let { ResultCard(it, toCurrency) }
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    FavoriteButton(fromCurrency, toCurrency, favorites, viewModel)
                }
            }
        } else {
            Column(
                modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                content()
            }
        }
    }

    if (showFromPicker) {
        CurrencyPickerSheet(
            currencies = fromCurrencies,
            onSelect = { fromCurrency = it; showFromPicker = false },
            onDismiss = { showFromPicker = false }
        )
    }
    if (showToPicker) {
        CurrencyPickerSheet(
            currencies = toCurrencies,
            onSelect = { toCurrency = it; showToPicker = false },
            onDismiss = { showToPicker = false }
        )
    }
}

@Composable
private fun ConvertButton(loading: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        enabled = !loading
    ) {
        if (loading) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
        else Text("Конвертировать")
    }
}

@Composable
private fun ResultCard(value: Double, currency: String) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text("Результат", style = MaterialTheme.typography.labelMedium)
            Text(
                "%.6f %s".format(value, currency),
                style = MaterialTheme.typography.headlineMedium
            )
        }
    }
}

@Composable
private fun FavoriteButton(
    from: String,
    to: String,
    favorites: List<FavoritePairEntity>,
    viewModel: CurrencyViewModel
) {
    val existing = favorites.find { it.fromCurrency == from && it.toCurrency == to }
    val isFav = existing != null
    OutlinedButton(
        onClick = {
            if (isFav) existing?.let { viewModel.removeFavorite(it) }
            else viewModel.addFavorite(from, to)
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text(if (isFav) "Убрать из избранного" else "В избранное")
    }
}

@Composable
fun CurrencySelector(
    label: String,
    currency: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedCard(onClick = onClick, modifier = modifier) {
        Row(
            Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.labelSmall)
                Text(currency, style = MaterialTheme.typography.titleMedium)
            }
            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
        }
    }
}