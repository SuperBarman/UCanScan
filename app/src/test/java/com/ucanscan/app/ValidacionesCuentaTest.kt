package com.ucanscan.app

import com.ucanscan.app.viewmodel.ValidacionesCuenta
import org.junit.Assert.assertEquals
import org.junit.Test

class ValidacionesCuentaTest {
    @Test fun rechazaNombreCorto() {
        assertEquals("El nombre debe tener al menos 2 caracteres.", ValidacionesCuenta.nombre("A"))
    }

    @Test fun aceptaNombreCorrecto() {
        assertEquals("", ValidacionesCuenta.nombre("Andrea"))
    }

    @Test fun rechazaCorreoSinDominio() {
        assertEquals("Ingresa un correo válido, por ejemplo usuario@correo.cl.", ValidacionesCuenta.correo("hola@"))
    }

    @Test fun aceptaCorreoValido() {
        assertEquals("", ValidacionesCuenta.correo("persona@ejemplo.cl"))
    }

    @Test fun rechazaClaveMuyCorta() {
        assertEquals("La contraseña debe tener al menos 8 caracteres.", ValidacionesCuenta.clave("123"))
    }

    @Test fun rechazaConfirmacionDistinta() {
        assertEquals("Las contraseñas no coinciden.", ValidacionesCuenta.confirmacion("clave123", "clave1234"))
    }

    @Test fun exigeCodigo() {
        assertEquals("Ingresa el código de respaldo.", ValidacionesCuenta.codigo("  "))
    }
}
