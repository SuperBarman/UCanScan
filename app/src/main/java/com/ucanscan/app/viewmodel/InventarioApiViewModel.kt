package com.ucanscan.app.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ucanscan.app.data.remote.ProductoDto
import com.ucanscan.app.data.remote.StockDto
import com.ucanscan.app.model.Producto
import com.ucanscan.app.model.ProductoConStock
import com.ucanscan.app.repository.InventarioApiRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class InventarioApiViewModel : ViewModel() {
    private val repositorio = InventarioApiRepository()

    var productos by mutableStateOf<List<ProductoDto>>(emptyList())
        private set
    var stocks by mutableStateOf<List<StockDto>>(emptyList())
        private set
    var cargando by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    init {
        cargarInventario()
    }

    fun cargarInventario() {
        viewModelScope.launch {
            cargando = true
            error = null
            try {
                // Las dos listas vienen de la misma base PostgreSQL de Neon.
                val nuevosProductos = repositorio.listarProductos()
                val nuevoStock = repositorio.listarStock()
                productos = nuevosProductos
                stocks = nuevoStock
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                error = "El servidor respondio HTTP ${e.code()}"
            } catch (e: IOException) {
                error = "No se pudo conectar: ${e.message ?: "revisa Internet"}"
            } catch (e: Exception) {
                error = "Error al cargar inventario: ${e.message ?: "desconocido"}"
            } finally {
                cargando = false
            }
        }
    }

    // Junta el producto con su cantidad en la sucursal seleccionada.
    fun productosFiltrados(sucursalId: String, busqueda: String): List<ProductoConStock> {
        return productos.mapNotNull { dato ->
            val stock = stocks.firstOrNull {
                it.productoId == dato.id && it.sucursalId == sucursalId
            } ?: return@mapNotNull null

            ProductoConStock(
                producto = Producto(
                    id = dato.id,
                    codigoBarras = dato.codigoBarras,
                    nombre = dato.nombre,
                    categoria = dato.categoria
                ),
                cantidad = stock.cantidad,
                stockMinimo = stock.stockMinimo
            )
        }.filter { item ->
            busqueda.isBlank() ||
                item.producto.nombre.contains(busqueda.trim(), ignoreCase = true) ||
                item.producto.codigoBarras.contains(busqueda.trim(), ignoreCase = true)
        }
    }
}
