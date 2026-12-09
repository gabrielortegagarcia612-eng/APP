package com.example.mibodega

package com.example.mibodega
GIT INIT
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DetalleScreen(id: String, onVolver: () -> Unit) {
    var producto by remember { mutableStateOf<Producto?>(null) }
    var cargando by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var confirmarBorrado by remember { mutableStateOf(false) }

    LaunchedEffect(id) {
        ProductosRepositorio.obtener(id,
            onResultado = { producto = it; cargando = false; if (it == null) error = "El producto ya no existe" },
            onError = { error = it; cargando = false }
        )
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onVolver) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Volver") }
            Text("Detalle del producto", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
        }
        if (cargando) CircularProgressIndicator()
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        producto?.let { p ->
            val imagen = remember(p.foto) { Imagenes.base64ABitmap(p.foto) }
            if (imagen != null) {
                Image(
                    imagen, "Foto del producto",
                    Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )
            } else {
                MiniaturaProducto("", 96)
            }
            Text(p.nombre, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
            Text("Código ${p.codigo}", color = MaterialTheme.colorScheme.onBackground.copy(alpha = .7f))
            if (p.descripcion.isNotBlank()) Text(p.descripcion)

            Spacer(Modifier.height(8.dp))
            Text("Cantidad en bodega", fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                FilledTonalIconButton(
                    enabled = p.cantidad > 0,
                    onClick = {
                        val nueva = p.cantidad - 1
                        producto = p.copy(cantidad = nueva)
                        ProductosRepositorio.actualizarCantidad(p.id, nueva) { error = it }
                    }
                ) { Icon(Icons.Outlined.Remove, "Restar uno") }
                Text("${p.cantidad}", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                FilledTonalIconButton(
                    enabled = p.cantidad < 1_000_000,
                    onClick = {
                        val nueva = p.cantidad + 1
                        producto = p.copy(cantidad = nueva)
                        ProductosRepositorio.actualizarCantidad(p.id, nueva) { error = it }
                    }
                ) { Icon(Icons.Outlined.Add, "Sumar uno") }
            }

            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = { confirmarBorrado = true },
                modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Icon(Icons.Outlined.Delete, null)
                Spacer(Modifier.width(8.dp))
                Text("Eliminar producto", fontWeight = FontWeight.Bold)
            }

            if (confirmarBorrado) {
                AlertDialog(
                    onDismissRequest = { confirmarBorrado = false },
                    title = { Text("¿Eliminar producto?") },
                    text = { Text("Se borrará \"${p.nombre}\". Esta acción no se puede deshacer.") },
                    confirmButton = {
                        TextButton(onClick = {
                            confirmarBorrado = false
                            ProductosRepositorio.eliminar(p.id, onOk = onVolver, onError = { error = it })
                        }) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
                    },
                    dismissButton = { TextButton(onClick = { confirmarBorrado = false }) { Text("Cancelar") } }
                )
            }
        }
    }
}
