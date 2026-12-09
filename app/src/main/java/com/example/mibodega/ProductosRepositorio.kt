package com.example.mibodega

import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

object ProductosRepositorio {
    private val db = FirebaseFirestore.getInstance()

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
        val uid = AuthRepositorio.uidActual()
            ?: return null.also { onError("Inicia sesión para consultar tu inventario.") }
        return coleccion(uid).addSnapshotListener { snapshot, error ->
            if (error != null) {
                onError("No se pudieron cargar los productos. Comprueba la conexión y las reglas de Firestore.")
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
        val cleanCode = Validaciones.limpiar(codigo)
        if (cleanCode.isBlank() || cleanCode.length > 64) {
            return onError("Escribe un código válido de hasta 64 caracteres.")
        }

        coleccion(uid).whereEqualTo("codigo", cleanCode).limit(1).get()
            .addOnSuccessListener { result ->
                onResultado(result.documents.firstOrNull()?.let(::convertir))
            }
            .addOnFailureListener {
                onError("No se pudo buscar el producto. Comprueba la conexión y Firestore.")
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
        val cleanName = Validaciones.limpiar(nombre)
        val cleanCode = Validaciones.limpiar(codigo)
        if (cleanName.length !in 1..100 || cleanCode.length !in 1..64 || cantidad !in 0..1_000_000) {
            return onError("Revisa el nombre, el código y la cantidad.")
        }

        val products = coleccion(uid)
        products.whereEqualTo("codigo", cleanCode).limit(1).get()
            .addOnSuccessListener { existing ->
                if (!existing.isEmpty) {
                    onError("Ya existe un producto con ese código.")
                    return@addOnSuccessListener
                }
                val data = mapOf(
                    "nombre" to cleanName,
                    "codigo" to cleanCode,
                    "cantidad" to cantidad
                )
                products.add(data)
                    .addOnSuccessListener { onOk() }
                    .addOnFailureListener {
                        onError("No se pudo guardar. Comprueba las reglas de seguridad de Firestore.")
                    }
            }
            .addOnFailureListener {
                onError("No se pudo comprobar si el código ya existe.")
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
            .addOnSuccessListener { document ->
                onResultado(if (document.exists()) convertir(document) else null)
            }
            .addOnFailureListener { onError("No se pudo cargar el producto.") }
    }

    fun actualizarCantidad(
        id: String,
        cantidad: Int,
        onOk: () -> Unit,
        onError: (String) -> Unit
    ) {
        val uid = AuthRepositorio.uidActual()
            ?: return onError("No hay sesión iniciada.")
        if (cantidad !in 0..1_000_000) {
            return onError("La cantidad debe estar entre 0 y 1,000,000.")
        }
        coleccion(uid).document(id).update("cantidad", cantidad)
            .addOnSuccessListener { onOk() }
            .addOnFailureListener { onError("No se pudo actualizar. Comprueba las reglas de Firestore.") }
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
            .addOnFailureListener { onError("No se pudo eliminar el producto.") }
    }
}
