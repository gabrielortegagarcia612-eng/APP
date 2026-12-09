package com.example.mibodega

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun LoginScreen(onEntrar: () -> Unit, onVolver: () -> Unit) {
    var correo by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var verClave by remember { mutableStateOf(false) }
    var cargando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val forma = RoundedCornerShape(12.dp)

    Column(
        Modifier.fillMaxSize().padding(horizontal = 20.dp).padding(top = 40.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        IconButton(onClick = onVolver) {
            Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Volver")
        }
        Text("Iniciar sesión", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
        Text(
            "Entra para ver y registrar tus productos",
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = .7f)
        )
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = correo, onValueChange = { correo = it },
            modifier = Modifier.fillMaxWidth(), shape = forma, singleLine = true,
            label = { Text("Correo") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )
        OutlinedTextField(
            value = clave, onValueChange = { clave = it },
            modifier = Modifier.fillMaxWidth(), shape = forma, singleLine = true,
            label = { Text("Contraseña") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            visualTransformation = if (verClave) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { verClave = !verClave }) {
                    Icon(
                        if (verClave) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        contentDescription = if (verClave) "Ocultar contraseña" else "Mostrar contraseña"
                    )
                }
            }
        )

        error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp) }

        Button(
            onClick = {
                if (!Validaciones.correoValido(correo) || clave.isBlank()) {
                    error = "Escribe tu correo y tu contraseña"
                } else {
                    error = null
                    cargando = true
                    AuthRepositorio.iniciarSesion(
                        correo.trim(), clave,
                        onOk = { cargando = false; onEntrar() },
                        onError = { cargando = false; error = it }
                    )
                }
            },
            enabled = !cargando,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp)
        ) { Text(if (cargando) "Entrando..." else "Entrar", fontWeight = FontWeight.Bold, fontSize = 16.sp) }
    }
}