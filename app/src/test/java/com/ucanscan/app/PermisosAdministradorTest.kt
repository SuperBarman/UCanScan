package com.ucanscan.app

import com.ucanscan.app.model.RolUsuario
import com.ucanscan.app.navigation.Routes
import com.ucanscan.app.navigation.puedeAcceder
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PermisosAdministradorTest {
    @Test fun soloAdministradorAbreGestionDeUsuarios() {
        assertTrue(puedeAcceder(RolUsuario.ADMINISTRADOR, Routes.USERS_ADMIN))
        assertFalse(puedeAcceder(RolUsuario.OPERADOR, Routes.USERS_ADMIN))
        assertFalse(puedeAcceder(RolUsuario.GERENTE, Routes.USERS_ADMIN))
        assertFalse(puedeAcceder(RolUsuario.ENCARGADO_BODEGA, Routes.USERS_ADMIN))
    }
}
