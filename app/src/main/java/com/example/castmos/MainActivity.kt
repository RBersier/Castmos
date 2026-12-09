package com.example.castmos

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.castmos.state.CastmosViewModel
import com.example.castmos.ui.CastmosApp
import com.example.castmos.ui.theme.CastmosTheme

class MainActivity : ComponentActivity() {

    private val viewModel: CastmosViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Barres système claires sur fond sombre, quel que soit le thème de l'appareil.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            CastmosTheme {
                CastmosApp(viewModel)
            }
        }
    }
}
