package com.br.aquario.feature.aquarium.presentation

import androidx.compose.ui.geometry.Offset

sealed interface AquariumIntent {
    data class OnTap(val position: Offset): AquariumIntent
    data class OnDoubleTap(val position: Offset): AquariumIntent
    data class OnDrag(val position: Offset): AquariumIntent
    data object OnDragEnd: AquariumIntent
    data class OnTick(val deltaMillis: Long): AquariumIntent
}
