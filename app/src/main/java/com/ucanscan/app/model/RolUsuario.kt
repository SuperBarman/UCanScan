package com.ucanscan.app.model

// Los roles se reciben del backend, nunca se eligen desde el telefono.
enum class RolUsuario {
    OPERADOR,
    ENCARGADO_BODEGA,
    GERENTE,
    ADMINISTRADOR;

    companion object {
        fun desdeServidor(texto: String): RolUsuario? =
            values().firstOrNull { it.name == texto }
    }
}
