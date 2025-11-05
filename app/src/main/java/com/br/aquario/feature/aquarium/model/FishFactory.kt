package com.br.aquario.feature.aquarium.model

import androidx.compose.ui.geometry.Offset
import kotlin.random.Random

object FishFactory {
    fun initialSchool(count: Int, width: Float = 1080f, height: Float = 1920f, rng: Random = Random.Default): List<Fish> {
        return List(count) { i ->
            val pos = Offset(rng.nextFloat() * width, rng.nextFloat() * height)
            val vel = Offset((rng.nextFloat() - 0.5f) * 80f, (rng.nextFloat() - 0.5f) * 80f)
            val depth = rng.nextFloat() // Profundidade aleatória entre 0.0 e 1.0
            Fish(
                id = i,
                position = pos,
                velocity = vel,
                depth = depth,
                targetDepth = depth
            )
        }
    }
}
