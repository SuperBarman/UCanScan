package com.ucanscan.app.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.ucanscan.app.data.DatosEjemplo
import com.ucanscan.app.data.remote.ProductoDto
import com.ucanscan.app.data.remote.StockDto

// Una alerta representa el stock de un producto EN UNA sucursal.
data class AlertaStock(
    val producto: String,
    val sucursal: String,
    val cantidad: Int,
    val stockMinimo: Int
)

class ControlViewModel : ViewModel() {
    var sucursalSeleccionada by mutableStateOf("TODAS")
        private set

    fun seleccionarSucursal(id: String) {
        sucursalSeleccionada = id
    }

    fun nombreSucursal(id: String): String = DatosEjemplo.sucursales
        .firstOrNull { it.id == id }?.nombre ?: "Sucursal $id"

    // Usa las existencias y los productos recibidos del servidor.
    fun obtenerAlertas(
        stocks: List<StockDto>,
        productos: List<ProductoDto>
    ): List<AlertaStock> = stocks
        .filter { stock ->
            stock.cantidad <= stock.stockMinimo &&
                (sucursalSeleccionada == "TODAS" || stock.sucursalId == sucursalSeleccionada)
        }
        .map { stock ->
            val nombreProducto = productos.firstOrNull { it.id == stock.productoId }?.nombre
                ?: "Producto ${stock.productoId}"

            AlertaStock(
                producto = nombreProducto,
                sucursal = nombreSucursal(stock.sucursalId),
                cantidad = stock.cantidad,
                stockMinimo = stock.stockMinimo
            )
        }
}
