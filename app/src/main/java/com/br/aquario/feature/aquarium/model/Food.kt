package com.br.aquario.feature.aquarium.model

import androidx.compose.ui.geometry.Offset

data class Food(
    val position: Offset,
    val depth: Float = 1.0f,  // Começa na superfície
    val sinkSpeed: Float = 0.15f,  // Velocidade de afundamento
    val radius: Float = 5f
)
