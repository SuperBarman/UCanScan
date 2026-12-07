package com.ucanscan.app.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ucanscan.app.data.remote.PerfilRequestDto
import com.ucanscan.app.data.remote.RetrofitClient
import kotlinx.coroutines.launch

class PerfilViewModel : ViewModel() {
    var nombre by mutableStateOf("")
    var correo by mutableStateOf("")
        private set
    var rol by mutableStateOf("")
        private set
    var codigoRespaldo by mutableStateOf("")
        private set
    var cargando by mutableStateOf(false)
        private set
    // Cada accion tiene su propio mensaje para mostrarlo en su seccion.
    var mensajeNombre by mutableStateOf("")
        private set
    var mensajeCodigo by mutableStateOf("")
        private set
    var error by mutableStateOf("")
        private set

    fun cargar(token: String) {
        if (cargando) return
        cargando = true
        viewModelScope.launch {
            try {
                val usuario = RetrofitClient.usuarios.consultarPerfil("Bearer $token")
                nombre = usuario.nombre
                correo = usuario.correo
                rol = usuario.rol
                error = ""
            } catch (e: Exception) {
                error = explicarErrorUsuarios(e)
            } finally {
                cargando = false
            }
        }
    }

    fun cambiarNombre(valor: String) {
        nombre = valor
        mensajeNombre = ""
    }

    fun guardar(token: String, alGuardar: (String) -> Unit) {
        if (cargando) return
        error = ValidacionesCuenta.nombre(nombre)
        if (error.isNotEmpty()) return
        cargando = true
        mensajeNombre = ""
        viewModelScope.launch {
            try {
                val actualizado = RetrofitClient.usuarios.editarPerfil(
                    "Bearer $token", PerfilRequestDto(nombre.trim())
                )
                nombre = actualizado.nombre
                mensajeNombre = "Nombre actualizado correctamente."
                error = ""
                alGuardar(actualizado.nombre)
            } catch (e: Exception) {
                error = explicarErrorUsuarios(e)
            } finally {
                cargando = false
            }
        }
    }

    fun generarCodigo(token: String) {
        if (cargando) return
        cargando = true
        mensajeCodigo = ""
        codigoRespaldo = ""
        error = ""
        viewModelScope.launch {
            try {
                val respuesta = RetrofitClient.usuarios.generarCodigo("Bearer $token")
                // Por seguridad, el código solo se muestra en esta pantalla.
                codigoRespaldo = respuesta.codigo
                mensajeCodigo = "Guarda este código ahora. El anterior dejó de funcionar."
            } catch (e: Exception) {
                error = explicarErrorUsuarios(e)
            } finally {
                cargando = false
            }
        }
    }

    fun ocultarCodigo() {
        codigoRespaldo = ""
        mensajeCodigo = ""
    }
}
