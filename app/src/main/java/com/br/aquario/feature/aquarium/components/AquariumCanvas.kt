package com.br.aquario.feature.aquarium.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import com.br.aquario.feature.aquarium.components.BackgroundRenderer.drawAquariumBackground
import com.br.aquario.feature.aquarium.components.FishRenderer.drawTetraNeon
import com.br.aquario.feature.aquarium.components.FoodRenderer.drawFood
import com.br.aquario.feature.aquarium.model.Fish
import com.br.aquario.feature.aquarium.model.Food
import com.br.aquario.feature.aquarium.presentation.AquariumIntent

@Composable
fun AquariumCanvas(
    fishes: List<Fish>,
    food: List<Food>,
    onIntent: (AquariumIntent) -> Unit,
    onUpdateBounds: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val gestureModifier = createGestureModifier(onIntent)

    Canvas(modifier = modifier.fillMaxSize().then(gestureModifier)) {
        onUpdateBounds(size.width, size.height)
        
        drawAquariumBackground()
        renderDepthSortedItems(food, fishes)
    }
}

private fun createGestureModifier(onIntent: (AquariumIntent) -> Unit): Modifier {
    return Modifier
        .pointerInput(Unit) {
            detectTapGestures(
                onDoubleTap = { onIntent(AquariumIntent.OnDoubleTap(it)) }
            )
        }
        .pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    onIntent(AquariumIntent.OnDrag(down.position))
                    
                    do {
                        val event = awaitPointerEvent()
                        event.changes.forEach { change ->
                            if (change.pressed) {
                                onIntent(AquariumIntent.OnDrag(change.position))
                            }
                        }
                    } while (event.changes.any { it.pressed })
                    
                    onIntent(AquariumIntent.OnDragEnd)
                }
            }
        }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.renderDepthSortedItems(
    food: List<Food>,
    fishes: List<Fish>
) {
    val sortedFood = food.sortedBy { it.depth }
    val sortedFishes = fishes.sortedBy { it.depth }
    
    val allItems = (sortedFood.map { "food" to it } + sortedFishes.map { "fish" to it })
        .sortedBy { (type, item) ->
            when (type) {
                "food" -> (item as Food).depth
                else -> (item as Fish).depth
            }
        }
    
    allItems.forEach { (type, item) ->
        when (type) {
            "food" -> drawFood(item as Food)
            "fish" -> drawTetraNeon(item as Fish)
        }
    }
}
