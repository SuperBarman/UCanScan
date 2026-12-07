package com.ucanscan.app

import com.ucanscan.app.data.remote.ProductoDto
import com.ucanscan.app.data.remote.StockDto
import com.ucanscan.app.viewmodel.ReportsViewModel
import org.junit.Assert.assertEquals
import org.junit.Test

class ReportsViewModelTest {
    private val productos = listOf(
        ProductoDto("P1", "DEMO-001", "Teclado USB", "Perifericos"),
        ProductoDto("P2", "DEMO-002", "Mouse", "Perifericos"),
        ProductoDto("P3", "DEMO-003", "Monitor", "Pantallas")
    )
    private val stocks = listOf(
        StockDto("P1", "S1", 14, 5),
        StockDto("P1", "S2", 2, 5),
        StockDto("P2", "S1", 4, 5),
        StockDto("P2", "S2", 15, 5),
        StockDto("P3", "S1", 0, 3),
        StockDto("P3", "S2", 9, 3)
    )

    @Test
    fun calculaLosTotalesDesdeLosDatosRemotos() {
        val resultado = ReportsViewModel().obtenerResumenGeneral(productos, stocks)
        assertEquals(3, resultado.productos)
        assertEquals(2, resultado.sucursales)
        assertEquals(44, resultado.unidades)
        assertEquals(3, resultado.alertas)
        assertEquals(1, resultado.sinStock)
    }

    @Test
    fun resumeLasDosSucursalesPorSeparado() {
        val resumenes = ReportsViewModel().obtenerResumenSucursales(stocks)
        assertEquals(2, resumenes.size)
        assertEquals("Sucursal Centro", resumenes[0].nombre)
        assertEquals(18, resumenes[0].unidades)
        assertEquals(2, resumenes[0].alertas)
        assertEquals(1, resumenes[0].sinStock)
        assertEquals("Sucursal Norte", resumenes[1].nombre)
        assertEquals(26, resumenes[1].unidades)
        assertEquals(1, resumenes[1].alertas)
    }

    @Test
    fun noInventaCantidadesSiNeonDevuelveListasVacias() {
        val resultado = ReportsViewModel().obtenerResumenGeneral(emptyList(), emptyList())
        assertEquals(0, resultado.unidades)
        assertEquals(0, resultado.alertas)
        assertEquals(0, resultado.sucursales)
    }

    @Test
    fun permiteUnaNuevaSucursalSinCambiarLaApp() {
        val resumen = ReportsViewModel().obtenerResumenSucursales(
            listOf(StockDto("P1", "S3", 7, 2))
        )
        assertEquals("Sucursal S3", resumen.single().nombre)
        assertEquals(7, resumen.single().unidades)
    }
}
