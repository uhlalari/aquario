package com.br.aquario.feature.aquarium.presentation

import androidx.compose.ui.geometry.Offset
import com.br.aquario.feature.aquarium.model.Fish
import com.br.aquario.feature.aquarium.model.Food

data class AquariumState(
    val fishes: List<Fish> = emptyList(),
    val food: List<Food> = emptyList(),
    val touchTarget: Offset? = null,
    val isDragging: Boolean = false
)
