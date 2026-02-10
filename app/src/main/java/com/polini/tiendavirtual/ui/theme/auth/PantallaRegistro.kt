package com.polini.tiendavirtual.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

@Composable
fun PantallaRegistro(
    estado: AuthUiState,
    onEmail: (String) -> Unit,
    onPass: (String) -> Unit,
    onRegistro: () -> Unit,
    onVolver: () -> Unit,
    onCerrarError: () -> Unit
) {
    if (estado.error != null) {
        AlertDialog(
            onDismissRequest = onCerrarError,
            confirmButton = {
                TextButton(onClick = onCerrarError) { Text("OK") }
            },
            title = { Text("Error") },
            text = { Text(estado.error) }
        )
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Registro", style = MaterialTheme.typography.headlineSmall)

        OutlinedTextField(
            value = estado.email,
            onValueChange = onEmail,
            label = { Text("Email") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = estado.password,
            onValueChange = onPass,
            label = { Text("Contraseña (mín. 6)") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = onRegistro,
            enabled = !estado.cargando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (estado.cargando) "Creando..." else "Registrar")
        }

        TextButton(onClick = onVolver) {
            Text("Volver al login")
        }
    }
}
