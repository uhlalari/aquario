package com.br.aquario.feature.aquarium.model

import androidx.compose.ui.geometry.Offset

data class Fish(
    val id: Int,
    val position: Offset,
    val velocity: Offset,
    val depth: Float = 0.5f,  // 0.0 (fundo) a 1.0 (superfície)
    val targetDepth: Float = 0.5f,
    val maxSpeed: Float = 140f,
    val swimPhase: Float = 0f  // Fase da animação de nado (0 a 2π)
)
