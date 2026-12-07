package com.ucanscan.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ucanscan.app.ui.components.AppTextField
import com.ucanscan.app.ui.components.AppTopBar
import com.ucanscan.app.ui.components.ProductCard
import com.ucanscan.app.viewmodel.InventarioApiViewModel
import com.ucanscan.app.viewmodel.InventoryViewModel

@Composable
fun InventoryScreen(
    onBack: () -> Unit,
    viewModel: InventoryViewModel = viewModel(),
    inventarioApiViewModel: InventarioApiViewModel = viewModel()
) {
    // La pantalla muestra SOLO el inventario remoto: no mezclamos datos de Room.
    val productos = inventarioApiViewModel.productosFiltrados(
        sucursalId = viewModel.sucursalSeleccionadaId,
        busqueda = viewModel.busqueda
    )

    Scaffold(topBar = { AppTopBar(title = "Inventario", onBack = onBack) }) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Inventario en la nube", style = MaterialTheme.typography.titleMedium)
                TextButton(onClick = inventarioApiViewModel::cargarInventario) {
                    Text("Actualizar")
                }
            }
            Text("Stock oficial desde Spring Boot y Neon")

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                viewModel.sucursales.forEach { sucursal ->
                    FilterChip(
                        selected = sucursal.id == viewModel.sucursalSeleccionadaId,
                        onClick = { viewModel.cambiarSucursal(sucursal.id) },
                        label = { Text(sucursal.nombre) }
                    )
                }
            }

            AppTextField(
                value = viewModel.busqueda,
                onValueChange = viewModel::cambiarBusqueda,
                label = "Buscar por nombre o codigo"
            )

            when {
                inventarioApiViewModel.cargando -> CircularProgressIndicator()
                inventarioApiViewModel.error != null -> Text(
                    text = inventarioApiViewModel.error.orEmpty(),
                    color = MaterialTheme.colorScheme.error
                )
                inventarioApiViewModel.productos.isEmpty() -> Text("No hay productos en la nube.")
                productos.isEmpty() -> Text("No hay stock para esta sucursal o busqueda.")
                else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(productos, key = { it.producto.id }) { item ->
                        ProductCard(item = item)
                    }
                }
            }
        }
    }
}
