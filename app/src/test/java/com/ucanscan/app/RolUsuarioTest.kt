package com.ucanscan.app

import com.ucanscan.app.model.RolUsuario
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RolUsuarioTest {
    @Test
    fun reconoceAdministradorDelServidor() {
        assertEquals(
            RolUsuario.ADMINISTRADOR,
            RolUsuario.desdeServidor("ADMINISTRADOR")
        )
    }

    @Test
    fun rechazaRolInventado() {
        assertNull(RolUsuario.desdeServidor("SUPERUSUARIO"))
    }
}
