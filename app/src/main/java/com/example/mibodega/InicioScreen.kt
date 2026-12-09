package com.example.mibodega

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InicioScreen(
    nombre: String,
    onEscanear: () -> Unit,
    onProductos: () -> Unit,
    onRegistrar: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Bienvenido", color = MaterialTheme.colorScheme.onBackground.copy(alpha = .7f))
                Text("Hola, $nombre", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
            }
            IconButton(onClick = onCerrarSesion) {
                Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = "Cerrar sesión")
            }
        }

        Card(
            onClick = onEscanear,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary)
        ) {
            Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.QrCodeScanner, null, Modifier.size(40.dp), tint = MaterialTheme.colorScheme.onSecondary)
                Spacer(Modifier.width(16.dp))
                Column {
                    Text("Escanear producto", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondary)
                    Text("QR o código de barras", color = MaterialTheme.colorScheme.onSecondary)
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AccesoCard("Registrar", "Agrega un producto", Icons.Outlined.CameraAlt, Modifier.weight(1f), onRegistrar)
            AccesoCard("Mis productos", "Lo que ya registraste", Icons.Outlined.Inventory2, Modifier.weight(1f), onProductos)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AccesoCard(titulo: String, sub: String, icono: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(icono, null, tint = MaterialTheme.colorScheme.primary)
            Text(titulo, fontWeight = FontWeight.Bold)
            Text(sub, fontSize = 13.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = .7f))
        }
    }
}