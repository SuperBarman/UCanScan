package com.ucanscan.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ucanscan.app.ui.components.AppTextField
import com.ucanscan.app.ui.components.AppTopBar
import com.ucanscan.app.viewmodel.PerfilViewModel

@Composable
fun PerfilScreen(
    token: String,
    onBack: () -> Unit,
    alCambiarNombre: (String) -> Unit,
    vm: PerfilViewModel = viewModel()
) {
    // Al abrir, consulta el perfil real en Neon.
    LaunchedEffect(token) { vm.cargar(token) }
    DisposableEffect(Unit) { onDispose { vm.ocultarCodigo() } }

    Scaffold(topBar = { AppTopBar("Mi perfil", onBack) }) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Mis datos", style = MaterialTheme.typography.titleLarge)
            Text("Correo: ${vm.correo.ifEmpty { "Cargando..." }}")
            Text("Rol: ${vm.rol.ifEmpty { "Cargando..." }}")
            AppTextField(value = vm.nombre, onValueChange = vm::cambiarNombre, label = "Nombre visible")
            if (vm.error.isNotEmpty()) Text(vm.error, color = MaterialTheme.colorScheme.error)
            if (vm.cargando) CircularProgressIndicator()
            Button(
                onClick = { vm.guardar(token, alCambiarNombre) },
                enabled = !vm.cargando && vm.correo.isNotBlank(),
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
            ) { Text("Guardar nombre") }
            if (vm.mensajeNombre.isNotEmpty()) {
                Text(vm.mensajeNombre, color = MaterialTheme.colorScheme.primary)
            }

            HorizontalDivider()
            Text("Recuperación de contraseña", style = MaterialTheme.typography.titleLarge)
            Text("Genera un código y guárdalo en un lugar seguro. Lo necesitarás si olvidas tu clave. " +
                "El código dura 30 días, sirve una sola vez y reemplaza al anterior.")
            OutlinedButton(
                onClick = { vm.generarCodigo(token) },
                enabled = !vm.cargando && vm.correo.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Generar código de respaldo") }
            if (vm.mensajeCodigo.isNotEmpty()) {
                Text(vm.mensajeCodigo, color = MaterialTheme.colorScheme.primary)
            }
            if (vm.codigoRespaldo.isNotBlank()) {
                Text("Tu código (se mostrará solo hasta que salgas):")
                SelectionContainer {
                    Text(vm.codigoRespaldo, style = MaterialTheme.typography.bodyLarge)
                }
                Text("Anótalo o cópialo ahora. No lo compartas con otras personas.",
                    style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
