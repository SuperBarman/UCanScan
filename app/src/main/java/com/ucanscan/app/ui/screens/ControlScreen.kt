package com.ucanscan.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ucanscan.app.ui.components.AppTopBar
import com.ucanscan.app.viewmodel.ControlViewModel
import com.ucanscan.app.viewmodel.MovimientosApiViewModel

@Composable
fun ControlScreen(
    onBack: () -> Unit,
    controlViewModel: ControlViewModel = viewModel(),
    apiViewModel: MovimientosApiViewModel = viewModel()
) {
    // Productos, cantidades e historial vienen de Neon; NO de Room.
    val alertas = controlViewModel.obtenerAlertas(apiViewModel.stocks, apiViewModel.productos)
    val opciones = listOf("Todas" to "TODAS") +
        apiViewModel.stocks.map { it.sucursalId }.distinct().sorted().map { id ->
            controlViewModel.nombreSucursal(id) to id
        }

    // Historial y discrepancias de la sucursal elegida.
    val movimientosFiltrados = apiViewModel.movimientos
        .filter { controlViewModel.sucursalSeleccionada == "TODAS" ||
            it.sucursalId == controlViewModel.sucursalSeleccionada }
        .sortedByDescending { it.fechaMillis }
    val discrepancias = movimientosFiltrados.filter {
        it.tipo == "CONTEO" && it.stockAnterior != it.stockNuevo
    }

    Scaffold(topBar = { AppTopBar(title = "Control y alertas", onBack = onBack) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Alertas en la nube", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                TextButton(onClick = apiViewModel::actualizar, enabled = !apiViewModel.cargando) {
                    Text("Actualizar")
                }
            }

            if (apiViewModel.cargando) {
                CircularProgressIndicator()
                Text("Consultando Neon...")
            }
            if (apiViewModel.error.isNotBlank()) {
                Text(apiViewModel.error, color = MaterialTheme.colorScheme.error)
                if (apiViewModel.stocks.isNotEmpty()) {
                    Text("Los datos pueden estar desactualizados. Pulsa Actualizar.")
                }
            }

            if (!apiViewModel.cargando && apiViewModel.error.isBlank() &&
                apiViewModel.stocks.isEmpty()
            ) {
                Text("No hay registros de stock en la nube.")
            }

            if (apiViewModel.stocks.isNotEmpty()) {
                Text("Filtrar por sucursal", style = MaterialTheme.typography.titleMedium)
                opciones.forEach { (nombre, id) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = controlViewModel.sucursalSeleccionada == id,
                            onClick = { controlViewModel.seleccionarSucursal(id) }
                        )
                        Text(nombre)
                    }
                }

                Text("Alertas encontradas: ${alertas.size}", style = MaterialTheme.typography.titleMedium)
                if (alertas.isEmpty()) {
                    Text("No hay alertas para esta sucursal.")
                }

                alertas.forEach { alerta ->
                    val sinStock = alerta.cantidad == 0
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(alerta.producto, style = MaterialTheme.typography.titleMedium)
                            Text(alerta.sucursal)
                            Text(
                                if (sinStock) "Sin stock" else "Stock bajo",
                                color = if (sinStock) MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.primary
                            )
                            Text("Cantidad actual: ${alerta.cantidad}")
                            Text("Stock mínimo: ${alerta.stockMinimo}")
                        }
                    }
                }

                HorizontalDivider()
                Text("Historial de movimientos en Neon", style = MaterialTheme.typography.titleLarge)
                if (movimientosFiltrados.isEmpty()) {
                    Text(
                        if (apiViewModel.error.isNotBlank()) "No se pudo confirmar el historial remoto."
                        else "No hay movimientos registrados para esta sucursal."
                    )
                }
                movimientosFiltrados.take(10).forEach { movimiento ->
                    val producto = apiViewModel.productos.firstOrNull { it.id == movimiento.productoId }
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("${movimiento.tipo}: ${movimiento.cantidad} unidades")
                            Text("${producto?.nombre ?: movimiento.productoId} - " +
                                controlViewModel.nombreSucursal(movimiento.sucursalId))
                            Text("Stock: ${movimiento.stockAnterior} → ${movimiento.stockNuevo}")
                        }
                    }
                }
                if (movimientosFiltrados.size > 10) Text("Se muestran los 10 movimientos más recientes.")
                Text("Discrepancias de conteo: ${discrepancias.size}",
                    style = MaterialTheme.typography.titleMedium)
                if (discrepancias.isEmpty()) {
                    Text("Sin diferencias registradas en los conteos.")
                }
                discrepancias.take(5).forEach { movimiento ->
                    val producto = apiViewModel.productos.firstOrNull { it.id == movimiento.productoId }
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(producto?.nombre ?: movimiento.productoId)
                            Text("Stock anterior: ${movimiento.stockAnterior}")
                            Text("Conteo: ${movimiento.stockNuevo}")
                            Text("Diferencia: ${movimiento.stockNuevo - movimiento.stockAnterior}")
                        }
                    }
                }
                Text("Datos de inventario e historial consultados a Spring Boot y Neon.",
                    style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
