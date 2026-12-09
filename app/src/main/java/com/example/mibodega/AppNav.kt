package com.example.mibodega

import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument

@Composable
fun AppNav() {
    val ctx = LocalContext.current
    val nav = rememberNavController()
    val ruta = nav.currentBackStackEntryAsState().value?.destination?.route
    val conBarra = ruta in listOf(Rutas.INICIO, Rutas.ESCANEAR, Rutas.PRODUCTOS)

    // Si la sesión se pierde, vuelve a Crear cuenta y borra el historial
    DisposableEffect(Unit) {
        var habiaSesion = AuthRepositorio.haySesion()
        val escucha = AuthRepositorio.alCambiarSesion { hay ->
            if (habiaSesion && !hay) {
                nav.navigate(Rutas.REGISTRO) { popUpTo(nav.graph.id) { inclusive = true } }
            }
            habiaSesion = hay
        }
        onDispose { AuthRepositorio.dejarDeEscuchar(escucha) }
    }

    // Un código leído (cámara) o escrito: si el producto existe se abre; si no, se registra
    fun procesarCodigo(codigo: String) {
        ProductosRepositorio.buscarPorCodigo(
            codigo,
            onResultado = { p ->
                if (p != null) nav.navigate("${Rutas.DETALLE}/${p.id}")
                else nav.navigate("${Rutas.REGISTRAR}?codigo=${Uri.encode(codigo)}")
            },
            onError = { Toast.makeText(ctx, it, Toast.LENGTH_SHORT).show() }
        )
    }

    Scaffold(bottomBar = { if (conBarra) BarraInferior(nav, ruta) }) { padding ->
        NavHost(
            navController = nav,
            startDestination = if (AuthRepositorio.haySesion()) Rutas.INICIO else Rutas.REGISTRO,
            modifier = Modifier.padding(padding)
        ) {
            composable(Rutas.REGISTRO) {
                RegistroScreen(
                    onCrear = {
                        nav.navigate(Rutas.INICIO) { popUpTo(Rutas.REGISTRO) { inclusive = true } }
                    },
                    onIrLogin = { nav.navigate(Rutas.LOGIN) }
                )
            }
            composable(Rutas.LOGIN) {
                LoginScreen(
                    onEntrar = {
                        nav.navigate(Rutas.INICIO) { popUpTo(Rutas.REGISTRO) { inclusive = true } }
                    },
                    onVolver = { nav.popBackStack() }
                )
            }
            composable(Rutas.INICIO) {
                var nombre by remember { mutableStateOf("") }
                LaunchedEffect(Unit) { AuthRepositorio.nombreUsuario { nombre = it } }
                InicioScreen(
                    nombre = nombre,
                    onEscanear = { nav.navigate(Rutas.ESCANEAR) },
                    onProductos = { nav.navigate(Rutas.PRODUCTOS) },
                    onRegistrar = { nav.navigate(Rutas.REGISTRAR) },
                    onCerrarSesion = { AuthRepositorio.cerrarSesion() }
                )
            }
            composable(Rutas.ESCANEAR) {
                EscanerScreen(
                    onCodigo = { procesarCodigo(it) },
                    onEscribir = { nav.navigate(Rutas.ESCRIBIR) },
                    onFoto = { nav.navigate("${Rutas.REGISTRAR}?foto=true") }
                )
            }
            // Escáner que regresa el código leído al formulario de registro
            composable(Rutas.ESCANEAR_CODIGO) {
                EscanerScreen(
                    onCodigo = { codigo ->
                        nav.previousBackStackEntry?.savedStateHandle?.set("codigo_escaneado", codigo)
                        nav.popBackStack()
                    },
                    onVolver = { nav.popBackStack() }
                )
            }
            composable(Rutas.ESCRIBIR) {
                EscribirCodigoScreen(
                    onBuscar = { procesarCodigo(it) },
                    onVolverCamara = { nav.popBackStack() }
                )
            }
            composable(Rutas.PRODUCTOS) {
                val lista = remember { mutableStateListOf<Producto>() }
                var error by remember { mutableStateOf<String?>(null) }
                DisposableEffect(Unit) {
                    val registro = ProductosRepositorio.escuchar(
                        onCambio = { nuevos ->
                            error = null
                            lista.clear()
                            lista.addAll(nuevos)
                        },
                        onError = { error = it }
                    )
                    onDispose { registro?.remove() }
                }
                ProductosScreen(
                    productos = lista,
                    error = error,
                    onAbrir = { id -> nav.navigate("${Rutas.DETALLE}/$id") },
                    onRegistrar = { nav.navigate(Rutas.REGISTRAR) }
                )
            }
            composable(
                Rutas.REGISTRAR_PATRON,
                arguments = listOf(
                    navArgument("codigo") { type = NavType.StringType; nullable = true; defaultValue = null },
                    navArgument("foto") { type = NavType.BoolType; defaultValue = false }
                )
            ) { entrada ->
                val devuelto by entrada.savedStateHandle
                    .getStateFlow<String?>("codigo_escaneado", null).collectAsState()
                RegistrarScreen(
                    codigoInicial = entrada.arguments?.getString("codigo"),
                    abrirCamara = entrada.arguments?.getBoolean("foto") ?: false,
                    codigoEscaneado = devuelto,
                    onCodigoUsado = { entrada.savedStateHandle["codigo_escaneado"] = null },
                    onEscanearCodigo = { nav.navigate(Rutas.ESCANEAR_CODIGO) },
                    onVolver = { nav.popBackStack() },
                    onGuardado = {
                        nav.navigate(Rutas.PRODUCTOS) {
                            popUpTo(Rutas.INICIO) { saveState = true }
                            launchSingleTop = true
                        }
                    }
                )
            }
            composable("${Rutas.DETALLE}/{id}") { entrada ->
                DetalleScreen(
                    id = entrada.arguments?.getString("id") ?: "",
                    onVolver = { nav.popBackStack() }
                )
            }
        }
    }
}

@Composable
private fun BarraInferior(nav: NavController, rutaActual: String?) {
    val items = listOf(
        Triple(Rutas.INICIO, "Inicio", Icons.Outlined.Home),
        Triple(Rutas.ESCANEAR, "Escanear", Icons.Outlined.QrCodeScanner),
        Triple(Rutas.PRODUCTOS, "Productos", Icons.Outlined.Inventory2)
    )
    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
        items.forEach { (ruta, texto, icono: ImageVector) ->
            NavigationBarItem(
                selected = rutaActual == ruta,
                onClick = {
                    nav.navigate(ruta) {
                        popUpTo(Rutas.INICIO) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(icono, contentDescription = texto) },
                label = { Text(texto) }
            )
        }
    }
}
