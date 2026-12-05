package com.ucanscan.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Scaffold
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.TextButton
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ucanscan.app.ui.components.AppTopBar
import com.ucanscan.app.ui.components.ProductCard
import com.ucanscan.app.viewmodel.InventoryViewModel
import com.ucanscan.app.viewmodel.StockRoomViewModel
import com.ucanscan.app.viewmodel.InventarioApiViewModel
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.key
import androidx.compose.ui.tooling.preview.Preview
import com.ucanscan.app.ui.components.AppButton
import com.ucanscan.app.ui.components.AppTextField
import com.ucanscan.app.ui.theme.UCanScanTheme

// componente
@Composable
fun InventoryScreen(
    onBack: () -> Unit,
    viewModel: InventoryViewModel = viewModel(),
    stockRoomViewModel: StockRoomViewModel = viewModel(),
    inventarioApiViewModel: InventarioApiViewModel = viewModel()
) {
    val stocksRoom by stockRoomViewModel.stocks.collectAsState(initial = emptyList())
    val productos = viewModel.productosFiltrados(stocksRoom)
    Scaffold(
        topBar = { AppTopBar(title = "Inventario", onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // PRIMERA INTEGRACION: productos reales obtenidos del backend Spring Boot.
            // Por ahora el stock de abajo sigue en Room, separado de estos datos remotos.
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Productos desde PostgreSQL", style = MaterialTheme.typography.titleMedium)
                        TextButton(onClick = inventarioApiViewModel::cargarProductos) {
                            Text("Actualizar")
                        }
                    }
                    when {
                        inventarioApiViewModel.cargando -> CircularProgressIndicator()
                        inventarioApiViewModel.error != null ->
                            Text(inventarioApiViewModel.error.orEmpty(), color = MaterialTheme.colorScheme.error)
                        inventarioApiViewModel.productos.isEmpty() ->
                            Text("La API aun no tiene productos.")
                        else -> {
                            inventarioApiViewModel.productos.take(5).forEach { producto ->
                                Text("${producto.nombre} (${producto.codigoBarras})")
                            }
                            if (inventarioApiViewModel.productos.size > 5) {
                                Text("Mostrando los primeros cinco productos.")
                            }
                        }
                    }
                }
            }
            Text("Inventario local (Room)", style = MaterialTheme.typography.titleMedium)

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
            if (stocksRoom.isEmpty()) {
                Text("Cargando inventario desde Room...")
            } else if (productos.isEmpty()) {
                Text("No hay productos que coincidan con tu busqueda")
                AppButton(
                    text = "Limpiar Busqueda",
                    onClick = viewModel::limpiarBusqueda
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(productos, key = {it.producto.id }) { item ->
                        ProductCard(
                            item = item,
                            modifier = Modifier.animateItem())
                    }
                }

            }

        }
    }
}
@Preview(showBackground = true)
@Composable
fun InventoryScreenPreview(){
    UCanScanTheme {
        InventoryScreen(onBack = {})
    }
}
