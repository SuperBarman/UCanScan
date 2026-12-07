package com.ucanscan.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ucanscan.app.R
import com.ucanscan.app.model.RolUsuario
import com.ucanscan.app.ui.components.AppTextField
import com.ucanscan.app.viewmodel.LoginViewModel

@Composable
fun LoginScreen(
    onEnter: (RolUsuario) -> Unit,
    onRecovery: () -> Unit,
    loginViewModel: LoginViewModel = viewModel()
) {
    Scaffold(containerColor = Color.White) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(R.drawable.ucanscan_logo),
                contentDescription = "UCanScan",
                modifier = Modifier.fillMaxWidth().height(160.dp),
                contentScale = ContentScale.Fit
            )

            Spacer(Modifier.height(8.dp))
            Text("Escanea, registra y controla.")
            Spacer(Modifier.height(32.dp))

            AppTextField(
                value = loginViewModel.usuario,
                onValueChange = loginViewModel::cambiarUsuario,
                label = "Correo electrónico"
            )

            Spacer(Modifier.height(16.dp))
            AppTextField(
                value = loginViewModel.contrasena,
                onValueChange = loginViewModel::cambiarContrasena,
                label = "Contraseña",
                isPassword = true
            )

            Spacer(Modifier.height(16.dp))
            if (loginViewModel.mensajeError.isNotEmpty()) {
                Text(
                    text = loginViewModel.mensajeError,
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(Modifier.height(12.dp))
            }

            if (loginViewModel.cargando) {
                CircularProgressIndicator()
                Text("Conectando con el servidor...")
            }

            Spacer(Modifier.height(12.dp))
            Button(
                onClick = { loginViewModel.ingresar(onEnter) },
                enabled = !loginViewModel.cargando,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                )
            ) {
                Text("Ingresar")
            }

            Spacer(Modifier.height(16.dp))
            TextButton(onClick = onRecovery) {
                Text("Olvidé mi contraseña")
            }
        }
    }
}
