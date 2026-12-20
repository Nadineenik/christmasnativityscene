package com.nadinee.christmasnativityscene.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.nadinee.christmasnativityscene.ui.theme.Cream
import com.nadinee.christmasnativityscene.ui.theme.StarCore
import com.nadinee.christmasnativityscene.ui.theme.StarGlow
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

enum class SceneMode {
    Illustrated,
    Realistic,
}

private data class StarParticle(
    val xRatio: Float,
    val yRatio: Float,
    val radius: Float,
    val baseAlpha: Float,
    val speed: Float,
    val phase: Float,
    val sparkle: Boolean,
    val isWarm: Boolean,
)

private data class SnowflakeParticle(
    var x: Float,
    var y: Float,
    val radius: Float,
    val vy: Float,
    val vx: Float,
    val alpha: Float,
    val swayPhase: Float,
)

private data class ShimmerMote(
    var x: Float,
    var y: Float,
    val vx: Float,
    val vy: Float,
    val radius: Float,
    var life: Float,
    val decay: Float,
)

private class CanvasSizeHolder(
    var width: Float = 0f,
    var height: Float = 0f,
)

@Composable
fun SkyParticlesCanvas(
    mode: SceneMode,
    isIlluminated: Boolean,
    burstTrigger: Int,
    starYRatio: Float,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    val currentIlluminated by rememberUpdatedState(isIlluminated)
    val currentMode by rememberUpdatedState(mode)
    val currentStarYRatio by rememberUpdatedState(starYRatio)

    var frameTimeNanos by remember { mutableLongStateOf(0L) }
    val sizeHolder = remember { CanvasSizeHolder() }

    val stars = remember(mode) {
        val isRealistic = mode == SceneMode.Realistic
        val count = if (isRealistic) 48 else 72
        List(count) { idx ->
            val isSparkle = !isRealistic && idx < 7
            StarParticle(
                xRatio = Random.nextFloat(),
                yRatio = Random.nextFloat() * if (isRealistic) 0.52f else 0.56f,
                radius = if (isSparkle) {
                    1.5f + Random.nextFloat() * 0.8f
                } else {
                    (if (isRealistic) 0.5f else 0.55f) + Random.nextFloat() * (if (isRealistic) 1.1f else 1.25f)
                },
                baseAlpha = if (isSparkle) {
                    0.45f + Random.nextFloat() * 0.4f
                } else {
                    (if (isRealistic) 0.2f else 0.22f) + Random.nextFloat() * (if (isRealistic) 0.45f else 0.52f)
                },
                speed = (if (isRealistic) 0.6f else 0.55f) + Random.nextFloat() * 1.5f,
                phase = Random.nextFloat() * (2f * PI.toFloat()),
                sparkle = isSparkle,
                isWarm = Random.nextFloat() < 0.3f,
            )
        }
    }

    val snowflakes = remember(mode) {
        val count = if (mode == SceneMode.Realistic) 20 else 22
        MutableList(count) {
            SnowflakeParticle(
                x = Random.nextFloat(),
                y = Random.nextFloat(),
                radius = 0.75f + Random.nextFloat() * (if (mode == SceneMode.Realistic) 1.2f else 1.25f),
                vy = 0.14f + Random.nextFloat() * 0.22f,
                vx = -0.07f + Random.nextFloat() * 0.14f,
                alpha = 0.12f + Random.nextFloat() * 0.22f,
                swayPhase = Random.nextFloat() * (2f * PI.toFloat()),
            )
        }
    }

    val motes = remember { mutableListOf<ShimmerMote>() }

    LaunchedEffect(burstTrigger, reducedMotion) {
        if (burstTrigger == 0 || reducedMotion) return@LaunchedEffect
        val w = sizeHolder.width
        val h = sizeHolder.height
        if (w <= 0f || h <= 0f) return@LaunchedEffect

        val cx = w * 0.5f
        val cy = h * currentStarYRatio
        val count = if (currentMode == SceneMode.Realistic) 22 else 18

        repeat(count) {
            val angle = Random.nextFloat() * 2f * PI.toFloat()
            val speed = 0.45f + Random.nextFloat() * (if (currentMode == SceneMode.Realistic) 1.4f else 1.2f)
            motes.add(
                ShimmerMote(
                    x = cx + (Random.nextFloat() - 0.5f) * 32f,
                    y = cy + (Random.nextFloat() - 0.5f) * 32f,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed + 0.18f,
                    radius = 1.4f + Random.nextFloat() * 2.2f,
                    life = 1f,
                    decay = 0.008f + Random.nextFloat() * 0.008f,
                )
            )
        }
    }

    LaunchedEffect(reducedMotion) {
        if (reducedMotion) return@LaunchedEffect
        while (true) {
            withFrameNanos { nanos ->
                frameTimeNanos = nanos
            }
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (sizeHolder.width != w || sizeHolder.height != h) {
            if (sizeHolder.width == 0f && w > 0f && h > 0f) {
                snowflakes.forEach { f ->
                    f.x *= w
                    f.y *= h
                }
            }
            sizeHolder.width = w
            sizeHolder.height = h
        }

        val t = (frameTimeNanos / 1_000_000_000.0).toFloat()
        val densityScale = density * 0.65f
        val isRealistic = currentMode == SceneMode.Realistic
        val illuminated = currentIlluminated

        for (s in stars) {
            val twinkle = if (reducedMotion) {
                1f
            } else {
                val base = if (isRealistic) 0.45f else 0.52f
                val amp = if (isRealistic) 0.55f else 0.48f
                base + amp * sin(t * s.speed + s.phase)
            }
            val alpha = (s.baseAlpha * twinkle * if (illuminated) 1.18f else 1f).coerceIn(0f, 1f)
            val color = (if (s.isWarm) StarGlow else Cream).copy(alpha = alpha)
            val center = Offset(s.xRatio * w, s.yRatio * h)
            val r = s.radius * densityScale

            drawCircle(color = color, radius = r, center = center)

            if (s.sparkle && alpha > 0.35f) {
                val arm = r * 3.2f * twinkle
                val strokeColor = (if (s.isWarm) StarGlow else Cream).copy(alpha = alpha * 0.65f)
                drawLine(
                    color = strokeColor,
                    start = Offset(center.x - arm, center.y),
                    end = Offset(center.x + arm, center.y),
                    strokeWidth = 0.7f * densityScale,
                )
                drawLine(
                    color = strokeColor,
                    start = Offset(center.x, center.y - arm),
                    end = Offset(center.x, center.y + arm),
                    strokeWidth = 0.7f * densityScale,
                )
            }
        }

        var idx = motes.lastIndex
        while (idx >= 0) {
            val mote = motes[idx]
            mote.x += mote.vx * densityScale
            mote.y += mote.vy * densityScale
            mote.life -= mote.decay
            if (mote.life <= 0f) {
                motes.removeAt(idx)
            } else {
                drawCircle(
                    color = StarCore.copy(alpha = (mote.life * 0.88f).coerceIn(0f, 1f)),
                    radius = mote.radius * densityScale,
                    center = Offset(mote.x, mote.y),
                )
            }
            idx--
        }

        if (!reducedMotion && w > 0f && h > 0f) {
            for (f in snowflakes) {
                f.y += f.vy * densityScale
                f.x += (f.vx + sin(t * 0.6f + f.swayPhase) * 0.12f) * densityScale

                if (f.y > h + 4f) {
                    f.y = -4f
                    f.x = Random.nextFloat() * w
                }
                if (f.x < -4f) f.x = w + 4f
                if (f.x > w + 4f) f.x = -4f

                drawCircle(
                    color = Color(0xFFF8F0E1).copy(alpha = f.alpha),
                    radius = f.radius * densityScale,
                    center = Offset(f.x, f.y),
                )
            }
        }
    }
}
