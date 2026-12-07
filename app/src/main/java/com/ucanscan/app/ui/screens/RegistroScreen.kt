package com.ucanscan.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ucanscan.app.data.remote.UsuarioRespuestaDto
import com.ucanscan.app.model.RolUsuario
import com.ucanscan.app.ui.components.AppTextField
import com.ucanscan.app.ui.components.AppTopBar
import com.ucanscan.app.viewmodel.RegistroViewModel
import com.ucanscan.app.viewmodel.ValidacionesCuenta

@Composable
fun RegistroScreen(
    token: String,
    onBack: () -> Unit,
    vm: RegistroViewModel = viewModel()
) {
    LaunchedEffect(token) { vm.cargarUsuarios(token) }

    Scaffold(topBar = { AppTopBar("Administrar usuarios", onBack) }) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding)
                .verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Crear cuenta de trabajador", style = MaterialTheme.typography.titleLarge)
            Text("Solo el administrador puede crear usuarios y asignarles un rol.")

            AppTextField(
                value = vm.nombre, onValueChange = { vm.nombre = it }, label = "Nombre",
                error = if (vm.mostrarValidaciones) ValidacionesCuenta.nombre(vm.nombre) else ""
            )
            AppTextField(
                value = vm.correo, onValueChange = { vm.correo = it }, label = "Correo electrónico",
                error = if (vm.mostrarValidaciones) ValidacionesCuenta.correo(vm.correo) else ""
            )
            AppTextField(
                value = vm.clave, onValueChange = { vm.clave = it }, label = "Contraseña (mínimo 8)",
                isPassword = true,
                error = if (vm.mostrarValidaciones) ValidacionesCuenta.clave(vm.clave) else ""
            )
            AppTextField(
                value = vm.repetirClave, onValueChange = { vm.repetirClave = it }, label = "Repetir contraseña",
                isPassword = true,
                error = if (vm.mostrarValidaciones)
                    ValidacionesCuenta.confirmacion(vm.clave, vm.repetirClave) else ""
            )

            RolSelector(
                titulo = "Rol para la cuenta nueva",
                elegido = vm.rolElegido,
                activo = !vm.cargando,
                alElegir = { vm.rolElegido = it }
            )

            Button(
                onClick = { vm.registrar(token) },
                enabled = !vm.cargando,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
            ) { Text("Crear usuario") }

            if (vm.cargando) CircularProgressIndicator()
            if (vm.error.isNotEmpty()) Text(vm.error, color = MaterialTheme.colorScheme.error)
            if (vm.mensaje.isNotEmpty()) Text(vm.mensaje, color = MaterialTheme.colorScheme.primary)

            HorizontalDivider()
            Text("Cuentas registradas", style = MaterialTheme.typography.titleLarge)
            Text("Para modificar un rol, selecciona el nuevo valor en la cuenta.")
            OutlinedButton(
                onClick = { vm.cargarUsuarios(token) },
                enabled = !vm.cargando,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Actualizar lista") }

            vm.usuarios.forEach { usuario ->
                CuentaItem(
                    usuario = usuario,
                    activo = !vm.cargando,
                    alCambiarRol = { nuevo -> vm.cambiarRol(token, usuario, nuevo) }
                )
            }
        }
    }
}

@Composable
private fun CuentaItem(
    usuario: UsuarioRespuestaDto,
    activo: Boolean,
    alCambiarRol: (RolUsuario) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(usuario.nombre, style = MaterialTheme.typography.titleMedium)
            Text(usuario.correo, style = MaterialTheme.typography.bodySmall)
            RolSelector(
                titulo = "Rol actual",
                elegido = RolUsuario.desdeServidor(usuario.rol) ?: RolUsuario.OPERADOR,
                activo = activo,
                alElegir = alCambiarRol
            )
        }
    }
}

@Composable
private fun RolSelector(
    titulo: String,
    elegido: RolUsuario,
    activo: Boolean,
    alElegir: (RolUsuario) -> Unit
) {
    var abierto by remember { mutableStateOf(false) }
    Column {
        Text(titulo, style = MaterialTheme.typography.labelLarge)
        Box {
            OutlinedButton(onClick = { abierto = true }, enabled = activo) {
                Text(elegido.name.replace('_', ' '))
            }
            DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
                RolUsuario.entries.forEach { rol ->
                    DropdownMenuItem(
                        text = { Text(rol.name.replace('_', ' ')) },
                        onClick = {
                            abierto = false
                            alElegir(rol)
                        }
                    )
                }
            }
        }
    }
}
