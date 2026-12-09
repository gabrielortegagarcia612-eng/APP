package com.example.mibodega

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DetalleScreen(id: String, onVolver: () -> Unit) {
    var product by remember(id) { mutableStateOf<Producto?>(null) }
    var loading by remember(id) { mutableStateOf(true) }
    var error by remember(id) { mutableStateOf<String?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }

    LaunchedEffect(id) {
        ProductosRepositorio.obtener(
            id,
            onResultado = {
                product = it
                loading = false
                if (it == null) error = "El producto no existe o ya fue eliminado."
            },
            onError = { error = it; loading = false }
        )
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onVolver) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Volver")
            }
            Text("Detalle del producto", fontSize = 23.sp, fontWeight = FontWeight.Bold)
        }
        if (loading) CircularProgressIndicator()
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        product?.let { item ->
            Text(item.nombre, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
            Text("Código: ${item.codigo}")
            Text("Cantidad en bodega", fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalIconButton(
                    enabled = item.cantidad > 0 && !saving,
                    onClick = {
                        val newCount = item.cantidad - 1
                        saving = true
                        error = null
                        ProductosRepositorio.actualizarCantidad(
                            item.id, newCount,
                            onOk = { product = item.copy(cantidad = newCount); saving = false },
                            onError = { error = it; saving = false }
                        )
                    }
                ) { Icon(Icons.Outlined.Remove, contentDescription = "Restar uno") }
                Text(
                    item.cantidad.toString(),
                    modifier = Modifier.padding(horizontal = 28.dp),
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold
                )
                FilledTonalIconButton(
                    enabled = item.cantidad < 1_000_000 && !saving,
                    onClick = {
                        val newCount = item.cantidad + 1
                        saving = true
                        error = null
                        ProductosRepositorio.actualizarCantidad(
                            item.id, newCount,
                            onOk = { product = item.copy(cantidad = newCount); saving = false },
                            onError = { error = it; saving = false }
                        )
                    }
                ) { Icon(Icons.Outlined.Add, contentDescription = "Sumar uno") }
            }
            if (saving) LinearProgressIndicator(Modifier.fillMaxWidth())
            OutlinedButton(
                onClick = { confirmDelete = true },
                modifier = Modifier.fillMaxWidth(),
                enabled = !saving,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Icon(Icons.Outlined.Delete, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Eliminar producto")
            }
            if (confirmDelete) {
                AlertDialog(
                    onDismissRequest = { confirmDelete = false },
                    title = { Text("¿Eliminar producto?") },
                    text = { Text("Se eliminará \"${item.nombre}\" de tu inventario.") },
                    confirmButton = {
                        TextButton(onClick = {
                            confirmDelete = false
                            saving = true
                            ProductosRepositorio.eliminar(
                                item.id,
                                onOk = onVolver,
                                onError = { error = it; saving = false }
                            )
                        }) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
                    },
                    dismissButton = {
                        TextButton(onClick = { confirmDelete = false }) { Text("Cancelar") }
                    }
                )
            }
        }
    }
}
