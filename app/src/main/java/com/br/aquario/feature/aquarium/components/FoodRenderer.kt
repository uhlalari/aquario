package com.br.aquario.feature.aquarium.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.br.aquario.feature.aquarium.model.Food

object FoodRenderer {
    
    fun DrawScope.drawFood(food: Food) {
        val scale = calculateScale(food.depth)
        val alpha = calculateAlpha(food.depth)
        
        drawCircle(
            color = Color(0xFFFFD54F).copy(alpha = alpha),
            radius = (food.radius + 1f) * scale,
            center = food.position
        )
        
        drawCircle(
            color = Color(0xFFFFF176).copy(alpha = alpha),
            radius = food.radius * scale,
            center = food.position
        )
    }
    
    private fun calculateScale(depth: Float): Float = 0.5f + depth * 0.5f
    
    private fun calculateAlpha(depth: Float): Float = 0.6f + depth * 0.4f
}
