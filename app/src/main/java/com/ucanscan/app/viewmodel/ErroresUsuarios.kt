package com.ucanscan.app.viewmodel

import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

// Un mensaje legible en lugar de mostrar al usuario "HTTP 400" o un error de Java.
fun explicarErrorUsuarios(error: Exception): String = when (error) {
    is HttpException -> when (error.code()) {
        400 -> "Revisa los datos ingresados."
        401 -> "La sesión venció o no tienes autorización. Vuelve a ingresar."
        403 -> "Tu cuenta no tiene permiso para esta operación."
        404 -> "No encontramos la cuenta solicitada."
        409 -> "Ese correo ya está registrado. Prueba con otro."
        429 -> "Demasiados intentos. Espera un momento."
        in 500..599 -> "El servidor no está disponible. Intenta nuevamente."
        else -> "No se pudo completar la operación."
    }
    is SocketTimeoutException -> "El servidor está demorando. Intenta nuevamente."
    is IOException -> "Revisa tu conexión a internet."
    else -> "Ocurrió un problema. Intenta nuevamente."
}
