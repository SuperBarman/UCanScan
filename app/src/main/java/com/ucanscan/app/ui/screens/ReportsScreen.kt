package com.ucanscan.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ucanscan.app.ui.components.AppTopBar
import com.ucanscan.app.viewmodel.InventarioApiViewModel
import com.ucanscan.app.viewmodel.ReportsViewModel

@Composable
fun ReportsScreen(
    onBack: () -> Unit,
    reportsViewModel: ReportsViewModel = viewModel(),
    apiViewModel: InventarioApiViewModel = viewModel()
) {
    // Es el mismo ViewModel remoto que ya utiliza la pantalla Inventario.
    val general = reportsViewModel.obtenerResumenGeneral(apiViewModel.productos, apiViewModel.stocks)
    val sucursales = reportsViewModel.obtenerResumenSucursales(apiViewModel.stocks)

    Scaffold(topBar = { AppTopBar(title = "Reportes multitienda", onBack = onBack) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Resumen en la nube", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                TextButton(
                    onClick = apiViewModel::cargarInventario,
                    enabled = !apiViewModel.cargando
                ) { Text("Actualizar") }
            }

            if (apiViewModel.cargando) {
                CircularProgressIndicator()
                Text("Consultando datos de Neon...")
            }

            if (apiViewModel.error != null) {
                Text(apiViewModel.error.orEmpty(), color = MaterialTheme.colorScheme.error)
                if (apiViewModel.stocks.isNotEmpty()) {
                    Text("Estos datos pueden estar desactualizados. Pulsa Actualizar.")
                }
            }

            if (!apiViewModel.cargando && apiViewModel.error == null && apiViewModel.stocks.isEmpty()) {
                Text("No hay registros de stock en la nube.")
            }

            // Nunca mostramos ceros como si hubieramos consultado con exito si hubo un error.
            if (apiViewModel.stocks.isNotEmpty()) {
                Text("Resumen general", style = MaterialTheme.typography.titleMedium)
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Productos en catálogo: ${general.productos}")
                        Text("Sucursales con stock registrado: ${general.sucursales}")
                        Text("Unidades totales: ${general.unidades}")
                        Text("Alertas de stock: ${general.alertas}")
                        Text("Registros agotados: ${general.sinStock}")
                    }
                }

                Text("Resumen por sucursal", style = MaterialTheme.typography.titleMedium)
                sucursales.forEach { sucursal ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(sucursal.nombre, style = MaterialTheme.typography.titleMedium)
                            Text("Unidades: ${sucursal.unidades}")
                            Text("Alertas: ${sucursal.alertas}")
                            Text("Registros agotados: ${sucursal.sinStock}")
                        }
                    }
                }
                Text("Cantidades consultadas a Spring Boot y PostgreSQL en Neon.",
                    style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
