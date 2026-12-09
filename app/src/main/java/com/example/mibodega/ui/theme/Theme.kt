package com.example.mibodega.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Esquema = lightColorScheme(
    primary = Azul,
    onPrimary = Color.White,
    secondary = Naranja,
    onSecondary = Texto,
    background = Fondo,
    onBackground = Texto,
    surface = Color.White,
    onSurface = Texto,
    primaryContainer = AzulClaro,
    onPrimaryContainer = Azul,
    outline = Borde
)

@Composable
fun MiVodegaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Esquema, content = content)
}