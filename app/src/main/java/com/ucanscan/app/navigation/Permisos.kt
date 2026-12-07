package com.ucanscan.app.navigation

import com.ucanscan.app.model.RolUsuario

// Control visual del menu. La seguridad real debe validarse en cada backend.
fun puedeAcceder(rol: RolUsuario, ruta: String): Boolean {
    return when (rol) {
        RolUsuario.OPERADOR ->
            ruta == Routes.INVENTORY ||
            ruta == Routes.SCANNER ||
            ruta == Routes.MOVEMENTS

        RolUsuario.ENCARGADO_BODEGA ->
            ruta == Routes.INVENTORY ||
            ruta == Routes.SCANNER ||
            ruta == Routes.MOVEMENTS ||
            ruta == Routes.CONTROL

        RolUsuario.GERENTE ->
            ruta == Routes.INVENTORY ||
            ruta == Routes.CONTROL ||
            ruta == Routes.REPORTS

        RolUsuario.ADMINISTRADOR -> true
    }
}
