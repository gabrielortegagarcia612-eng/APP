package com.example.mibodega

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

object ProductosRepositorio {
    private val db = FirebaseFirestore.getInstance()

    // Ruta: usuarios/{uid}/productos
    private fun coleccion(uid: String) =
        db.collection("usuarios").document(uid).collection("productos")

    fun escuchar(
        onCambio: (List<Producto>) -> Unit,
        onError: (String) -> Unit
    ): ListenerRegistration? {
        val uid = AuthRepositorio.uidActual() ?: return null
        return coleccion(uid).addSnapshotListener { snap, error ->
            if (error != null) {
                onError("No se pudieron cargar los productos")
                return@addSnapshotListener
            }
            val lista = snap?.documents?.map { d ->
                Producto(
                    id = d.id,
                    nombre = d.getString("nombre") ?: "",
                    codigo = d.getString("codigo") ?: "",
                    cantidad = (d.getLong("cantidad") ?: 0L).toInt()
                )
            } ?: emptyList()
            onCambio(lista)
        }
    }

    fun guardar(
        nombre: String, codigo: String, cantidad: Int,
        onOk: () -> Unit, onError: (String) -> Unit
    ) {
        val uid = AuthRepositorio.uidActual() ?: return onError("No hay sesión iniciada")
        val datos = mapOf(
            "nombre" to Validaciones.limpiar(nombre),
            "codigo" to Validaciones.limpiar(codigo),
            "cantidad" to cantidad
        )
        coleccion(uid).add(datos)
            .addOnSuccessListener { onOk() }
            .addOnFailureListener { onError("No se pudo guardar el producto") }
    }
}