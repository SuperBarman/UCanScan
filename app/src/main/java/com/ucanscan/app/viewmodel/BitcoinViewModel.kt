package com.ucanscan.app.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ucanscan.app.data.remote.BitcoinClient
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class BitcoinViewModel : ViewModel() {
    var precioUsd by mutableStateOf<Double?>(null)
        private set
    var cargando by mutableStateOf(false)
        private set
    var error by mutableStateOf("")
        private set

    fun actualizar() {
        if (cargando) return
        cargando = true
        error = ""
        precioUsd = null

        viewModelScope.launch {
            try {
                val nuevoPrecio = BitcoinClient.api.consultarPrecio().bitcoin?.usd
                if (nuevoPrecio != null && nuevoPrecio > 0) {
                    precioUsd = nuevoPrecio
                } else {
                    error = "No encontramos un precio disponible. Intenta nuevamente."
                }
            } catch (e: HttpException) {
                error = if (e.code() == 429) {
                    "La API recibio demasiadas consultas. Intenta mas tarde."
                } else {
                    "No se pudo consultar el precio (HTTP ${e.code()})."
                }
            } catch (e: IOException) {
                error = "No se pudo conectar. Revisa tu internet e intenta de nuevo."
            } catch (e: Exception) {
                error = "Ocurrio un error al consultar el precio."
            } finally {
                cargando = false
            }
        }
    }
}
