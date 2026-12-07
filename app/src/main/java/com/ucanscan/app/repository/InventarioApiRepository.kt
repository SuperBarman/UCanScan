package com.ucanscan.app.repository

import com.ucanscan.app.data.remote.MovimientoDto
import com.ucanscan.app.data.remote.MovimientoRequestDto
import com.ucanscan.app.data.remote.ProductoDto
import com.ucanscan.app.data.remote.RetrofitClient
import com.ucanscan.app.data.remote.StockDto

// Este repositorio es el puente entre Android y el servidor.
class InventarioApiRepository {
    suspend fun listarProductos(): List<ProductoDto> =
        RetrofitClient.inventario.listarProductos()

    suspend fun listarStock(): List<StockDto> =
        RetrofitClient.inventario.listarStock()

    suspend fun listarMovimientos(): List<MovimientoDto> =
        RetrofitClient.inventario.listarMovimientos()

    suspend fun registrarMovimiento(datos: MovimientoRequestDto): MovimientoDto =
        RetrofitClient.inventario.registrarMovimiento(datos)
}
