package com.ucanscan.app.viewmodel

// Reglas simples que se pueden probar sin iniciar Android ni conectarse a internet.
object ValidacionesCuenta {
    fun nombre(valor: String): String = when {
        valor.trim().length < 2 -> "El nombre debe tener al menos 2 caracteres."
        valor.trim().length > 80 -> "El nombre no puede superar 80 caracteres."
        else -> ""
    }

    fun correo(valor: String): String = when {
        valor.isBlank() -> "Escribe tu correo electrónico."
        valor.length > 190 || !Regex("""^[^\s@]+@[^\s@]+\.[^\s@]+$""").matches(valor.trim()) ->
            "Ingresa un correo válido, por ejemplo usuario@correo.cl."
        else -> ""
    }

    fun clave(valor: String): String = when {
        valor.length < 8 -> "La contraseña debe tener al menos 8 caracteres."
        valor.length > 72 -> "La contraseña no puede superar 72 caracteres."
        else -> ""
    }

    fun confirmacion(clave: String, repetida: String): String =
        if (clave != repetida) "Las contraseñas no coinciden." else ""

    fun codigo(valor: String): String =
        if (valor.isBlank()) "Ingresa el código de respaldo." else ""
}
