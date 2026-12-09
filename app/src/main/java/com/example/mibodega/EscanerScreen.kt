package com.example.mibodega

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

@Composable
fun EscanerScreen(onCodigo: (String) -> Unit, onVolver: () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var permisoConcedido by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var errorCamara by remember { mutableStateOf<String?>(null) }
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        permisoConcedido = concedido
        if (!concedido) errorCamara = "Se necesita permiso de cámara para leer códigos."
    }

    LaunchedEffect(Unit) {
        if (!permisoConcedido) launcher.launch(Manifest.permission.CAMERA)
    }

    Column(
        Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Escanear código", style = MaterialTheme.typography.headlineMedium)
        Text("Centra el código de barras o QR dentro de la cámara.")
        errorCamara?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        if (permisoConcedido) {
            val scanner = remember { BarcodeScanning.getClient() }
            val executor = remember { Executors.newSingleThreadExecutor() }
            val providerFuture = remember(context) { ProcessCameraProvider.getInstance(context) }
            val yaLeido = remember { AtomicBoolean(false) }
            val onCodigoActualizado by rememberUpdatedState(onCodigo)

            AndroidView(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                factory = { viewContext ->
                    PreviewView(viewContext).also { previewView ->
                        providerFuture.addListener({
                            try {
                                val provider = providerFuture.get()
                                val preview = Preview.Builder().build().also {
                                    it.setSurfaceProvider(previewView.surfaceProvider)
                                }
                                val analysis = ImageAnalysis.Builder()
                                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                    .build()

                                analysis.setAnalyzer(executor) { imageProxy ->
                                    val mediaImage = imageProxy.image
                                    if (mediaImage == null) {
                                        imageProxy.close()
                                    } else {
                                        val input = InputImage.fromMediaImage(
                                            mediaImage,
                                            imageProxy.imageInfo.rotationDegrees
                                        )
                                        scanner.process(input)
                                            .addOnSuccessListener { barcodes ->
                                                val code = barcodes.firstNotNullOfOrNull { it.rawValue }
                                                if (!code.isNullOrBlank() && yaLeido.compareAndSet(false, true)) {
                                                    onCodigoActualizado(code)
                                                }
                                            }
                                            .addOnFailureListener {
                                                // Los fotogramas siguientes vuelven a intentar la lectura.
                                            }
                                            .addOnCompleteListener { imageProxy.close() }
                                    }
                                }

                                provider.unbindAll()
                                provider.bindToLifecycle(
                                    lifecycleOwner,
                                    CameraSelector.DEFAULT_BACK_CAMERA,
                                    preview,
                                    analysis
                                )
                            } catch (exception: Exception) {
                                errorCamara = "No se pudo iniciar la cámara: ${exception.localizedMessage ?: "error desconocido"}"
                            }
                        }, ContextCompat.getMainExecutor(viewContext))
                    }
                }
            )

            DisposableEffect(providerFuture, scanner, executor) {
                onDispose {
                    if (providerFuture.isDone) {
                        runCatching { providerFuture.get().unbindAll() }
                    }
                    scanner.close()
                    executor.shutdown()
                }
            }
        } else {
            Button(onClick = { launcher.launch(Manifest.permission.CAMERA) }) {
                Text("Permitir cámara")
            }
        }

        OutlinedButton(onClick = onVolver, modifier = Modifier.fillMaxWidth()) {
            Text("Volver")
        }
    }
}
