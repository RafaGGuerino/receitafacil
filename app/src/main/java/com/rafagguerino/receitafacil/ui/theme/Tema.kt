package com.rafagguerino.receitafacil.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Mesmas cores da versão em XML (antigo colors.xml)
val Laranja = Color(0xFFFF5722)
val LaranjaEscuro = Color(0xFFE64A19)
val LaranjaClaro = Color(0xFFFFCCBC)
val Amarelo = Color(0xFFFFC107)
val Fundo = Color(0xFFF5F5F6)
val TextoPrimario = Color(0xFF212121)
val TextoSecundario = Color(0xFF757575)
val Placeholder = Color(0xFFE0E0E0)
val FundoSelo = Color(0xCC212121)

private val CoresClaras = lightColorScheme(
    primary = Laranja,
    onPrimary = Color.White,
    primaryContainer = LaranjaClaro,
    onPrimaryContainer = LaranjaEscuro,
    secondary = Amarelo,
    onSecondary = Color.Black,
    background = Fundo,
    onBackground = TextoPrimario,
    surface = Color.White,
    onSurface = TextoPrimario,
    onSurfaceVariant = TextoSecundario
)

/** Tema do app. Fica sempre claro: as cores foram pensadas para fundo claro. */
@Composable
fun ReceitaFacilTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = CoresClaras, content = content)
}
