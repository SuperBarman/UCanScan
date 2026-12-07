package com.ucanscan.app.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ucanscan.app.data.remote.CambiarRolDto
import com.ucanscan.app.data.remote.CrearCuentaAdminDto
import com.ucanscan.app.data.remote.RetrofitClient
import com.ucanscan.app.data.remote.UsuarioRespuestaDto
import com.ucanscan.app.model.RolUsuario
import kotlinx.coroutines.launch

// Pantalla exclusiva del administrador. Las autorizaciones reales se comprueban en Spring Boot.
class RegistroViewModel : ViewModel() {
    var nombre by mutableStateOf("")
    var correo by mutableStateOf("")
    var clave by mutableStateOf("")
    var repetirClave by mutableStateOf("")
    var rolElegido by mutableStateOf(RolUsuario.OPERADOR)
    var usuarios by mutableStateOf<List<UsuarioRespuestaDto>>(emptyList())
        private set
    var error by mutableStateOf("")
        private set
    var mensaje by mutableStateOf("")
        private set
    var cargando by mutableStateOf(false)
        private set
    var mostrarValidaciones by mutableStateOf(false)
        private set

    fun cargarUsuarios(token: String) {
        if (cargando) return
        cargando = true
        viewModelScope.launch {
            try {
                usuarios = RetrofitClient.usuarios.listarCuentas("Bearer $token")
            } catch (e: Exception) {
                error = explicarErrorUsuarios(e)
            } finally {
                cargando = false
            }
        }
    }

    fun registrar(token: String) {
        if (cargando) return
        mostrarValidaciones = true
        val errorCampos = ValidacionesCuenta.nombre(nombre)
            .ifEmpty { ValidacionesCuenta.correo(correo) }
            .ifEmpty { ValidacionesCuenta.clave(clave) }
            .ifEmpty { ValidacionesCuenta.confirmacion(clave, repetirClave) }
        if (errorCampos.isNotEmpty()) {
            error = errorCampos
            return
        }

        error = ""
        mensaje = ""
        cargando = true
        viewModelScope.launch {
            try {
                val creado = RetrofitClient.usuarios.crearCuenta(
                    "Bearer $token",
                    CrearCuentaAdminDto(nombre.trim(), correo.trim(), clave, rolElegido.name)
                )
                // La contraseña no se conserva después de crear la cuenta.
                clave = ""
                repetirClave = ""
                nombre = ""
                correo = ""
                rolElegido = RolUsuario.OPERADOR
                mostrarValidaciones = false
                mensaje = "Cuenta de ${creado.nombre} creada con rol ${creado.rol}."
                // Un error al refrescar no debe duplicar la cuenta.
                try {
                    usuarios = RetrofitClient.usuarios.listarCuentas("Bearer $token")
                } catch (_: Exception) {
                    error = "La cuenta fue creada, pero no se pudo actualizar la lista."
                }
            } catch (e: Exception) {
                error = explicarErrorUsuarios(e)
            } finally {
                cargando = false
            }
        }
    }

    fun cambiarRol(token: String, usuario: UsuarioRespuestaDto, rol: RolUsuario) {
        if (cargando) return
        if (usuario.rol == rol.name) return
        cargando = true
        error = ""
        mensaje = ""
        viewModelScope.launch {
            try {
                val actualizado = RetrofitClient.usuarios.cambiarRol(
                    "Bearer $token", usuario.id, CambiarRolDto(rol.name)
                )
                usuarios = usuarios.map { if (it.id == actualizado.id) actualizado else it }
                mensaje = "Rol de ${actualizado.nombre} actualizado a ${actualizado.rol}."
            } catch (e: Exception) {
                error = explicarErrorUsuarios(e)
            } finally {
                cargando = false
            }
        }
    }
}
