package com.aura.assistente

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.runtime.Composable
import com.aura.assistente.ui.TelaAura

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color(0xFF0B1B3A).toArgb()
        setContent { TemaAura { TelaAura() } }
    }
}

@Composable
fun TemaAura(conteudo: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Color(0xFF22D3EE),
            secondary = Color(0xFF7C3AED),
            background = Color(0xFF0B1B3A),
            surface = Color(0xFF1E293B)
        ),
        content = conteudo
    )
}
