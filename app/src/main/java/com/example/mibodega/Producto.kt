package com.example.mibodega

data class Producto(
    val id: String,      // identificador único (lo asigna Firestore)
    val nombre: String,
    val codigo: String,  // código de barras o QR
    val cantidad: Int
)