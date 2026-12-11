package com.rafagguerino.receitafacil

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.rafagguerino.receitafacil.navigation.NavegacaoApp
import com.rafagguerino.receitafacil.ui.theme.ReceitaFacilTheme

/**
 * Única Activity do app. Toda a interface é feita em Jetpack Compose e a troca
 * de telas é feita pelo Navigation 3 (ver NavegacaoApp).
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        // Ícones claros na barra de status, que fica sobre a barra superior laranja
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        super.onCreate(savedInstanceState)

        val container = (application as ReceitaFacilApp).container

        setContent {
            ReceitaFacilTheme {
                NavegacaoApp(container)
            }
        }
    }
}
