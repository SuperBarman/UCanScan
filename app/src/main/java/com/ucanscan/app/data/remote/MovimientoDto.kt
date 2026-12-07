package com.ucanscan.app.data.remote

// Datos que enviamos a POST /api/movimientos.
data class MovimientoRequestDto(
    val tipo: String,       // ENTRADA, SALIDA o CONTEO
    val productoId: String,
    val sucursalId: String,
    val cantidad: Int
)

// Datos que responde el backend despues de guardar el movimiento.
data class MovimientoDto(
    val id: String,
    val productoId: String,
    val sucursalId: String,
    val usuarioId: String,
    val tipo: String,
    val cantidad: Int,
    val fechaMillis: Long,
    val stockAnterior: Int,
    val stockNuevo: Int
)
