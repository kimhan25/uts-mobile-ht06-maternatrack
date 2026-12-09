package com.maternatrack.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.maternatrack.app.ui.MaternaTrackApp
import com.maternatrack.app.ui.theme.MaternaTrackTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Latar aplikasi selalu terang, jadi ikon status bar dan navigasi dipaksa gelap
        // (juga saat ponsel memakai tema gelap) agar tetap terlihat di atas latar putih
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        setContent {
            MaternaTrackTheme {
                MaternaTrackApp()
            }
        }
    }
}
