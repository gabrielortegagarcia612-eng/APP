package com.example.mibodega

import android.util.Patterns

object Validaciones {
    fun correoValido(correo: String) =
        Patterns.EMAIL_ADDRESS.matcher(correo.trim()).matches()

    // Mínimo 8 caracteres, con al menos una letra y un número
    fun claveSegura(clave: String) =
        clave.length >= 8 && clave.any { it.isLetter() } && clave.any { it.isDigit() }

    fun textoValido(texto: String, maximo: Int) =
        limpiar(texto).length in 1..maximo

    // Quita espacios al inicio y al final, y espacios repetidos
    fun limpiar(texto: String) = texto.trim().replace(Regex("\\s+"), " ")
}