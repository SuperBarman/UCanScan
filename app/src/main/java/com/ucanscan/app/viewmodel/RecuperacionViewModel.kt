package com.ucanscan.app.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ucanscan.app.data.remote.RestablecerClaveDto
import com.ucanscan.app.data.remote.RetrofitClient
import kotlinx.coroutines.launch
import retrofit2.HttpException

class RecuperacionViewModel : ViewModel() {
    var correo by mutableStateOf("")
    var codigo by mutableStateOf("")
    var nuevaClave by mutableStateOf("")
    var repetirClave by mutableStateOf("")
    var error by mutableStateOf("")
        private set
    var cargando by mutableStateOf(false)
        private set
    var recuperada by mutableStateOf(false)
        private set
    var mostrarValidaciones by mutableStateOf(false)
        private set

    fun recuperar() {
        if (cargando || recuperada) return
        mostrarValidaciones = true
        val errorCampos = ValidacionesCuenta.correo(correo).ifEmpty { ValidacionesCuenta.codigo(codigo) }
            .ifEmpty { ValidacionesCuenta.clave(nuevaClave) }
            .ifEmpty { ValidacionesCuenta.confirmacion(nuevaClave, repetirClave) }
        if (errorCampos.isNotEmpty()) return

        error = ""
        cargando = true
        viewModelScope.launch {
            try {
                RetrofitClient.usuarios.restablecerClave(
                    RestablecerClaveDto(correo.trim(), codigo.trim(), nuevaClave)
                )
                recuperada = true
                codigo = ""
                nuevaClave = ""
                repetirClave = ""
            } catch (e: Exception) {
                error = if (e is HttpException && e.code() == 400) {
                    "El código es incorrecto, venció o ya fue utilizado."
                } else explicarErrorUsuarios(e)
            } finally {
                cargando = false
            }
        }
    }
}
