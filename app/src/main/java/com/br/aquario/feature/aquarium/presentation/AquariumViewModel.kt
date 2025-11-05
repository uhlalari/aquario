package com.br.aquario.feature.aquarium.presentation

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.br.aquario.feature.aquarium.model.Fish
import com.br.aquario.feature.aquarium.model.FishFactory
import com.br.aquario.feature.aquarium.model.Food
import com.br.aquario.feature.aquarium.usecase.UpdateFishPositionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.PI

@HiltViewModel
class AquariumViewModel @Inject constructor(
    private val update: UpdateFishPositionsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(
        AquariumState(
            fishes = FishFactory.initialSchool(count = 12),
            food = emptyList()
        )
    )
    val state: StateFlow<AquariumState> = _state.asStateFlow()

    private var bounds: Rect = Rect(0f, 0f, 1080f, 1920f)

    fun setBounds(width: Float, height: Float) {
        bounds = Rect(0f, 0f, width, height)
    }

    fun dispatch(intent: AquariumIntent) {
        when (intent) {
            is AquariumIntent.OnTap -> _state.update { it.copy(touchTarget = intent.position) }
            is AquariumIntent.OnDoubleTap -> {
                // Gerar múltiplas migalhas (5-8 migalhas) espalhadas ao redor do ponto clicado
                val crumbCount = (5..8).random()
                val newCrumbs = List(crumbCount) { i ->
                    val offsetX = (kotlin.random.Random.nextFloat() - 0.5f) * 40f
                    val offsetY = (kotlin.random.Random.nextFloat() - 0.5f) * 40f
                    val crumbPosition = Offset(
                        intent.position.x + offsetX,
                        intent.position.y + offsetY
                    )
                    Food(position = crumbPosition)
                }
                _state.update { it.copy(food = it.food + newCrumbs) }
            }
            is AquariumIntent.OnDrag -> _state.update { it.copy(touchTarget = intent.position, isDragging = true) }
            is AquariumIntent.OnDragEnd -> _state.update { it.copy(isDragging = false, touchTarget = null) }
            is AquariumIntent.OnTick -> onTick(intent.deltaMillis)
        }
    }

    private fun onTick(deltaMillis: Long) {
        val dt = (deltaMillis.coerceAtLeast(0)).toFloat() / 1000f
        if (dt <= 0f) return
        val current = _state.value
        
        // Atualizar peixes e comida
        val result = update.update(
            fishes = current.fishes,
            food = current.food,
            bounds = bounds,
            target = current.touchTarget,
            dt = dt
        )
        
        _state.update { it.copy(
            fishes = result.fishes,
            food = result.food
        ) }
    }
}
