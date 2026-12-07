package com.ucanscan.app.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ucanscan.app.data.remote.LoginRequestDto
import com.ucanscan.app.data.remote.RetrofitClient
import com.ucanscan.app.model.RolUsuario
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

class LoginViewModel : ViewModel() {

    var usuario by mutableStateOf("")
        private set
    var contrasena by mutableStateOf("")
        private set
    var mensajeError by mutableStateOf("")
        private set
    var cargando by mutableStateOf(false)
        private set
    var nombreAutenticado by mutableStateOf("")
        private set

    // Conservamos el token solo mientras esta abierta la aplicacion.
    private var token: String? = null

    // Solo pasamos el token a las pantallas que necesitan consultar el perfil.
    fun tokenActual(): String? = token

    fun actualizarNombre(nuevoNombre: String) {
        nombreAutenticado = nuevoNombre
    }

    fun cambiarUsuario(valor: String) {
        usuario = valor
        mensajeError = ""
    }

    fun cambiarContrasena(valor: String) {
        contrasena = valor
        mensajeError = ""
    }

    fun validarIngreso(): Boolean {
        // Un correo necesita @ y un dominio, como usuario@correo.cl.
        val correoValido = Regex("""^[^\s@]+@[^\s@]+\.[^\s@]+$""")
            .matches(usuario.trim())

        mensajeError = when {
            usuario.isBlank() -> "Escribe tu correo electrónico."
            !correoValido -> "Ingresa un correo válido. Ejemplo: usuario@correo.cl"
            contrasena.isBlank() -> "Escribe tu contraseña."
            else -> ""
        }
        return mensajeError.isEmpty()
    }

    fun ingresar(onExito: (RolUsuario) -> Unit) {
        if (cargando || !validarIngreso()) return
        cargando = true
        mensajeError = ""

        viewModelScope.launch {
            try {
                val respuesta = RetrofitClient.usuarios.iniciarSesion(
                    LoginRequestDto(usuario.trim(), contrasena)
                )
                val rol = RolUsuario.desdeServidor(respuesta.usuario.rol)
                    ?: error("El servidor devolvió un rol desconocido")

                token = respuesta.token
                nombreAutenticado = respuesta.usuario.nombre
                contrasena = "" // No conservar la contraseña en pantalla.
                onExito(rol)
            } catch (e: HttpException) {
                // Mostramos mensajes sencillos, no códigos HTTP al usuario.
                mensajeError = when (e.code()) {
                    400 -> "Revisa los datos ingresados e intenta otra vez."
                    401 -> "Correo o contraseña incorrectos."
                    403 -> "Tu cuenta no tiene permiso para ingresar."
                    429 -> "Demasiados intentos. Espera un momento y vuelve a intentar."
                    in 500..599 -> "El servidor no está disponible. Intenta más tarde."
                    else -> "No pudimos iniciar sesión. Intenta otra vez."
                }
            } catch (e: SocketTimeoutException) {
                mensajeError = "El servidor está demorando. Espera un momento y vuelve a intentar."
            } catch (e: IOException) {
                mensajeError = "No hay conexión con el servidor. Revisa internet."
            } catch (e: Exception) {
                mensajeError = "Ocurrió un problema al ingresar. Intenta otra vez."
            } finally {
                cargando = false
            }
        }
    }

    fun cerrarSesion() {
        val tokenAnterior = token
        token = null
        nombreAutenticado = ""
        usuario = ""
        contrasena = ""
        mensajeError = ""

        // Avisamos a Spring Boot para revocar el token.
        if (tokenAnterior != null) {
            viewModelScope.launch {
                try {
                    RetrofitClient.usuarios.cerrarSesion("Bearer $tokenAnterior")
                } catch (_: Exception) {
                    // El usuario ya salio del telefono, aunque falle la red.
                }
            }
        }
    }
}
