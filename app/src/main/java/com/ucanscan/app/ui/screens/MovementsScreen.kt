package com.ucanscan.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ucanscan.app.data.DatosEjemplo
import com.ucanscan.app.model.TipoMovimiento
import com.ucanscan.app.ui.components.AppTopBar
import com.ucanscan.app.ui.components.EvidenciaConteoPanel
import com.ucanscan.app.viewmodel.MovementsViewModel
import com.ucanscan.app.viewmodel.MovimientosApiViewModel

@Composable
fun MovementsScreen(
    onBack: () -> Unit,
    movementsViewModel: MovementsViewModel = viewModel(),
    apiViewModel: MovimientosApiViewModel = viewModel()
) {
    var tipo by remember { mutableStateOf(TipoMovimiento.ENTRADA) }
    var productoId by remember { mutableStateOf("P1") }
    var sucursalId by remember { mutableStateOf("S1") }
    var confirmar by remember { mutableStateOf(false) }

    // Los productos y las cantidades vienen de Neon, no de Room.
    val producto = apiViewModel.productos.firstOrNull { it.id == productoId }
        ?: apiViewModel.productos.firstOrNull()
    val sucursal = DatosEjemplo.sucursales.firstOrNull { it.id == sucursalId }
    val stockActual = apiViewModel.stocks.firstOrNull {
        it.productoId == producto?.id && it.sucursalId == sucursalId
    }

    Scaffold(topBar = { AppTopBar(title = "Movimientos", onBack = onBack) }) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding)
                .verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Registrar en la nube", style = MaterialTheme.typography.titleMedium)
                TextButton(onClick = apiViewModel::actualizar, enabled = !apiViewModel.cargando && !apiViewModel.guardando) {
                    Text("Actualizar")
                }
            }

            if (apiViewModel.cargando) CircularProgressIndicator()
            if (apiViewModel.guardando) Text("Guardando movimiento en Neon...")
            if (apiViewModel.error.isNotBlank()) {
                Text(apiViewModel.error, color = MaterialTheme.colorScheme.error)
            }
            if (apiViewModel.mensaje.isNotBlank()) {
                Text(apiViewModel.mensaje, color = MaterialTheme.colorScheme.primary)
            }

            Text("1. Tipo de movimiento", style = MaterialTheme.typography.titleMedium)
            TipoMovimiento.entries.forEach { opcion ->
                FilterChip(
                    selected = tipo == opcion,
                    onClick = { tipo = opcion },
                    label = { Text(opcion.name) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (tipo == TipoMovimiento.CONTEO) {
                Text("CONTEO: la cantidad escrita reemplaza el stock actual.")
            }

            Text("2. Producto", style = MaterialTheme.typography.titleMedium)
            apiViewModel.productos.forEach { opcion ->
                FilterChip(
                    selected = producto?.id == opcion.id,
                    onClick = { productoId = opcion.id },
                    label = { Text(opcion.nombre) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (apiViewModel.productos.isEmpty() && !apiViewModel.cargando) {
                Text("No hay productos cargados. Pulsa Actualizar.")
            }

            Text("3. Sucursal", style = MaterialTheme.typography.titleMedium)
            DatosEjemplo.sucursales.forEach { opcion ->
                FilterChip(
                    selected = sucursalId == opcion.id,
                    onClick = { sucursalId = opcion.id },
                    label = { Text(opcion.nombre) },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Stock actual en Neon", style = MaterialTheme.typography.titleMedium)
                    Text(stockActual?.cantidad?.toString() ?: "Sin stock cargado")
                }
            }

            Text("4. Cantidad", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = movementsViewModel.cantidad,
                onValueChange = movementsViewModel::cambiarCantidad,
                label = { Text(if (tipo == TipoMovimiento.CONTEO) "Cantidad contada" else "Unidades") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            if (movementsViewModel.mensajeError.isNotBlank()) {
                Text(movementsViewModel.mensajeError, color = MaterialTheme.colorScheme.error)
            }

            // Conservamos la animacion y el Photo Picker que ya tiene la app.
            AnimatedVisibility(
                visible = tipo == TipoMovimiento.CONTEO,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                EvidenciaConteoPanel()
            }

            Button(
                enabled = stockActual != null && producto != null &&
                    !apiViewModel.cargando && !apiViewModel.guardando,
                onClick = {
                    if (movementsViewModel.validarCantidad(tipo, stockActual?.cantidad ?: 0)) {
                        confirmar = true
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Validar movimiento")
            }

            Text("Historial en Neon", style = MaterialTheme.typography.titleLarge)
            if (apiViewModel.movimientos.isEmpty()) {
                Text("No hay movimientos cargados.")
            } else {
                apiViewModel.movimientos.take(10).forEach { movimiento ->
                    val nombre = apiViewModel.productos.firstOrNull {
                        it.id == movimiento.productoId
                    }?.nombre ?: movimiento.productoId
                    val sucursalNombre = DatosEjemplo.sucursales.firstOrNull {
                        it.id == movimiento.sucursalId
                    }?.nombre ?: movimiento.sucursalId

                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("${movimiento.tipo}: ${movimiento.cantidad} unidades")
                            Text("$nombre - $sucursalNombre")
                            Text("Stock: ${movimiento.stockAnterior} a ${movimiento.stockNuevo}")
                        }
                    }
                }
            }
        }

        if (confirmar) {
            AlertDialog(
                onDismissRequest = { if (!apiViewModel.guardando) confirmar = false },
                title = { Text("Confirmar movimiento") },
                text = {
                    Text("${tipo.name} - ${producto?.nombre ?: "Producto"} - ${sucursal?.nombre ?: sucursalId}\n" +
                        "Cantidad: ${movementsViewModel.cantidad}\nSe guardara en Neon.")
                },
                confirmButton = {
                    TextButton(
                        enabled = !apiViewModel.guardando,
                        onClick = {
                            val numero = movementsViewModel.cantidad.toIntOrNull()
                            val id = producto?.id
                            confirmar = false
                            if (numero != null && id != null) {
                                apiViewModel.registrarMovimiento(tipo, id, sucursalId, numero) {
                                    movementsViewModel.cambiarCantidad("")
                                }
                            }
                        }
                    ) { Text("Confirmar") }
                },
                dismissButton = {
                    TextButton(onClick = { confirmar = false }) { Text("Cancelar") }
                }
            )
        }
    }
}
