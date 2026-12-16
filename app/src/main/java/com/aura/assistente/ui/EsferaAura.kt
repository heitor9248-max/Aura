package com.aura.assistente.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

/** Esfera luminosa que pulsa enquanto a Aura escuta ou pensa. */
@Composable
fun EsferaAura(ativa: Boolean, modifier: Modifier = Modifier) {
    val transicao = rememberInfiniteTransition(label = "esfera")
    val pulso by transicao.animateFloat(
        initialValue = 0.85f, targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse),
        label = "pulso"
    )
    val rotacao by transicao.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(6000, easing = LinearEasing)),
        label = "rotacao"
    )

    val escala = if (ativa) pulso else 0.95f

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(220.dp)) {
            val centro = Offset(size.width / 2f, size.height / 2f)
            val raio = size.minDimension / 2f * escala

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x5522D3EE), Color(0x000B1B3A)),
                    center = centro, radius = raio * 1.6f),
                radius = raio * 1.6f, center = centro)

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF67E8F9), Color(0xFF22D3EE),
                                    Color(0xFF4C1D95)),
                    center = centro, radius = raio),
                radius = raio, center = centro)

            drawArc(
                color = Color(0xFFA78BFA),
                startAngle = rotacao, sweepAngle = 120f,
                useCenter = false,
                topLeft = Offset(centro.x - raio * 1.15f, centro.y - raio * 1.15f),
                size = Size(raio * 2.3f, raio * 2.3f),
                style = Stroke(width = 5f))
        }
    }
}
