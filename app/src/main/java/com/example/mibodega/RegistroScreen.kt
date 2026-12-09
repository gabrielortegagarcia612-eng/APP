package com.example.mibodega

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistroScreen(onCrear: () -> Unit, onIrLogin: () -> Unit) {
    var tipo by remember { mutableIntStateOf(0) }   // 0 = Empresa, 1 = Usuario
    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var cargando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val forma = RoundedCornerShape(12.dp)

    Column(
        Modifier.fillMaxSize().padding(horizontal = 20.dp).padding(top = 48.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            Modifier.size(64.dp).background(MaterialTheme.colorScheme.primary, RoundedCornerShape(18.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Outlined.QrCodeScanner, null, tint = Color.White, modifier = Modifier.size(34.dp))
        }
        Text("Mi Vodega", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
        Text("Registra tus productos escaneándolos", color = MaterialTheme.colorScheme.onBackground.copy(alpha = .7f))

        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            listOf("Empresa", "Usuario").forEachIndexed { i, t ->
                SegmentedButton(
                    selected = tipo == i,
                    onClick = { tipo = i },
                    shape = SegmentedButtonDefaults.itemShape(i, 2)
                ) { Text(t) }
            }
        }

        OutlinedTextField(
            value = nombre, onValueChange = { nombre = it },
            modifier = Modifier.fillMaxWidth(), shape = forma, singleLine = true,
            label = { Text(if (tipo == 0) "Nombre de la empresa" else "Tu nombre") }
        )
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
            placeholder = { Text("Mínimo 8, con letras y números") },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
        )

        error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp) }

        Button(
            onClick = {
                when {
                    !Validaciones.textoValido(nombre, 80) -> error = "Escribe un nombre (máximo 80 caracteres)"
                    !Validaciones.correoValido(correo) -> error = "Escribe un correo válido"
                    !Validaciones.claveSegura(clave) -> error = "La contraseña debe tener mínimo 8 caracteres, con letras y números"
                    else -> {
                        error = null
                        cargando = true
                        AuthRepositorio.crearCuenta(
                            tipo = if (tipo == 0) "empresa" else "usuario",
                            nombre = Validaciones.limpiar(nombre),
                            correo = correo.trim(),
                            clave = clave,
                            onOk = { cargando = false; onCrear() },
                            onError = { cargando = false; error = it }
                        )
                    }
                }
            },
            enabled = !cargando,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp)
        ) { Text(if (cargando) "Creando..." else "Crear cuenta", fontWeight = FontWeight.Bold, fontSize = 16.sp) }

        TextButton(onClick = onIrLogin, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text("Ya tengo cuenta, iniciar sesión")
        }
    }
}