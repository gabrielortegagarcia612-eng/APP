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
fun RegistrarScreen(
    onVolver: () -> Unit,
    onGuardado: () -> Unit,
    codigoInicial: String? = null
) {
    var nombre by remember { mutableStateOf("") }
    var codigo by remember(codigoInicial) { mutableStateOf(codigoInicial.orEmpty()) }
    var cantidad by remember { mutableStateOf("1") }
    var cargando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val shape = RoundedCornerShape(12.dp)

    Column(
        Modifier.fillMaxSize().padding(horizontal = 20.dp).padding(top = 32.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        IconButton(onClick = onVolver) {
            Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Volver")
        }
        Text("Registrar producto", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            modifier = Modifier.fillMaxWidth(),
            shape = shape,
            singleLine = true,
            label = { Text("Nombre del producto") }
        )
        OutlinedTextField(
            value = codigo,
            onValueChange = { codigo = it },
            modifier = Modifier.fillMaxWidth(),
            shape = shape,
            singleLine = true,
            label = { Text("Código de barras o QR") }
        )
        OutlinedTextField(
            value = cantidad,
            onValueChange = { cantidad = it.filter(Char::isDigit).take(7) },
            modifier = Modifier.fillMaxWidth(),
            shape = shape,
            singleLine = true,
            label = { Text("Cantidad inicial") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(
            enabled = !cargando,
            onClick = {
                val count = cantidad.toIntOrNull()
                when {
                    !Validaciones.textoValido(nombre, 100) -> error = "Escribe un nombre válido (máximo 100 caracteres)."
                    !Validaciones.textoValido(codigo, 64) -> error = "Escribe un código válido (máximo 64 caracteres)."
                    count == null || count !in 0..1_000_000 -> error = "La cantidad debe estar entre 0 y 1,000,000."
                    else -> {
                        error = null
                        cargando = true
                        ProductosRepositorio.guardar(
                            nombre, codigo, count,
                            onOk = { cargando = false; onGuardado() },
                            onError = { cargando = false; error = it }
                        )
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(if (cargando) "Guardando..." else "Guardar producto", fontWeight = FontWeight.Bold)
        }
    }
}
