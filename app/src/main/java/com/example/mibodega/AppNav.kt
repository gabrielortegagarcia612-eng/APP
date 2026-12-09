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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument

@Composable
fun AppNav() {
    val context = LocalContext.current
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val showBar = currentRoute in listOf(Rutas.INICIO, Rutas.PRODUCTOS, Rutas.ESCANEAR)

    DisposableEffect(nav) {
        var hadSession = AuthRepositorio.haySesion()
        val listener = AuthRepositorio.alCambiarSesion { hasSession ->
            if (hadSession && !hasSession) {
                nav.navigate(Rutas.LOGIN) {
                    popUpTo(nav.graph.id) { inclusive = true }
                    launchSingleTop = true
                }
            }
            hadSession = hasSession
        }
        onDispose { AuthRepositorio.dejarDeEscuchar(listener) }
    }

    fun buscarCodigo(code: String) {
        ProductosRepositorio.buscarPorCodigo(
            code,
            onResultado = { product ->
                if (product != null) nav.navigate("${Rutas.DETALLE}/${product.id}")
                else nav.navigate("${Rutas.REGISTRAR}?codigo=${Uri.encode(code)}")
            },
            onError = { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
        )
    }

    Scaffold(bottomBar = { if (showBar) BottomBar(nav, currentRoute) }) { padding ->
        NavHost(
            navController = nav,
            startDestination = if (AuthRepositorio.haySesion()) Rutas.INICIO else Rutas.LOGIN,
            modifier = Modifier.padding(padding)
        ) {
            composable(Rutas.LOGIN) {
                LoginScreen(
                    onEntrar = {
                        nav.navigate(Rutas.INICIO) {
                            popUpTo(Rutas.LOGIN) { inclusive = true }
                        }
                    },
                    onVolver = {
                        nav.navigate(Rutas.REGISTRO) {
                            popUpTo(Rutas.LOGIN) { inclusive = true }
                        }
                    }
                )
            }
            composable(Rutas.REGISTRO) {
                RegistroScreen(
                    onCrear = {
                        nav.navigate(Rutas.INICIO) {
                            popUpTo(Rutas.REGISTRO) { inclusive = true }
                        }
                    },
                    onIrLogin = { nav.popBackStack() }
                )
            }
            composable(Rutas.INICIO) {
                var name by remember { mutableStateOf("") }
                LaunchedEffect(Unit) { AuthRepositorio.nombreUsuario { name = it } }
                InicioScreen(
                    nombre = name.ifBlank { "usuario" },
                    onEscanear = { nav.navigate(Rutas.ESCANEAR) },
                    onProductos = { nav.navigate(Rutas.PRODUCTOS) },
                    onRegistrar = { nav.navigate(Rutas.REGISTRAR) },
                    onCerrarSesion = { AuthRepositorio.cerrarSesion() }
                )
            }
            composable(Rutas.ESCANEAR) {
                BuscarCodigoScreen(
                    onBuscar = ::buscarCodigo,
                    onRegistrarManual = { nav.navigate(Rutas.REGISTRAR) },
                    onVolver = { nav.popBackStack() }
                )
            }
            composable(Rutas.PRODUCTOS) {
                val products = remember { mutableStateListOf<Producto>() }
                var error by remember { mutableStateOf<String?>(null) }
                DisposableEffect(Unit) {
                    val registration = ProductosRepositorio.escuchar(
                        onCambio = { values ->
                            products.clear()
                            products.addAll(values)
                            error = null
                        },
                        onError = { error = it }
                    )
                    onDispose { registration?.remove() }
                }
                ProductosScreen(
                    productos = products,
                    error = error,
                    onAbrir = { id -> nav.navigate("${Rutas.DETALLE}/$id") },
                    onRegistrar = { nav.navigate(Rutas.REGISTRAR) }
                )
            }
            composable(
                route = Rutas.REGISTRAR_PATRON,
                arguments = listOf(
                    navArgument("codigo") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { entry ->
                RegistrarScreen(
                    codigoInicial = entry.arguments?.getString("codigo"),
                    onVolver = { nav.popBackStack() },
                    onGuardado = {
                        nav.navigate(Rutas.PRODUCTOS) {
                            popUpTo(Rutas.INICIO)
                            launchSingleTop = true
                        }
                    }
                )
            }
            composable(
                route = "${Rutas.DETALLE}/{id}",
                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) { entry ->
                DetalleScreen(
                    id = entry.arguments?.getString("id").orEmpty(),
                    onVolver = { nav.popBackStack() }
                )
            }
        }
    }
}

@Composable
private fun BottomBar(nav: NavController, currentRoute: String?) {
    val items = listOf(
        Triple(Rutas.INICIO, "Inicio", Icons.Outlined.Home),
        Triple(Rutas.ESCANEAR, "Buscar", Icons.Outlined.QrCodeScanner),
        Triple(Rutas.PRODUCTOS, "Productos", Icons.Outlined.Inventory2)
    )
    NavigationBar {
        items.forEach { (route, label, icon) ->
            NavigationBarItem(
                selected = currentRoute == route,
                onClick = {
                    nav.navigate(route) {
                        popUpTo(Rutas.INICIO) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(icon, contentDescription = label) },
                label = { Text(label) }
            )
        }
    }
}

@Composable
private fun BuscarCodigoScreen(
    onBuscar: (String) -> Unit,
    onRegistrarManual: () -> Unit,
    onVolver: () -> Unit
) {
    var code by remember { mutableStateOf("") }
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Buscar producto", style = MaterialTheme.typography.headlineMedium)
        Text("Introduce el código de barras o QR del producto. La lectura con cámara aún no está implementada.")
        OutlinedTextField(
            value = code,
            onValueChange = { code = it.trimStart() },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Código del producto") },
            singleLine = true
        )
        Button(
            onClick = { onBuscar(code.trim()) },
            enabled = code.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) { Text("Buscar") }
        OutlinedButton(onClick = onRegistrarManual, modifier = Modifier.fillMaxWidth()) {
            Text("Registrar sin código leído")
        }
        TextButton(onClick = onVolver) { Text("Volver") }
    }
}
