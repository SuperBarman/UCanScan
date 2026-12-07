package com.ucanscan.app.viewmodel

import androidx.lifecycle.ViewModel
import com.ucanscan.app.data.DatosEjemplo
import com.ucanscan.app.data.remote.ProductoDto
import com.ucanscan.app.data.remote.StockDto

// Datos que mostramos en el resumen de TODAS las sucursales.
data class ResumenGeneral(
    val productos: Int,
    val sucursales: Int,
    val unidades: Int,
    val alertas: Int,
    val sinStock: Int
)

// Datos de una sucursal.
data class ResumenSucursal(
    val nombre: String,
    val unidades: Int,
    val alertas: Int,
    val sinStock: Int
)

class ReportsViewModel : ViewModel() {

    // Las cantidades se calculan con los datos recibidos de Neon, NO de Room.
    fun obtenerResumenGeneral(
        productos: List<ProductoDto>,
        stocks: List<StockDto>
    ): ResumenGeneral = ResumenGeneral(
        productos = productos.map { it.id }.distinct().size,
        sucursales = stocks.map { it.sucursalId }.distinct().size,
        unidades = stocks.sumOf { it.cantidad },
        alertas = stocks.count { it.cantidad <= it.stockMinimo },
        sinStock = stocks.count { it.cantidad == 0 }
    )

    fun obtenerResumenSucursales(stocks: List<StockDto>): List<ResumenSucursal> {
        // Solo aparecen sucursales que realmente tienen registros de stock.
        return stocks.groupBy { it.sucursalId }
            .toSortedMap()
            .map { (id, existencias) ->
                val nombre = DatosEjemplo.sucursales
                    .firstOrNull { it.id == id }?.nombre ?: "Sucursal $id"

                ResumenSucursal(
                    nombre = nombre,
                    unidades = existencias.sumOf { it.cantidad },
                    alertas = existencias.count { it.cantidad <= it.stockMinimo },
                    sinStock = existencias.count { it.cantidad == 0 }
                )
            }
    }
}
