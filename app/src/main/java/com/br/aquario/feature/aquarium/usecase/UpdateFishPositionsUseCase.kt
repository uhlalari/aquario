package com.br.aquario.feature.aquarium.usecase

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import com.br.aquario.feature.aquarium.model.Fish
import com.br.aquario.feature.aquarium.model.Food
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.abs
import kotlin.math.PI
import kotlin.random.Random

class UpdateFishPositionsUseCase(
    private val rng: Random
) {
    data class UpdateResult(
        val fishes: List<Fish>,
        val food: List<Food>
    )

    fun update(
        fishes: List<Fish>,
        food: List<Food>,
        bounds: Rect,
        target: Offset?,
        dt: Float
    ): UpdateResult {
        val eatingDistance = 25f
        val separationDistance = 80f
        
        val updatedFood = food.mapNotNull { foodItem ->
            val newDepth = (foodItem.depth - foodItem.sinkSpeed * dt).coerceAtLeast(0f)
            
            val isEaten = fishes.any { fish ->
                val distance = (fish.position - foodItem.position).getDistance()
                val depthDiff = abs(fish.depth - newDepth)
                val speed = fish.velocity.getDistance()
                
                distance < 15f && depthDiff < 0.2f && speed > 20f
            }
            
            if (isEaten || newDepth <= 0.01f) {
                null
            } else {
                foodItem.copy(depth = newDepth)
            }
        }

        val updatedFishes = fishes.map { fish ->
            val behaviorForce = when {
                target != null -> seek(fish, target) * 1.2f
                updatedFood.isNotEmpty() -> seekNearestFoodInDepth(fish, updatedFood) * 0.8f
                else -> wander(fish)
            }
            
            val separationForce = calculateSeparation(fish, fishes, separationDistance)
            
            val totalForce = behaviorForce + separationForce * 8.0f
            
            val acceleration = totalForce * dt
            val newVel = clamp(fish.velocity + acceleration, fish.maxSpeed)
            val newPos = fish.position + newVel * dt
            val bounced = bounce(newPos, newVel, bounds)
            
            val depthChange = (fish.targetDepth - fish.depth) * 0.8f * dt
            val newDepth = (fish.depth + depthChange).coerceIn(0f, 1f)
            
            val newTargetDepth = if (rng.nextFloat() < 0.008f) {
                rng.nextFloat()
            } else {
                fish.targetDepth
            }
            
            val speed = newVel.getDistance()
            val swimSpeed = 8f + (speed / fish.maxSpeed) * 4f
            val newSwimPhase = (fish.swimPhase + swimSpeed * dt) % (2f * PI.toFloat())
            
            fish.copy(
                position = bounced.pos,
                velocity = bounced.vel,
                depth = newDepth,
                targetDepth = newTargetDepth,
                swimPhase = newSwimPhase
            )
        }

        return UpdateResult(updatedFishes, updatedFood)
    }
    
    private fun calculateSeparation(fish: Fish, allFishes: List<Fish>, minDistance: Float): Offset {
        var steer = Offset.Zero
        var count = 0
        
        allFishes.forEach { other ->
            if (other.id != fish.id) {
                val diff = fish.position - other.position
                val distance = diff.getDistance()
                val depthDiff = abs(fish.depth - other.depth)
                
                if (distance > 0.1f && distance < minDistance) {
                    val strength = (minDistance - distance) / minDistance
                    val direction = diff.normalize()
                    
                    val depthMultiplier = if (depthDiff < 0.2f) 2.0f else 1.0f
                    
                    steer += direction * strength * depthMultiplier
                    count++
                }
            }
        }
        
        return if (count > 0) {
            (steer / count.toFloat()) * fish.maxSpeed
        } else {
            Offset.Zero
        }
    }

    private fun seek(fish: Fish, target: Offset): Offset {
        val desired = (target - fish.position).normalize() * fish.maxSpeed
        return desired - fish.velocity
    }

    private fun seekNearestFoodInDepth(fish: Fish, foods: List<Food>): Offset {
        if (foods.isEmpty()) return Offset.Zero
        
        val nearest = foods.minByOrNull { food ->
            val distance = (fish.position - food.position).getDistance()
            val depthDiff = abs(fish.depth - food.depth)
            distance + (depthDiff * 200f)
        }
        
        return if (nearest != null) {
            val depthDiff = abs(fish.depth - nearest.depth)
            
            if (depthDiff > 0.3f) {
                Offset.Zero
            } else {
                seek(fish, nearest.position)
            }
        } else {
            Offset.Zero
        }
    }

    private fun wander(fish: Fish): Offset {
        val angle = (rng.nextFloat() - 0.5f) * 0.5f
        val dir = rotate(fish.velocity.normalize(), angle)
        return dir * fish.maxSpeed - fish.velocity
    }

    private fun rotate(v: Offset, angleRad: Float): Offset {
        val c = cos(angleRad)
        val s = sin(angleRad)
        return Offset(v.x * c - v.y * s, v.x * s + v.y * c)
    }

    private fun clamp(v: Offset, max: Float): Offset {
        val len = v.getDistance()
        return if (len > max) v * (max / len) else v
    }

    private fun bounce(pos: Offset, vel: Offset, b: Rect): BounceResult {
        var p = pos
        var v = vel
        if (p.x < b.left) { p = p.copy(x = b.left); v = v.copy(x = -v.x) }
        if (p.x > b.right) { p = p.copy(x = b.right); v = v.copy(x = -v.x) }
        if (p.y < b.top) { p = p.copy(y = b.top); v = v.copy(y = -v.y) }
        if (p.y > b.bottom) { p = p.copy(y = b.bottom); v = v.copy(y = -v.y) }
        return BounceResult(p, v)
    }

    private fun Offset.normalize(): Offset {
        val d = getDistance()
        return if (d > 0f) this / d else Offset(1f, 0f)
    }

    private operator fun Offset.plus(o: Offset) = Offset(x + o.x, y + o.y)
    private operator fun Offset.minus(o: Offset) = Offset(x - o.x, y - o.y)
    private operator fun Offset.times(k: Float) = Offset(x * k, y * k)
    private operator fun Offset.div(k: Float) = Offset(x / k, y / k)

    data class BounceResult(val pos: Offset, val vel: Offset)
}
