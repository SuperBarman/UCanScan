package com.ucanscan.app.data.remote

// Representa un registro que entrega GET /api/stock.
data class StockDto(
    val productoId: String,
    val sucursalId: String,
    val cantidad: Int,
    val stockMinimo: Int
)
