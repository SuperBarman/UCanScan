package com.ucanscan.app

import com.ucanscan.app.data.remote.ProductoDto
import com.ucanscan.app.data.remote.StockDto
import com.ucanscan.app.viewmodel.ControlViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ControlViewModelTest {
    private val productos = listOf(
        ProductoDto("P1", "DEMO-001", "Teclado USB", "Perifericos"),
        ProductoDto("P2", "DEMO-002", "Mouse", "Perifericos")
    )
    private val stocks = listOf(
        StockDto("P1", "S1", 14, 5),
        StockDto("P1", "S2", 2, 5),
        StockDto("P2", "S1", 4, 5),
        StockDto("P2", "S2", 15, 5)
    )

    @Test
    fun muestraAlertasSoloCuandoCantidadEsIgualOMenorAlMinimo() {
        val alertas = ControlViewModel().obtenerAlertas(stocks, productos)
        assertEquals(2, alertas.size)
        assertTrue(alertas.any { it.producto == "Teclado USB" && it.sucursal == "Sucursal Norte" })
        assertTrue(alertas.any { it.producto == "Mouse" && it.sucursal == "Sucursal Centro" })
    }

    @Test
    fun elFiltroNoMezclaSucursales() {
        val vm = ControlViewModel()
        vm.seleccionarSucursal("S1")
        val alertas = vm.obtenerAlertas(stocks, productos)
        assertEquals(1, alertas.size)
        assertEquals("Mouse", alertas[0].producto)
    }

    @Test
    fun elStockCeroGeneraAlerta() {
        val vm = ControlViewModel()
        val alertas = vm.obtenerAlertas(
            listOf(StockDto("P2", "S1", 0, 5)), productos
        )
        assertEquals(1, alertas.size)
        assertEquals(0, alertas[0].cantidad)
    }

    @Test
    fun noMuestraAlertasSiNoHayDatos() {
        assertTrue(ControlViewModel().obtenerAlertas(emptyList(), productos).isEmpty())
    }
}
