package com.example.mibodega

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun RegistrarScreen(onVolver: () -> Unit, onGuardado: () -> Unit) {
    var nombre by remember { mutableStateOf("") }
    var codigo by remember { mutableStateOf("") }
    var cantidad by remember { mutableStateOf("") }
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
        Text("Registrar producto", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)

        OutlinedTextField(
            value = nombre, onValueChange = { nombre = it },
            modifier = Modifier.fillMaxWidth(), shape = forma, singleLine = true,
            label = { Text("Nombre del producto") }
        )
        OutlinedTextField(
            value = codigo, onValueChange = { codigo = it },
            modifier = Modifier.fillMaxWidth(), shape = forma, singleLine = true,
            label = { Text("Código (barras o QR)") }
        )
        OutlinedTextField(
            value = cantidad, onValueChange = { cantidad = it.filter { c -> c.isDigit() } },
            modifier = Modifier.fillMaxWidth(), shape = forma, singleLine = true,
            label = { Text("Cantidad") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp) }

        Button(
            onClick = {
                val cant = cantidad.toIntOrNull()
                when {
                    !Validaciones.textoValido(nombre, 100) -> error = "Escribe el nombre (máximo 100 caracteres)"
                    !Validaciones.textoValido(codigo, 64) -> error = "Escribe el código (máximo 64 caracteres)"
                    cant == null || cant > 1_000_000 -> error = "Escribe una cantidad válida"
                    else -> {
                        error = null
                        cargando = true
                        ProductosRepositorio.guardar(
                            nombre, codigo, cant,
                            onOk = { cargando = false; onGuardado() },
                            onError = { cargando = false; error = it }
                        )
                    }
                }
            },
            enabled = !cargando,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp)
        ) { Text(if (cargando) "Guardando..." else "Guardar", fontWeight = FontWeight.Bold, fontSize = 16.sp) }
    }
}