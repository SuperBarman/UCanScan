package com.ucanscan.app.repository

import com.ucanscan.app.data.remote.ProductoDto
import com.ucanscan.app.data.remote.RetrofitClient

class InventarioApiRepository {
    suspend fun listarProductos(): List<ProductoDto> =
        RetrofitClient.inventario.listarProductos()
}
