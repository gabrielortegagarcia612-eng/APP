package com.example.mibodega

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FirebaseFirestore

object AuthRepositorio {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    // ¿Hay una sesión iniciada?
    fun haySesion() = auth.currentUser != null

    // Identificador único del usuario actual (lo usa la base de datos)
    fun uidActual(): String? = auth.currentUser?.uid

    fun crearCuenta(
        tipo: String, nombre: String, correo: String, clave: String,
        onOk: () -> Unit, onError: (String) -> Unit
    ) {
        auth.createUserWithEmailAndPassword(correo, clave)
            .addOnSuccessListener { resultado ->
                val uid = resultado.user?.uid
                    ?: return@addOnSuccessListener onError("No se pudo crear la cuenta")
                // Se guarda SOLO nombre, correo y tipo. Nunca la contraseña.
                db.collection("usuarios").document(uid)
                    .set(mapOf("tipo" to tipo, "nombre" to nombre, "correo" to (resultado.user?.email ?: correo)))
                    .addOnSuccessListener { onOk() }
                    .addOnFailureListener { e ->
                        // Si no se pudo guardar el perfil, se borra la cuenta para no dejarla a medias
                        resultado.user?.delete()
                        onError(mensajeError(e))
                    }
            }
            .addOnFailureListener { onError(mensajeError(it)) }
    }

    fun iniciarSesion(correo: String, clave: String, onOk: () -> Unit, onError: (String) -> Unit) {
        auth.signInWithEmailAndPassword(correo, clave)
            .addOnSuccessListener { onOk() }
            .addOnFailureListener { onError(mensajeError(it)) }
    }

    fun cerrarSesion() = auth.signOut()

    // JWT: Firebase Auth entrega un token de identidad (JWT firmado) al iniciar sesión.
    // El SDK lo guarda, lo renueva solo (dura 1 hora) y lo adjunta a cada petición a
    // Firestore; las reglas de seguridad lo validan en el servidor (request.auth.uid).
    // Esta función permite obtenerlo (por ejemplo, para enviarlo a una API propia).
    fun obtenerToken(forzarRenovar: Boolean, onOk: (String) -> Unit, onError: (String) -> Unit) {
        val usuario = auth.currentUser ?: return onError("No hay sesión iniciada")
        usuario.getIdToken(forzarRenovar)
            .addOnSuccessListener { r -> r.token?.let(onOk) ?: onError("Sin token") }
            .addOnFailureListener { onError("No se pudo obtener el token") }
    }

    // Trae el nombre guardado en el perfil, para el saludo de Inicio
    fun nombreUsuario(onResultado: (String) -> Unit) {
        val uid = uidActual() ?: return
        db.collection("usuarios").document(uid).get()
            .addOnSuccessListener { onResultado(it.getString("nombre") ?: "") }
            .addOnFailureListener { onResultado("") }
    }

    // Avisa cada vez que la sesión cambia (entra o sale alguien)
    fun alCambiarSesion(accion: (Boolean) -> Unit): FirebaseAuth.AuthStateListener {
        val escucha = FirebaseAuth.AuthStateListener { accion(it.currentUser != null) }
        auth.addAuthStateListener(escucha)
        return escucha
    }

    fun dejarDeEscuchar(escucha: FirebaseAuth.AuthStateListener) =
        auth.removeAuthStateListener(escucha)

    // Mensajes genéricos: no revelan si falló el correo o la contraseña
    private fun mensajeError(e: Exception): String = when (e) {
        is FirebaseAuthInvalidCredentialsException,
        is FirebaseAuthInvalidUserException -> "Correo o contraseña incorrectos"
        is FirebaseAuthUserCollisionException -> "Ya existe una cuenta con ese correo"
        is FirebaseAuthWeakPasswordException -> "La contraseña es muy débil"
        is FirebaseNetworkException -> "Sin conexión a internet"
        is FirebaseTooManyRequestsException -> "Demasiados intentos. Espera un momento"
        else -> "Ocurrió un error. Intenta de nuevo"
    }
}