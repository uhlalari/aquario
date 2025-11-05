package com.br.aquario.feature.aquarium.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope

object BackgroundRenderer {
    
    fun DrawScope.drawAquariumBackground() {
        drawGradient()
        drawLightWaves()
    }
    
    private fun DrawScope.drawGradient() {
        val gradient = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF4FC3F7),
                Color(0xFF0277BD),
                Color(0xFF01579B)
            )
        )
        drawRect(brush = gradient, size = size)
    }
    
    private fun DrawScope.drawLightWaves() {
        drawLightWave(
            center = Offset(size.width * 0.3f, size.height * 0.2f),
            radius = size.width * 0.4f,
            alpha = 0.3f
        )
        
        drawLightWave(
            center = Offset(size.width * 0.7f, size.height * 0.4f),
            radius = size.width * 0.5f,
            alpha = 0.2f
        )
    }
    
    private fun DrawScope.drawLightWave(center: Offset, radius: Float, alpha: Float) {
        val lightWave = Brush.radialGradient(
            colors = listOf(
                Color(0xFF81D4FA).copy(alpha = alpha),
                Color.Transparent
            ),
            center = center,
            radius = radius
        )
        drawRect(brush = lightWave, size = size)
    }
}
