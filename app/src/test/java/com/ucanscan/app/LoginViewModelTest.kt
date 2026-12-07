package com.ucanscan.app

import com.ucanscan.app.viewmodel.LoginViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LoginViewModelTest {
    @Test
    fun pideCorreoCuandoEstaVacio() {
        val login = LoginViewModel()
        login.cambiarContrasena("ejemplo123")

        assertFalse(login.validarIngreso())
        assertEquals("Escribe tu correo electrónico.", login.mensajeError)
    }

    @Test
    fun explicaQueElCorreoEsInvalido() {
        val login = LoginViewModel()
        login.cambiarUsuario("hola")
        login.cambiarContrasena("ejemplo123")

        assertFalse(login.validarIngreso())
        assertEquals("Ingresa un correo válido. Ejemplo: usuario@correo.cl", login.mensajeError)
    }

    @Test
    fun pideContrasenaCuandoEstaVacia() {
        val login = LoginViewModel()
        login.cambiarUsuario("usuario@correo.cl")

        assertFalse(login.validarIngreso())
        assertEquals("Escribe tu contraseña.", login.mensajeError)
    }

    @Test
    fun aceptaFormularioConDatosValidos() {
        val login = LoginViewModel()
        login.cambiarUsuario("usuario@correo.cl")
        login.cambiarContrasena("ejemplo123")

        assertTrue(login.validarIngreso())
        assertEquals("", login.mensajeError)
    }
}
