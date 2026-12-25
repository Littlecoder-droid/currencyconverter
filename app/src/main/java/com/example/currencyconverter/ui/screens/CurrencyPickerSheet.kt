package com.example.currencyconverter.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencyPickerSheet(
    currencies: Map<String, String>,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        LazyColumn(Modifier.fillMaxWidth()) {
            items(currencies.entries.toList(), key = { it.key }) { (code, name) ->
                ListItem(
                    headlineContent = { Text(code) },
                    supportingContent = { Text(name) },
                    modifier = Modifier.clickable { onSelect(code) }
                )
                HorizontalDivider()
            }
        }
    }
}