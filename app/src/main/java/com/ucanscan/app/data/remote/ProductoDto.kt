package com.ucanscan.app.data.remote

// Los mismos campos JSON que devuelve GET /api/productos en Spring Boot.
data class ProductoDto(
    val id: String,
    val codigoBarras: String,
    val nombre: String,
    val categoria: String
)
