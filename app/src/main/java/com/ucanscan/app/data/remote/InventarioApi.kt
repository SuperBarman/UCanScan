package com.ucanscan.app.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface InventarioApi {
    @GET("api/productos")
    suspend fun listarProductos(): List<ProductoDto>

    @GET("api/stock")
    suspend fun listarStock(): List<StockDto>

    // Historial guardado en PostgreSQL.
    @GET("api/movimientos")
    suspend fun listarMovimientos(): List<MovimientoDto>

    // El backend registra el movimiento Y actualiza el stock.
    @POST("api/movimientos")
    suspend fun registrarMovimiento(@Body datos: MovimientoRequestDto): MovimientoDto
}
