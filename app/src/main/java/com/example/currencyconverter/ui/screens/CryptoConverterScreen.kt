package com.example.currencyconverter.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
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
import com.example.currencyconverter.ui.theme.isLandscape
import com.example.currencyconverter.viewmodel.CurrencyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CryptoConverterScreen(
    viewModel: CurrencyViewModel,
    onOpenDrawer: () -> Unit
) {
    val fromCurrencies by viewModel.cryptoCurrencies.observeAsState(emptyMap())
    val toCurrencies by viewModel.allTargets.observeAsState(emptyMap())
    val converted by viewModel.cryptoConverted.observeAsState()
    val loading by viewModel.cryptoLoading.observeAsState(false)
    val error by viewModel.error.observeAsState()

    var amount by remember { mutableStateOf("1") }
    var fromCurrency by remember { mutableStateOf("BTC") }
    var toCurrency by remember { mutableStateOf("RUB") }
    var showFromPicker by remember { mutableStateOf(false) }
    var showToPicker by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (fromCurrencies.isEmpty()) viewModel.loadCryptoCurrencies()
        if (toCurrencies.isEmpty()) viewModel.loadFiatCurrencies()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Крипта") },
                navigationIcon = {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(Icons.Default.Menu, contentDescription = "Меню")
                    }
                }
            )
        }
    ) { padding ->
        if (isLandscape()) {
            Row(
                modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = amount,
                        onValueChange = { amount = it },
                        label = { Text("Количество") },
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
                    Button(
                        onClick = {
                            viewModel.convertCrypto(amount.toDoubleOrNull() ?: 0.0, fromCurrency, toCurrency)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !loading
                    ) {
                        if (loading) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                        else Text("Конвертировать")
                    }
                    converted?.let {
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp)) {
                                Text("Результат", style = MaterialTheme.typography.labelMedium)
                                Text(
                                    "%.8f %s".format(it, toCurrency),
                                    style = MaterialTheme.typography.headlineSmall
                                )
                            }
                        }
                    }
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            }
        } else {
            Column(
                modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Количество") },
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
                Button(
                    onClick = {
                        viewModel.convertCrypto(amount.toDoubleOrNull() ?: 0.0, fromCurrency, toCurrency)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !loading
                ) {
                    if (loading) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                    else Text("Конвертировать")
                }
                converted?.let {
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text("Результат", style = MaterialTheme.typography.labelMedium)
                            Text(
                                "%.8f %s".format(it, toCurrency),
                                style = MaterialTheme.typography.headlineSmall
                            )
                        }
                    }
                }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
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