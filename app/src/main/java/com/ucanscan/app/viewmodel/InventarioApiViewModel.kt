package com.ucanscan.app.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ucanscan.app.data.remote.ProductoDto
import com.ucanscan.app.repository.InventarioApiRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class InventarioApiViewModel : ViewModel() {
    private val repositorio = InventarioApiRepository()

    var productos by mutableStateOf<List<ProductoDto>>(emptyList())
        private set
    var cargando by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    init {
        cargarProductos()
    }

    fun cargarProductos() {
        viewModelScope.launch {
            cargando = true
            error = null
            try {
                productos = repositorio.listarProductos()
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                error = "El servidor respondio HTTP ${e.code()}."
            } catch (e: IOException) {
                error = "Error de conexión: ${e.message}"
            } catch (e: Exception) {
                error = "Error leyendo productos: ${e.message ?: "desconocido"}"
            } finally {
                cargando = false
            }
        }
    }
}
