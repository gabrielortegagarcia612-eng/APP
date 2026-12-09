package com.example.mibodega

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.mibodega.ui.theme.MiVodegaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Seguridad opcional: impide capturas de pantalla y vista previa en apps recientes.
        // Déjala comentada mientras necesites capturas para tu reporte.
        // window.setFlags(
        //     android.view.WindowManager.LayoutParams.FLAG_SECURE,
        //     android.view.WindowManager.LayoutParams.FLAG_SECURE
        // )

        enableEdgeToEdge()
        setContent {
            MiVodegaTheme {
                AppNav()
            }
        }
    }
}