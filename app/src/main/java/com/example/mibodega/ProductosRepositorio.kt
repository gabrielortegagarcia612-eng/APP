package com.example.mibodega

import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

object ProductosRepositorio {
    private val db = FirebaseFirestore.getInstance()

    // Cada usuario solo consulta su propia colección.
    private fun coleccion(uid: String) =
        db.collection("usuarios").document(uid).collection("productos")

    private fun convertir(documento: DocumentSnapshot): Producto = Producto(
        id = documento.id,
        nombre = documento.getString("nombre").orEmpty(),
        codigo = documento.getString("codigo").orEmpty(),
        cantidad = (documento.getLong("cantidad") ?: 0L)
            .coerceIn(0L, 1_000_000L)
            .toInt()
    )

    fun escuchar(
        onCambio: (List<Producto>) -> Unit,
        onError: (String) -> Unit
    ): ListenerRegistration? {
        val uid = AuthRepositorio.uidActual() ?: return null
        return coleccion(uid).addSnapshotListener { snapshot, error ->
            if (error != null) {
                onError("No se pudieron cargar los productos. Revisa tu conexión y los permisos de Firestore.")
                return@addSnapshotListener
            }
            onCambio(snapshot?.documents?.map(::convertir).orEmpty())
        }
    }

    fun buscarPorCodigo(
        codigo: String,
        onResultado: (Producto?) -> Unit,
        onError: (String) -> Unit
    ) {
        val uid = AuthRepositorio.uidActual()
            ?: return onError("Inicia sesión para buscar productos.")
        val codigoLimpio = Validaciones.limpiar(codigo)
        if (codigoLimpio.isBlank()) return onError("Escribe un código válido.")

        coleccion(uid)
            .whereEqualTo("codigo", codigoLimpio)
            .limit(1)
            .get()
            .addOnSuccessListener { resultado ->
                onResultado(resultado.documents.firstOrNull()?.let(::convertir))
            }
            .addOnFailureListener {
                onError("No se pudo buscar el producto. Comprueba tu conexión y Firestore.")
            }
    }

    fun guardar(
        nombre: String,
        codigo: String,
        cantidad: Int,
        onOk: () -> Unit,
        onError: (String) -> Unit
    ) {
        val uid = AuthRepositorio.uidActual()
            ?: return onError("No hay sesión iniciada.")
        val nombreLimpio = Validaciones.limpiar(nombre)
        val codigoLimpio = Validaciones.limpiar(codigo)

        if (nombreLimpio.isBlank() || codigoLimpio.isBlank() || cantidad !in 0..1_000_000) {
            return onError("Revisa el nombre, el código y la cantidad.")
        }

        val productos = coleccion(uid)
        productos.whereEqualTo("codigo", codigoLimpio).limit(1).get()
            .addOnSuccessListener { existentes ->
                if (!existentes.isEmpty) {
                    onError("Ya existe un producto con ese código.")
                } else {
                    val datos = mapOf(
                        "nombre" to nombreLimpio,
                        "codigo" to codigoLimpio,
                        "cantidad" to cantidad
                    )
                    productos.add(datos)
                        .addOnSuccessListener { onOk() }
                        .addOnFailureListener {
                            onError("No se pudo guardar el producto. Revisa los permisos de Firestore.")
                        }
                }
            }
            .addOnFailureListener {
                onError("No se pudo validar el código del producto.")
            }
    }

    fun obtener(
        id: String,
        onResultado: (Producto?) -> Unit,
        onError: (String) -> Unit
    ) {
        val uid = AuthRepositorio.uidActual()
            ?: return onError("Inicia sesión para consultar este producto.")
        coleccion(uid).document(id).get()
            .addOnSuccessListener { documento ->
                onResultado(if (documento.exists()) convertir(documento) else null)
            }
            .addOnFailureListener {
                onError("No se pudo cargar el producto.")
            }
    }

    fun actualizarCantidad(
        id: String,
        cantidad: Int,
        onError: (String) -> Unit
    ) {
        val uid = AuthRepositorio.uidActual()
            ?: return onError("No hay sesión iniciada.")
        if (cantidad !in 0..1_000_000) return onError("La cantidad está fuera del rango permitido.")

        coleccion(uid).document(id).update("cantidad", cantidad)
            .addOnFailureListener {
                onError("No se pudo actualizar la cantidad.")
            }
    }

    fun eliminar(
        id: String,
        onOk: () -> Unit,
        onError: (String) -> Unit
    ) {
        val uid = AuthRepositorio.uidActual()
            ?: return onError("No hay sesión iniciada.")
        coleccion(uid).document(id).delete()
            .addOnSuccessListener { onOk() }
            .addOnFailureListener {
                onError("No se pudo eliminar el producto.")
            }
    }
}
