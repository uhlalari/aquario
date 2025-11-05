package com.br.aquario.feature.aquarium.presentation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.br.aquario.feature.aquarium.components.AquariumCanvas

@Composable
fun AquariumScreen(
    viewModel: AquariumViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        var last = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val dtMs = (now - last) / 1_000_000L
            if (dtMs > 0) viewModel.dispatch(AquariumIntent.OnTick(dtMs))
            last = now
        }
    }

    AquariumCanvas(
        fishes = state.fishes,
        food = state.food,
        onIntent = viewModel::dispatch,
        onUpdateBounds = { w, h -> viewModel.setBounds(w, h) },
        modifier = Modifier.fillMaxSize()
    )
}
