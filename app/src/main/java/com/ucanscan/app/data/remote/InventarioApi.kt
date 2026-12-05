package com.ucanscan.app.data.remote

import retrofit2.http.GET

interface InventarioApi {
    @GET("api/productos")
    suspend fun listarProductos(): List<ProductoDto>
}
