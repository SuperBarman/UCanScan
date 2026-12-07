package com.ucanscan.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ucanscan.app.ui.components.AppTopBar
import com.ucanscan.app.viewmodel.BitcoinViewModel
import java.text.NumberFormat
import java.util.Locale

@Composable
fun BitcoinScreen(
    onBack: () -> Unit,
    vm: BitcoinViewModel = viewModel()
) {
    LaunchedEffect(Unit) { vm.actualizar() }

    Scaffold(topBar = { AppTopBar("Precio del Bitcoin", onBack) }) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Precio de 1 Bitcoin (BTC)", style = MaterialTheme.typography.titleLarge)

            if (vm.cargando) CircularProgressIndicator()

            vm.precioUsd?.let { precio ->
                val precioFormateado = NumberFormat.getCurrencyInstance(Locale.US).format(precio)
                Text("$precioFormateado USD", style = MaterialTheme.typography.headlineMedium)
            }

            if (vm.error.isNotEmpty()) {
                Text(vm.error, color = MaterialTheme.colorScheme.error)
            }

            Text("Fuente: CoinGecko (API publica externa). Valor informativo; puede variar.",
                style = MaterialTheme.typography.bodySmall)

            OutlinedButton(
                onClick = { vm.actualizar() },
                enabled = !vm.cargando,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Actualizar precio")
            }
        }
    }
}
