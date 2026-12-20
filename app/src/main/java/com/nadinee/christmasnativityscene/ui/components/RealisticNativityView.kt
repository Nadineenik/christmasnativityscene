package com.nadinee.christmasnativityscene.ui.components

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.nadinee.christmasnativityscene.R
import kotlin.math.roundToInt

@Composable
fun RealisticNativityView(
    isIlluminated: Boolean,
    reducedMotion: Boolean,
    onToggleStar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "RealisticNativity")

    val starBreath by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "starBreath",
    )

    val mangerBreath by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "mangerBreath",
    )

    val burstProgress by animateFloatAsState(
        targetValue = if (isIlluminated) 1f else 0f,
        animationSpec = tween(
            durationMillis = 750,
            easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f),
        ),
        label = "burstProgress",
    )

    val starCd = stringResource(R.string.star_cd)
    val imageCd = stringResource(R.string.realistic_image_cd)

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }
        val isLandscape = widthPx / heightPx.coerceAtLeast(1f) > 0.78f

        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (isLandscape) {
                        Modifier
                            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                            .drawWithContent {
                                drawContent()
                                drawRect(
                                    brush = Brush.horizontalGradient(
                                        colorStops = arrayOf(
                                            0.0f to Color.Transparent,
                                            0.18f to Color.Black.copy(alpha = 0.65f),
                                            0.30f to Color.Black,
                                            0.70f to Color.Black,
                                            0.82f to Color.Black.copy(alpha = 0.65f),
                                            1.0f to Color.Transparent,
                                        )
                                    ),
                                    blendMode = BlendMode.DstIn,
                                )
                            }
                    } else {
                        Modifier
                    }
                ),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(id = R.drawable.nativity_realistic_scene),
                contentDescription = imageCd,
                contentScale = if (isLandscape) ContentScale.FillHeight else ContentScale.Crop,
                modifier = if (isLandscape) {
                    Modifier.fillMaxHeight()
                } else {
                    Modifier.fillMaxSize()
                },
            )
        }

        // Glow overlays over the manger and the Star of Bethlehem
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
        ) {
            val mangerCenter = Offset(size.width * 0.5f, size.height * 0.78f)
            val mangerAlpha = if (reducedMotion) 0.4f else 0.25f + 0.30f * mangerBreath
            val mangerScale = if (reducedMotion) 1f else 0.96f + 0.09f * mangerBreath
            val mangerRadius = 130.dp.toPx() * mangerScale

            drawCircle(
                brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0xFFFFE696).copy(alpha = 0.55f * mangerAlpha),
                        0.50f to Color(0xFFE8C349).copy(alpha = 0.18f * mangerAlpha),
                        0.75f to Color(0xFFE8C349).copy(alpha = 0f),
                    ),
                    center = mangerCenter,
                    radius = mangerRadius,
                ),
                radius = mangerRadius,
                center = mangerCenter,
                blendMode = BlendMode.Screen,
            )

            val starCenter = Offset(size.width * 0.5f, size.height * 0.10f)
            val starAlpha = if (reducedMotion) 0.62f else 0.45f + 0.33f * starBreath
            val starScale = if (reducedMotion) 1f else 0.95f + 0.13f * starBreath
            val starRadius = 85.dp.toPx() * starScale

            drawCircle(
                brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0xFFFFF7DF).copy(alpha = 0.85f * starAlpha),
                        0.38f to Color(0xFFFFE084).copy(alpha = 0.38f * starAlpha),
                        0.72f to Color(0xFFE8C349).copy(alpha = 0f),
                    ),
                    center = starCenter,
                    radius = starRadius,
                ),
                radius = starRadius,
                center = starCenter,
                blendMode = BlendMode.Screen,
            )

            if (burstProgress > 0.01f) {
                val burstRadius = 130.dp.toPx() * (0.65f + 0.57f * burstProgress)
                drawCircle(
                    brush = Brush.radialGradient(
                        colorStops = arrayOf(
                            0.0f to Color.White.copy(alpha = 0.92f * burstProgress * 0.95f),
                            0.26f to Color(0xFFFFF0CA).copy(alpha = 0.62f * burstProgress * 0.95f),
                            0.56f to Color(0xFFE8C349).copy(alpha = 0.22f * burstProgress * 0.95f),
                            0.78f to Color(0xFFE8C349).copy(alpha = 0f),
                        ),
                        center = starCenter,
                        radius = burstRadius,
                    ),
                    radius = burstRadius,
                    center = starCenter,
                    blendMode = BlendMode.Screen,
                )
            }
        }

        // Accessible 128.dp interactive hit target over the Star of Bethlehem (50%, 10%)
        val hitSize = 128.dp
        val hitHalfPx = with(density) { (hitSize / 2).toPx() }
        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        x = (widthPx * 0.5f - hitHalfPx).roundToInt(),
                        y = (heightPx * 0.10f - hitHalfPx).roundToInt(),
                    )
                }
                .size(hitSize)
                .clip(CircleShape)
                .semantics {
                    contentDescription = starCd
                    stateDescription = if (isIlluminated) "Illuminated" else "Dimmed"
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    role = Role.Button,
                    onClick = onToggleStar,
                )
        )
    }
}
