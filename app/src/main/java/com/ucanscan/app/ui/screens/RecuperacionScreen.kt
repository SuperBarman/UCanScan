package com.ucanscan.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ucanscan.app.ui.components.AppTextField
import com.ucanscan.app.ui.components.AppTopBar
import com.ucanscan.app.viewmodel.RecuperacionViewModel
import com.ucanscan.app.viewmodel.ValidacionesCuenta

@Composable
fun RecuperacionScreen(onBack: () -> Unit, vm: RecuperacionViewModel = viewModel()) {
    Scaffold(topBar = { AppTopBar("Recuperar contraseña", onBack) }) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (vm.recuperada) {
                Text("Contraseña actualizada", style = MaterialTheme.typography.titleLarge)
                Text("Ahora puedes iniciar sesión con la nueva contraseña.")
                Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Volver a ingresar") }
            } else {
                Text("Usar mi código de respaldo", style = MaterialTheme.typography.titleLarge)
                Text("Necesitas el código que generaste en Mi perfil antes de olvidar tu contraseña. " +
                    "Es válido durante 30 días y solo puede usarse una vez.")
                AppTextField(
                    value = vm.correo, onValueChange = { vm.correo = it }, label = "Correo de tu cuenta",
                    error = if (vm.mostrarValidaciones) ValidacionesCuenta.correo(vm.correo) else ""
                )
                AppTextField(
                    value = vm.codigo, onValueChange = { vm.codigo = it }, label = "Código de respaldo",
                    error = if (vm.mostrarValidaciones) ValidacionesCuenta.codigo(vm.codigo) else ""
                )
                AppTextField(
                    value = vm.nuevaClave, onValueChange = { vm.nuevaClave = it }, label = "Nueva contraseña (mínimo 8)",
                    isPassword = true,
                    error = if (vm.mostrarValidaciones) ValidacionesCuenta.clave(vm.nuevaClave) else ""
                )
                AppTextField(
                    value = vm.repetirClave, onValueChange = { vm.repetirClave = it }, label = "Repetir nueva contraseña",
                    isPassword = true,
                    error = if (vm.mostrarValidaciones) ValidacionesCuenta.confirmacion(vm.nuevaClave, vm.repetirClave) else ""
                )
                if (vm.error.isNotEmpty()) Text(vm.error, color = MaterialTheme.colorScheme.error)
                if (vm.cargando) CircularProgressIndicator()
                Button(
                    onClick = vm::recuperar, enabled = !vm.cargando,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                ) { Text("Cambiar contraseña") }
                Text("Si nunca guardaste el código, esta versión académica no permite recuperarla por correo.",
                    style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
