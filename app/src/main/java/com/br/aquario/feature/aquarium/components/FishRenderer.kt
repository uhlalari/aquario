package com.br.aquario.feature.aquarium.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import com.br.aquario.feature.aquarium.model.Fish
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

object FishRenderer {
    
    private const val BASE_BODY_LENGTH = 50f
    private const val BASE_BODY_WIDTH = 22f
    
    fun DrawScope.drawTetraNeon(fish: Fish) {
        val depthScale = calculateDepthScale(fish.depth)
        val depthAlpha = calculateDepthAlpha(fish.depth)
        
        val bodyLength = BASE_BODY_LENGTH * depthScale
        val bodyWidth = BASE_BODY_WIDTH * depthScale
        
        val angle = calculateSwimAngle(fish.velocity)
        val heading = calculateHeading(angle)
        val perpendicular = calculatePerpendicular(angle)
        
        // Desenhar componentes do peixe na ordem correta
        drawBody(fish, bodyLength, bodyWidth, heading, perpendicular, depthAlpha)
        drawBlueStripe(fish, bodyLength, bodyWidth, heading, perpendicular, depthScale, depthAlpha)
        drawRedStripe(fish, bodyLength, bodyWidth, heading, perpendicular, depthScale, depthAlpha)
        drawTail(fish, bodyLength, bodyWidth, heading, perpendicular, depthAlpha)
        drawEye(fish, bodyLength, bodyWidth, heading, perpendicular, depthScale, depthAlpha)
    }
    
    private fun calculateDepthScale(depth: Float): Float = 0.5f + depth * 0.5f
    
    private fun calculateDepthAlpha(depth: Float): Float = 0.6f + depth * 0.4f
    
    private fun calculateSwimAngle(velocity: Offset): Float = atan2(velocity.y, velocity.x)
    
    private fun calculateHeading(angle: Float): Offset = 
        Offset(cos(angle), sin(angle))
    
    private fun calculatePerpendicular(angle: Float): Offset = 
        Offset(cos(angle + PI.toFloat() / 2f), sin(angle + PI.toFloat() / 2f))
    
    private fun DrawScope.drawBody(
        fish: Fish,
        bodyLength: Float,
        bodyWidth: Float,
        heading: Offset,
        perpendicular: Offset,
        alpha: Float
    ) {
        val bodyPath = createBodyPath(fish.position, bodyLength, bodyWidth, heading, perpendicular)
        
        val silverBody = Color(0xFFECEFF1).copy(alpha = alpha)
        
        drawPath(
            path = bodyPath,
            color = silverBody,
            style = Fill
        )
        
        val highlightPath = Path().apply {
            val nose = fish.position + heading * bodyLength * 0.5f
            val midTop = fish.position + perpendicular * bodyWidth * 0.4f
            
            moveTo(nose.x, nose.y)
            lineTo(
                nose.x + perpendicular.x * bodyWidth * 0.15f,
                nose.y + perpendicular.y * bodyWidth * 0.15f
            )
            lineTo(
                midTop.x + heading.x * bodyLength * 0.2f,
                midTop.y + heading.y * bodyLength * 0.2f
            )
            lineTo(
                midTop.x + heading.x * bodyLength * 0.3f,
                midTop.y + heading.y * bodyLength * 0.3f
            )
            close()
        }
        
        drawPath(
            path = highlightPath,
            color = Color.White.copy(alpha = alpha * 0.3f),
            style = Fill
        )
    }
    
    private fun createBodyPath(
        position: Offset,
        bodyLength: Float,
        bodyWidth: Float,
        heading: Offset,
        perpendicular: Offset
    ): Path {
        val nose = position + heading * bodyLength * 0.5f
        val topMid = position + perpendicular * bodyWidth * 0.45f
        val bottomMid = position - perpendicular * bodyWidth * 0.45f
        val tail = position - heading * bodyLength * 0.5f
        
        return Path().apply {
            moveTo(nose.x, nose.y)
            
            cubicTo(
                nose.x + perpendicular.x * bodyWidth * 0.15f,
                nose.y + perpendicular.y * bodyWidth * 0.15f,
                topMid.x + heading.x * bodyLength * 0.3f,
                topMid.y + heading.y * bodyLength * 0.3f,
                topMid.x,
                topMid.y
            )
            
            lineTo(tail.x + perpendicular.x * bodyWidth * 0.12f, tail.y + perpendicular.y * bodyWidth * 0.12f)
            lineTo(tail.x - perpendicular.x * bodyWidth * 0.12f, tail.y - perpendicular.y * bodyWidth * 0.12f)
            
            lineTo(bottomMid.x, bottomMid.y)
            cubicTo(
                bottomMid.x + heading.x * bodyLength * 0.3f,
                bottomMid.y + heading.y * bodyLength * 0.3f,
                nose.x - perpendicular.x * bodyWidth * 0.15f,
                nose.y - perpendicular.y * bodyWidth * 0.15f,
                nose.x,
                nose.y
            )
            close()
        }
    }
    
    private fun DrawScope.drawBlueStripe(
        fish: Fish,
        bodyLength: Float,
        bodyWidth: Float,
        heading: Offset,
        perpendicular: Offset,
        scale: Float,
        alpha: Float
    ) {
        val neonBlue = Color(0xFF00E5FF).copy(alpha = alpha)
        val stripePath = createBlueStripePath(fish.position, bodyLength, bodyWidth, heading, perpendicular)
        
        drawPath(
            path = stripePath,
            color = neonBlue,
            style = Fill
        )
    }
    
    private fun createBlueStripePath(
        position: Offset,
        bodyLength: Float,
        bodyWidth: Float,
        heading: Offset,
        perpendicular: Offset
    ): Path {
        val stripeHeight = bodyWidth * 0.18f
        
        return Path().apply {
            val startX = position + heading * bodyLength * 0.35f
            val midX = position
            val endX = position - heading * bodyLength * 0.38f
            
            moveTo(
                startX.x + perpendicular.x * bodyWidth * 0.32f,
                startX.y + perpendicular.y * bodyWidth * 0.32f
            )
            lineTo(
                midX.x + perpendicular.x * bodyWidth * 0.28f,
                midX.y + perpendicular.y * bodyWidth * 0.28f
            )
            lineTo(
                endX.x + perpendicular.x * bodyWidth * 0.22f,
                endX.y + perpendicular.y * bodyWidth * 0.22f
            )
            lineTo(
                endX.x + perpendicular.x * (bodyWidth * 0.22f - stripeHeight),
                endX.y + perpendicular.y * (bodyWidth * 0.22f - stripeHeight)
            )
            lineTo(
                midX.x + perpendicular.x * (bodyWidth * 0.28f - stripeHeight),
                midX.y + perpendicular.y * (bodyWidth * 0.28f - stripeHeight)
            )
            lineTo(
                startX.x + perpendicular.x * (bodyWidth * 0.32f - stripeHeight),
                startX.y + perpendicular.y * (bodyWidth * 0.32f - stripeHeight)
            )
            close()
        }
    }
    
    private fun DrawScope.drawRedStripe(
        fish: Fish,
        bodyLength: Float,
        bodyWidth: Float,
        heading: Offset,
        perpendicular: Offset,
        scale: Float,
        alpha: Float
    ) {
        val neonRed = Color(0xFFFF0844).copy(alpha = alpha)
        val stripePath = createRedStripePath(fish.position, bodyLength, bodyWidth, heading, perpendicular)
        
        drawPath(
            path = stripePath,
            color = neonRed,
            style = Fill
        )
    }
    
    private fun createRedStripePath(
        position: Offset,
        bodyLength: Float,
        bodyWidth: Float,
        heading: Offset,
        perpendicular: Offset
    ): Path {
        val stripeHeight = bodyWidth * 0.16f
        
        return Path().apply {
            val startX = position - heading * bodyLength * 0.05f
            val endX = position - heading * bodyLength * 0.42f
            
            moveTo(
                startX.x - perpendicular.x * bodyWidth * 0.22f,
                startX.y - perpendicular.y * bodyWidth * 0.22f
            )
            lineTo(
                endX.x - perpendicular.x * bodyWidth * 0.18f,
                endX.y - perpendicular.y * bodyWidth * 0.18f
            )
            lineTo(
                endX.x - perpendicular.x * (bodyWidth * 0.18f + stripeHeight),
                endX.y - perpendicular.y * (bodyWidth * 0.18f + stripeHeight)
            )
            lineTo(
                startX.x - perpendicular.x * (bodyWidth * 0.22f + stripeHeight),
                startX.y - perpendicular.y * (bodyWidth * 0.22f + stripeHeight)
            )
            close()
        }
    }
    
    private fun DrawScope.drawTail(
        fish: Fish,
        bodyLength: Float,
        bodyWidth: Float,
        heading: Offset,
        perpendicular: Offset,
        alpha: Float
    ) {
        val tailBase = fish.position - heading * bodyLength * 0.5f
        val tailWave = sin(fish.swimPhase + PI.toFloat()) * 0.5f
        
        val tailColor = Color(0xFFCFD8DC).copy(alpha = alpha * 0.85f)
        val tailEdgeColor = Color(0xFF90A4AE).copy(alpha = alpha * 0.7f)
        
        val tailPath = Path().apply {
            val upperBase = tailBase + perpendicular * bodyWidth * 0.12f
            moveTo(upperBase.x, upperBase.y)
            
            val upperTip = tailBase - heading * bodyLength * 0.42f +
                          perpendicular * (bodyWidth * 0.28f + tailWave * bodyWidth * 0.15f)
            
            val upperControl1 = tailBase - heading * bodyLength * 0.15f + perpendicular * bodyWidth * 0.2f
            val upperControl2 = tailBase - heading * bodyLength * 0.32f + 
                               perpendicular * (bodyWidth * 0.32f + tailWave * bodyWidth * 0.1f)
            
            cubicTo(
                upperControl1.x, upperControl1.y,
                upperControl2.x, upperControl2.y,
                upperTip.x, upperTip.y
            )
            
            val centerNotch = tailBase - heading * bodyLength * 0.38f +
                             perpendicular * tailWave * bodyWidth * 0.05f
            
            lineTo(centerNotch.x, centerNotch.y)
            
            val lowerTip = tailBase - heading * bodyLength * 0.42f -
                          perpendicular * (bodyWidth * 0.28f - tailWave * bodyWidth * 0.15f)
            
            val lowerControl2 = tailBase - heading * bodyLength * 0.32f -
                               perpendicular * (bodyWidth * 0.32f - tailWave * bodyWidth * 0.1f)
            val lowerControl1 = tailBase - heading * bodyLength * 0.15f - perpendicular * bodyWidth * 0.2f
            
            cubicTo(
                lowerControl2.x, lowerControl2.y,
                lowerControl1.x, lowerControl1.y,
                (tailBase - perpendicular * bodyWidth * 0.12f).x,
                (tailBase - perpendicular * bodyWidth * 0.12f).y
            )
            
            close()
        }
        
        drawPath(path = tailPath, color = tailColor, style = Fill)
        
        drawPath(
            path = tailPath,
            color = tailEdgeColor,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 0.5f)
        )
    }
    
    private fun DrawScope.drawEye(
        fish: Fish,
        bodyLength: Float,
        bodyWidth: Float,
        heading: Offset,
        perpendicular: Offset,
        scale: Float,
        alpha: Float
    ) {
        val eyePos = fish.position + heading * bodyLength * 0.28f + perpendicular * bodyWidth * 0.18f
        
        drawCircle(
            color = Color.White.copy(alpha = alpha),
            radius = 3.5f * scale,
            center = eyePos
        )
        drawCircle(
            color = Color.Black.copy(alpha = alpha),
            radius = 2f * scale,
            center = eyePos
        )
    }
    
    private operator fun Offset.plus(o: Offset) = Offset(x + o.x, y + o.y)
    private operator fun Offset.minus(o: Offset) = Offset(x - o.x, y - o.y)
    private operator fun Offset.times(k: Float) = Offset(x * k, y * k)
}
