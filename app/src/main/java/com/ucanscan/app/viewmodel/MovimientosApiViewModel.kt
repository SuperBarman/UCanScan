package com.ucanscan.app.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ucanscan.app.data.remote.MovimientoDto
import com.ucanscan.app.data.remote.MovimientoRequestDto
import com.ucanscan.app.data.remote.ProductoDto
import com.ucanscan.app.data.remote.StockDto
import com.ucanscan.app.model.TipoMovimiento
import com.ucanscan.app.repository.InventarioApiRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class MovimientosApiViewModel : ViewModel() {
    private val repositorio = InventarioApiRepository()

    var productos by mutableStateOf<List<ProductoDto>>(emptyList())
        private set
    var stocks by mutableStateOf<List<StockDto>>(emptyList())
        private set
    var movimientos by mutableStateOf<List<MovimientoDto>>(emptyList())
        private set
    var cargando by mutableStateOf(false)
        private set
    var guardando by mutableStateOf(false)
        private set
    var mensaje by mutableStateOf("")
        private set
    var error by mutableStateOf("")
        private set

    init {
        actualizar()
    }

    fun actualizar() {
        if (cargando || guardando) return
        cargando = true
        error = ""

        viewModelScope.launch {
            try {
                productos = repositorio.listarProductos()
                stocks = repositorio.listarStock()
                movimientos = repositorio.listarMovimientos()
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                error = "El servidor respondio HTTP ${e.code()}."
            } catch (e: IOException) {
                error = "No se pudo conectar. Pulsa Actualizar cuando Render este disponible."
            } catch (e: Exception) {
                error = "No se pudo cargar: ${e.message ?: "error desconocido"}"
            } finally {
                cargando = false
            }
        }
    }

    fun registrarMovimiento(
        tipo: TipoMovimiento,
        productoId: String,
        sucursalId: String,
        cantidad: Int,
        alGuardar: () -> Unit
    ) {
        if (guardando || cargando) return
        guardando = true // Impide tocar Confirmar dos veces.
        error = ""
        mensaje = ""

        viewModelScope.launch {
            try {
                val guardado = repositorio.registrarMovimiento(
                    MovimientoRequestDto(tipo.name, productoId, sucursalId, cantidad)
                )

                // El servidor ya guardo el movimiento; no lo repetimos.
                mensaje = "Guardado en Neon. Stock: ${guardado.stockAnterior} a ${guardado.stockNuevo}."
                alGuardar()

                // Traemos el stock y el historial nuevos de PostgreSQL.
                try {
                    stocks = repositorio.listarStock()
                    movimientos = repositorio.listarMovimientos()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    mensaje += " Se guardo, pero no se pudo actualizar la lista. Pulsa Actualizar."
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                error = "Movimiento rechazado por el servidor (HTTP ${e.code()})."
            } catch (e: IOException) {
                // Si se corto Internet, el POST pudo haberse guardado antes del corte.
                error = "No se pudo confirmar la respuesta. Revisa el historial antes de repetir."
            } catch (e: Exception) {
                error = "No se pudo registrar: ${e.message ?: "error desconocido"}"
            } finally {
                guardando = false
            }
        }
    }
}
