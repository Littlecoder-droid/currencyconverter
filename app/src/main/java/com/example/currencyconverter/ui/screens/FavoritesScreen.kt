package com.example.currencyconverter.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.currencyconverter.viewmodel.CurrencyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    viewModel: CurrencyViewModel,
    onOpenDrawer: () -> Unit
) {
    val favorites by viewModel.favorites.observeAsState(emptyList())
    val allTargets by viewModel.allTargets.observeAsState(emptyMap())

    var showDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (allTargets.isEmpty()) {
            viewModel.loadFiatCurrencies()
            viewModel.loadCryptoCurrencies()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Избранное") },
                navigationIcon = {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(Icons.Default.Menu, contentDescription = "Меню")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Добавить пару")
            }
        }
    ) { padding ->
        if (favorites.isEmpty()) {
            Box(Modifier.padding(padding).fillMaxSize()) {
                Text("Нет избранных пар", Modifier.align(Alignment.Center))
            }
        } else {
            LazyColumn(Modifier.padding(padding).fillMaxSize()) {
                items(favorites, key = { it.id }) { pair ->
                    ListItem(
                        headlineContent = { Text("${pair.fromCurrency} → ${pair.toCurrency}") },
                        trailingContent = {
                            IconButton(onClick = { viewModel.removeFavorite(pair) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Удалить")
                            }
                        }
                    )
                    HorizontalDivider()
                }
            }
        }
    }

    if (showDialog) {
        AddFavoriteDialog(
            currencies = allTargets,
            onAdd = { from, to ->
                viewModel.addFavorite(from, to)
                showDialog = false
            },
            onDismiss = { showDialog = false }
        )
    }
}

@Composable
private fun AddFavoriteDialog(
    currencies: Map<String, String>,
    onAdd: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var from by remember { mutableStateOf("USD") }
    var to by remember { mutableStateOf("RUB") }
    var showFromPicker by remember { mutableStateOf(false) }
    var showToPicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Новая пара") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                CurrencySelector("Из", from, { showFromPicker = true }, Modifier.fillMaxWidth())
                CurrencySelector("В", to, { showToPicker = true }, Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onAdd(from, to) },
                enabled = from != to
            ) {
                Text("Добавить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )

    if (showFromPicker) {
        CurrencyPickerSheet(
            currencies = currencies,
            onSelect = { from = it; showFromPicker = false },
            onDismiss = { showFromPicker = false }
        )
    }
    if (showToPicker) {
        CurrencyPickerSheet(
            currencies = currencies,
            onSelect = { to = it; showToPicker = false },
            onDismiss = { showToPicker = false }
        )
    }
}