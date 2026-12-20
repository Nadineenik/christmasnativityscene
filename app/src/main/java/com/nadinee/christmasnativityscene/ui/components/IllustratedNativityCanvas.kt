package com.nadinee.christmasnativityscene.ui.components

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.LocalDensity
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
fun IllustratedNativityCanvas(
    isIlluminated: Boolean,
    reducedMotion: Boolean,
    onToggleStar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "IllustratedNativity")

    val starHaloBreath by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "starHaloBreath",
    )

    val starRaysAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 90000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "starRaysAngle",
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

    val childHaloAlpha by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "childHaloAlpha",
    )

    val illuminatedProgress by animateFloatAsState(
        targetValue = if (isIlluminated) 1f else 0f,
        animationSpec = tween(
            durationMillis = 750,
            easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f),
        ),
        label = "illuminatedProgress",
    )

    val starCd = stringResource(R.string.star_cd)

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }

        val scale = if (widthPx / heightPx.coerceAtLeast(1f) < 390f / 844f) {
            widthPx / 390f
        } else {
            heightPx / 844f
        }
        val offsetX = widthPx / 2f - 195f * scale
        val offsetY = heightPx - 844f * scale

        Canvas(modifier = Modifier.fillMaxSize()) {
            withTransform({
                translate(left = offsetX, top = offsetY)
                scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
            }) {
                drawNebulaAndHorizon()
                drawDistantMountainsAndBethlehem()
                drawMidAndForegroundHills()
                drawStarOfBethlehem(
                    starHaloAlpha = if (reducedMotion) 0.85f else 0.72f + 0.28f * starHaloBreath,
                    starHaloScale = if (reducedMotion) 1f else 1f + 0.08f * starHaloBreath,
                    starRaysAngle = if (reducedMotion) 0f else starRaysAngle,
                    illuminatedProgress = illuminatedProgress,
                )
                drawNativityStable(
                    mangerAlpha = if (reducedMotion) 0.88f else 0.78f + 0.22f * mangerBreath,
                    mangerScale = if (reducedMotion) 1f else 0.98f + 0.06f * mangerBreath,
                    childHaloAlpha = if (reducedMotion) 0.7f else childHaloAlpha,
                )
            }
        }

        // Accessible circular hit target over the Star of Bethlehem (195, 126)
        val starCenterX = offsetX + 195f * scale
        val starCenterY = offsetY + 126f * scale
        val hitSize = 136.dp
        val hitHalfPx = with(density) { (hitSize / 2).toPx() }

        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        x = (starCenterX - hitHalfPx).roundToInt(),
                        y = (starCenterY - hitHalfPx).roundToInt(),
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

private fun DrawScope.drawNebulaAndHorizon() {
    val nebulaPath = Path().apply {
        moveTo(-900f, 190f)
        cubicTo(-450f, 110f, -120f, 130f, 160f, 155f)
        cubicTo(540f, 185f, 920f, 100f, 1300f, 70f)
        lineTo(1300f, 260f)
        cubicTo(800f, 320f, 380f, 345f, -900f, 295f)
        close()
    }
    drawPath(
        path = nebulaPath,
        brush = Brush.linearGradient(
            colorStops = arrayOf(
                0.0f to Color(0xFF274073).copy(alpha = 0f),
                0.45f to Color(0xFF33508A).copy(alpha = 0.16f),
                0.70f to Color(0xFFE8C349).copy(alpha = 0.06f),
                1.0f to Color(0xFF0D1B35).copy(alpha = 0f),
            ),
            start = Offset(0f, 80f),
            end = Offset(390f, 320f),
        ),
    )

    drawRect(
        brush = Brush.verticalGradient(
            colorStops = arrayOf(
                0.0f to Color(0xFF1D3157).copy(alpha = 0f),
                0.55f to Color(0xFF2B4370).copy(alpha = 0.42f),
                0.85f to Color(0xFF4A4A58).copy(alpha = 0.22f),
                1.0f to Color(0xFF0E192E).copy(alpha = 0.9f),
            ),
            startY = 340f,
            endY = 580f,
        ),
        topLeft = Offset(-900f, 340f),
        size = Size(2200f, 240f),
    )
}

private fun DrawScope.drawDistantMountainsAndBethlehem() {
    val distantRidge = Path().apply {
        moveTo(-900f, 482f)
        quadraticTo(-660f, 442f, -420f, 476f)
        quadraticTo(-210f, 502f, -10f, 486f)
        quadraticTo(65f, 448f, 148f, 472f)
        quadraticTo(230f, 496f, 305f, 462f)
        quadraticTo(355f, 456f, 400f, 478f)
        quadraticTo(610f, 498f, 830f, 456f)
        quadraticTo(1050f, 425f, 1300f, 485f)
        lineTo(1300f, 590f)
        lineTo(-900f, 590f)
        close()
    }
    drawPath(
        path = distantRidge,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF1A2C4E), Color(0xFF0C172D)),
            startY = 425f,
            endY = 590f,
        ),
    )

    val rimLine = Path().apply {
        moveTo(-900f, 482f)
        quadraticTo(-660f, 442f, -420f, 476f)
        quadraticTo(-210f, 502f, -10f, 486f)
        quadraticTo(65f, 448f, 148f, 472f)
        quadraticTo(230f, 496f, 305f, 462f)
        quadraticTo(355f, 456f, 400f, 478f)
        quadraticTo(610f, 498f, 830f, 456f)
        quadraticTo(1050f, 425f, 1300f, 485f)
    }
    drawPath(
        path = rimLine,
        color = Color(0xFF466399).copy(alpha = 0.35f),
        style = Stroke(width = 1f),
    )

    val townFill = Color(0xFF0B1426)
    val townHill = Path().apply {
        moveTo(-900f, 518f)
        quadraticTo(-600f, 485f, -300f, 515f)
        quadraticTo(-140f, 528f, -10f, 520f)
        quadraticTo(60f, 490f, 140f, 500f)
        quadraticTo(225f, 510f, 315f, 493f)
        quadraticTo(360f, 486f, 400f, 502f)
        quadraticTo(580f, 526f, 820f, 494f)
        quadraticTo(1060f, 476f, 1300f, 515f)
        lineTo(1300f, 590f)
        lineTo(-900f, 590f)
        close()
    }
    drawPath(townHill, townFill)

    // Left cluster of Bethlehem houses & domes
    drawRoundRect(townFill, Offset(24f, 485f), Size(22f, 18f), CornerRadius(1f, 1f))
    drawRoundRect(townFill, Offset(42f, 475f), Size(20f, 28f), CornerRadius(1f, 1f))
    drawPath(
        Path().apply {
            moveTo(44f, 475f)
            quadraticTo(52f, 462f, 60f, 475f)
            close()
        },
        townFill,
    )
    drawRoundRect(townFill, Offset(63f, 484f), Size(20f, 19f), CornerRadius(1f, 1f))
    drawRoundRect(townFill, Offset(82f, 477f), Size(17f, 26f), CornerRadius(1f, 1f))
    drawPath(
        Path().apply {
            moveTo(84f, 477f)
            quadraticTo(90.5f, 467f, 97f, 477f)
            close()
        },
        townFill,
    )
    drawRoundRect(townFill, Offset(99f, 488f), Size(18f, 16f), CornerRadius(1f, 1f))
    drawRoundRect(townFill, Offset(116f, 492f), Size(28f, 14f), CornerRadius(1f, 1f))
    drawPath(
        Path().apply {
            moveTo(124f, 506f)
            lineTo(124f, 498f)
            quadraticTo(130f, 493f, 136f, 498f)
            lineTo(136f, 506f)
            close()
        },
        Color(0xFF182847),
    )

    // Right cluster of Bethlehem houses & domes
    drawRoundRect(townFill, Offset(248f, 488f), Size(20f, 16f), CornerRadius(1f, 1f))
    drawRoundRect(townFill, Offset(267f, 473f), Size(26f, 31f), CornerRadius(1f, 1f))
    drawPath(
        Path().apply {
            moveTo(270f, 473f)
            quadraticTo(280f, 458f, 290f, 473f)
            close()
        },
        townFill,
    )
    drawRoundRect(townFill, Offset(294f, 481f), Size(18f, 23f), CornerRadius(1f, 1f))
    drawRoundRect(townFill, Offset(313f, 485f), Size(23f, 19f), CornerRadius(1f, 1f))
    drawPath(
        Path().apply {
            moveTo(317f, 485f)
            quadraticTo(324.5f, 475f, 332f, 485f)
            close()
        },
        townFill,
    )
    drawRoundRect(townFill, Offset(337f, 489f), Size(20f, 16f), CornerRadius(1f, 1f))

    // Palm & Olive trees
    drawPath(
        Path().apply {
            moveTo(18f, 496f)
            quadraticTo(15f, 479f, 19f, 466f)
        },
        townFill,
        style = Stroke(width = 2f, cap = StrokeCap.Round),
    )
    drawPath(
        Path().apply {
            moveTo(19f, 466f); quadraticTo(11f, 463f, 7f, 468f)
            moveTo(19f, 466f); quadraticTo(14f, 458f, 9f, 460f)
            moveTo(19f, 466f); quadraticTo(26f, 460f, 30f, 465f)
            moveTo(19f, 466f); quadraticTo(27f, 466f, 29f, 472f)
        },
        townFill,
        style = Stroke(width = 1.3f, cap = StrokeCap.Round),
    )
    drawPath(
        Path().apply {
            moveTo(364f, 494f)
            quadraticTo(367f, 478f, 363f, 465f)
        },
        townFill,
        style = Stroke(width = 2f, cap = StrokeCap.Round),
    )
    drawPath(
        Path().apply {
            moveTo(363f, 465f); quadraticTo(355f, 462f, 351f, 467f)
            moveTo(363f, 465f); quadraticTo(359f, 457f, 354f, 459f)
            moveTo(363f, 465f); quadraticTo(370f, 459f, 375f, 464f)
            moveTo(363f, 465f); quadraticTo(371f, 465f, 373f, 471f)
        },
        townFill,
        style = Stroke(width = 1.3f, cap = StrokeCap.Round),
    )

    // Cypress silhouettes
    listOf(
        Triple(108f, 498f, 478f),
        Triple(256f, 496f, 474f),
        Triple(-210f, 518f, 492f),
        Triple(-85f, 518f, 496f),
        Triple(495f, 512f, 488f),
        Triple(680f, 506f, 484f),
    ).forEach { (x, yBase, yTop) ->
        drawPath(
            Path().apply {
                moveTo(x, yBase)
                quadraticTo(x + 3f, yTop, x + 6f, yBase)
                close()
            },
            townFill,
        )
    }

    // Warm amber window specks
    val windowColor = Color(0xFFFFE084).copy(alpha = 0.72f)
    listOf(
        Offset(50f, 482f) to Size(2.5f, 3.5f),
        Offset(70f, 490f) to Size(2.5f, 2.5f),
        Offset(89f, 484f) to Size(2f, 3f),
        Offset(275f, 481f) to Size(2.5f, 3.5f),
        Offset(282f, 481f) to Size(2.5f, 3.5f),
        Offset(301f, 488f) to Size(2f, 2.5f),
        Offset(323f, 491f) to Size(2.5f, 2.5f),
    ).forEach { (pos, sz) ->
        drawRoundRect(windowColor, pos, sz, CornerRadius(0.5f, 0.5f))
    }
}

private fun DrawScope.drawMidAndForegroundHills() {
    val midHill = Path().apply {
        moveTo(-900f, 545f)
        quadraticTo(-560f, 515f, -260f, 552f)
        quadraticTo(-120f, 564f, -10f, 552f)
        quadraticTo(110f, 522f, 215f, 545f)
        quadraticTo(310f, 565f, 400f, 535f)
        quadraticTo(620f, 520f, 880f, 550f)
        quadraticTo(1100f, 572f, 1300f, 540f)
        lineTo(1300f, 670f)
        lineTo(-900f, 670f)
        close()
    }
    drawPath(
        path = midHill,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF162440), Color(0xFF0C1426)),
            startY = 520f,
            endY = 670f,
        ),
    )

    val fgHill = Path().apply {
        moveTo(-900f, 636f)
        quadraticTo(-580f, 602f, -280f, 636f)
        quadraticTo(-130f, 648f, -10f, 636f)
        quadraticTo(95f, 604f, 195f, 610f)
        quadraticTo(295f, 616f, 400f, 642f)
        quadraticTo(630f, 664f, 900f, 626f)
        quadraticTo(1120f, 608f, 1300f, 644f)
        lineTo(1300f, 854f)
        lineTo(-900f, 854f)
        close()
    }
    drawPath(
        path = fgHill,
        brush = Brush.verticalGradient(
            colorStops = arrayOf(
                0.0f to Color(0xFF332217),
                0.30f to Color(0xFF1F150F),
                1.0f to Color(0xFF0B1322),
            ),
            startY = 604f,
            endY = 854f,
        ),
    )
}

private fun DrawScope.drawStarOfBethlehem(
    starHaloAlpha: Float,
    starHaloScale: Float,
    starRaysAngle: Float,
    illuminatedProgress: Float,
) {
    val starCenter = Offset(195f, 126f)

    // Starlight cone beam toward the stable
    val beamAlpha = 0.24f + 0.28f * illuminatedProgress
    val beamPath = Path().apply {
        moveTo(195f, 132f)
        lineTo(104f, 598f)
        lineTo(286f, 598f)
        close()
    }
    drawPath(
        path = beamPath,
        brush = Brush.verticalGradient(
            colorStops = arrayOf(
                0.0f to Color(0xFFFFF0CA).copy(alpha = 0.55f * beamAlpha),
                0.38f to Color(0xFFFFE084).copy(alpha = 0.18f * beamAlpha),
                0.80f to Color(0xFFE8C349).copy(alpha = 0.06f * beamAlpha),
                1.0f to Color(0xFFE8C349).copy(alpha = 0f),
            ),
            startY = 132f,
            endY = 598f,
        ),
    )

    // Extra radiant burst ring when illuminated
    if (illuminatedProgress > 0.01f) {
        val burstRadius = 96f * (0.5f + 0.78f * illuminatedProgress)
        drawCircle(
            brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0.0f to Color.White.copy(alpha = 0.92f * illuminatedProgress),
                    0.18f to Color(0xFFFFF0CA).copy(alpha = 0.75f * illuminatedProgress),
                    0.48f to Color(0xFFFFE084).copy(alpha = 0.31f * illuminatedProgress),
                    1.0f to Color(0xFFE8C349).copy(alpha = 0f),
                ),
                center = starCenter,
                radius = burstRadius,
            ),
            radius = burstRadius,
            center = starCenter,
        )
    }

    // Idle breathing halo
    val haloRadius = 68f * starHaloScale
    drawCircle(
        brush = Brush.radialGradient(
            colorStops = arrayOf(
                0.0f to Color(0xFFFFF7DF).copy(alpha = 0.98f * starHaloAlpha),
                0.22f to Color(0xFFFFE084).copy(alpha = 0.58f * starHaloAlpha),
                0.55f to Color(0xFFE8C349).copy(alpha = 0.2f * starHaloAlpha),
                1.0f to Color(0xFFE8C349).copy(alpha = 0f),
            ),
            center = starCenter,
            radius = haloRadius,
        ),
        radius = haloRadius,
        center = starCenter,
    )

    // Subtle rotating secondary diffraction rays
    rotate(degrees = starRaysAngle, pivot = starCenter) {
        val rayPath = Path().apply {
            moveTo(195f, 70f)
            lineTo(197f, 124f)
            lineTo(251f, 126f)
            lineTo(197f, 128f)
            lineTo(195f, 182f)
            lineTo(193f, 128f)
            lineTo(139f, 126f)
            lineTo(193f, 124f)
            close()
        }
        drawPath(rayPath, Color(0xFFFFE084).copy(alpha = 0.19f))
    }

    // Primary 8-pointed Star of Bethlehem
    val coreScale = 1f + 0.24f * illuminatedProgress
    withTransform({
        scale(scaleX = coreScale, scaleY = coreScale, pivot = starCenter)
    }) {
        rotate(degrees = 45f, pivot = starCenter) {
            val diagStar = Path().apply {
                moveTo(195f, 98f)
                lineTo(198f, 123f)
                lineTo(223f, 126f)
                lineTo(198f, 129f)
                lineTo(195f, 154f)
                lineTo(192f, 129f)
                lineTo(167f, 126f)
                lineTo(192f, 123f)
                close()
            }
            drawPath(diagStar, Color(0xFFFFE084).copy(alpha = 0.88f))
        }

        val mainStar = Path().apply {
            moveTo(195f, 80f)
            lineTo(199.5f, 121.5f)
            lineTo(238f, 126f)
            lineTo(199.5f, 130.5f)
            lineTo(195f, 188f)
            lineTo(190.5f, 130.5f)
            lineTo(152f, 126f)
            lineTo(190.5f, 121.5f)
            close()
        }
        drawPath(mainStar, Color(0xFFFFF7DF))
        drawCircle(color = Color.White, radius = 6f, center = starCenter)
    }
}

private fun DrawScope.drawNativityStable(
    mangerAlpha: Float,
    mangerScale: Float,
    childHaloAlpha: Float,
) {
    // Warm ground reflection in front of stable
    withTransform({
        translate(left = 195f, top = 740f)
        scale(scaleX = 1f, scaleY = 30f / 154f, pivot = Offset.Zero)
    }) {
        drawCircle(
            brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0.0f to Color(0xFFFFE084).copy(alpha = 0.42f),
                    0.55f to Color(0xFFE8C349).copy(alpha = 0.16f),
                    1.0f to Color(0xFF623F25).copy(alpha = 0f),
                ),
                center = Offset.Zero,
                radius = 154f,
            ),
            radius = 154f,
            center = Offset.Zero,
        )
    }

    // Back wall planks
    drawPath(
        Path().apply {
            moveTo(78f, 596f)
            lineTo(195f, 518f)
            lineTo(312f, 596f)
            lineTo(312f, 734f)
            lineTo(78f, 734f)
            close()
        },
        Color(0xFF1D110A),
    )

    val plankLines = listOf(
        98f to 585f,
        122f to 568f,
        146f to 552f,
        170f to 536f,
        195f to 520f,
        220f to 536f,
        244f to 552f,
        268f to 568f,
        292f to 585f,
    )
    plankLines.forEach { (x, yTop) ->
        drawLine(
            color = Color(0xFF2C1A10).copy(alpha = 0.7f),
            start = Offset(x, yTop),
            end = Offset(x, 734f),
            strokeWidth = 1.5f,
        )
    }

    // Pulsing warm golden interior illumination
    withTransform({
        translate(left = 195f, top = 668f)
        scale(scaleX = mangerScale, scaleY = mangerScale * (88f / 118f), pivot = Offset.Zero)
    }) {
        drawCircle(
            brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0.0f to Color(0xFFFFF7DF).copy(alpha = 0.98f * mangerAlpha),
                    0.24f to Color(0xFFFFE084).copy(alpha = 0.68f * mangerAlpha),
                    0.56f to Color(0xFFE8C349).copy(alpha = 0.26f * mangerAlpha),
                    0.85f to Color(0xFF8C5828).copy(alpha = 0.08f * mangerAlpha),
                    1.0f to Color(0xFF623F25).copy(alpha = 0f),
                ),
                center = Offset.Zero,
                radius = 118f,
            ),
            radius = 118f,
            center = Offset.Zero,
        )
    }

    // Interior back crossbeams
    val crossbeamColor = Color(0xFF3F2514).copy(alpha = 0.72f)
    drawLine(crossbeamColor, Offset(114f, 576f), Offset(114f, 730f), strokeWidth = 4.5f)
    drawLine(crossbeamColor, Offset(276f, 576f), Offset(276f, 730f), strokeWidth = 4.5f)
    drawLine(crossbeamColor, Offset(90f, 604f), Offset(300f, 604f), strokeWidth = 4.5f)

    // Straw floor
    drawOval(Color(0xFF3B2414), Offset(83f, 721f), Size(224f, 22f))
    drawOval(Color(0xFF6E4923).copy(alpha = 0.65f), Offset(107f, 723f), Size(176f, 16f))
    val hayColor = Color(0xFFE8C349).copy(alpha = 0.48f)
    drawLine(hayColor, Offset(142f, 731f), Offset(156f, 729f), 1.1f, StrokeCap.Round)
    drawLine(hayColor, Offset(164f, 734f), Offset(178f, 732f), 1.1f, StrokeCap.Round)
    drawLine(hayColor, Offset(208f, 733f), Offset(224f, 731f), 1.1f, StrokeCap.Round)
    drawLine(hayColor, Offset(232f, 730f), Offset(246f, 732f), 1.1f, StrokeCap.Round)

    // Roof & thatch eaves
    val thatchPath = Path().apply {
        moveTo(46f, 608f)
        lineTo(195f, 498f)
        lineTo(344f, 608f)
        lineTo(334f, 618f)
        lineTo(322f, 616f)
        lineTo(315f, 622f)
        lineTo(195f, 526f)
        lineTo(75f, 622f)
        lineTo(68f, 616f)
        lineTo(56f, 618f)
        close()
    }
    drawPath(
        path = thatchPath,
        brush = Brush.verticalGradient(
            colorStops = arrayOf(
                0.0f to Color(0xFF573720),
                0.65f to Color(0xFF3A2213),
                1.0f to Color(0xFF24140A),
            ),
            startY = 498f,
            endY = 622f,
        ),
    )

    val strawWisps = listOf(
        Offset(68f, 598f) to Offset(92f, 580f),
        Offset(98f, 576f) to Offset(126f, 555f),
        Offset(136f, 548f) to Offset(168f, 524f),
        Offset(222f, 524f) to Offset(254f, 548f),
        Offset(264f, 555f) to Offset(292f, 576f),
        Offset(298f, 580f) to Offset(322f, 598f),
        Offset(54f, 612f) to Offset(48f, 620f),
        Offset(62f, 614f) to Offset(57f, 622f),
        Offset(336f, 612f) to Offset(342f, 620f),
        Offset(328f, 614f) to Offset(333f, 622f),
    )
    strawWisps.forEach { (start, end) ->
        drawLine(Color(0xFF8A5B36).copy(alpha = 0.55f), start, end, 1.3f, StrokeCap.Round)
    }

    // Inner rafter bounce & rough-hewn timber beams
    drawPath(
        Path().apply {
            moveTo(72f, 610f)
            lineTo(195f, 522f)
            lineTo(318f, 610f)
        },
        Color(0xFFFFE084).copy(alpha = 0.52f),
        style = Stroke(width = 2.2f),
    )
    val timberBrush = Brush.linearGradient(
        colorStops = arrayOf(
            0.0f to Color(0xFF7D5234),
            0.5f to Color(0xFF5B3820),
            1.0f to Color(0xFF382010),
        ),
        start = Offset(66f, 518f),
        end = Offset(324f, 734f),
    )
    drawPath(
        Path().apply {
            moveTo(66f, 612f)
            lineTo(195f, 518f)
            lineTo(324f, 612f)
        },
        brush = timberBrush,
        style = Stroke(width = 9.5f, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )

    // Left & right support posts + braces
    drawRoundRect(timberBrush, Offset(74f, 600f), Size(13.5f, 134f), CornerRadius(2f, 2f))
    drawRoundRect(timberBrush, Offset(302.5f, 600f), Size(13.5f, 134f), CornerRadius(2f, 2f))
    val grainColor = Color(0xFF2F1A0D).copy(alpha = 0.55f)
    drawLine(grainColor, Offset(79f, 612f), Offset(79f, 726f), 1f)
    drawLine(grainColor, Offset(83f, 634f), Offset(83f, 704f), 1f)
    drawLine(grainColor, Offset(308f, 616f), Offset(308f, 722f), 1f)
    drawLine(grainColor, Offset(312f, 640f), Offset(312f, 710f), 1f)

    drawLine(Color(0xFF58361F), Offset(84f, 628f), Offset(116f, 582f), 7f, StrokeCap.Round)
    drawLine(Color(0xFF58361F), Offset(306f, 628f), Offset(274f, 582f), 7f, StrokeCap.Round)
    drawLine(Color(0xFFFFE084).copy(alpha = 0.5f), Offset(87.5f, 606f), Offset(87.5f, 732f), 1.8f)
    drawLine(Color(0xFFFFE084).copy(alpha = 0.5f), Offset(302.5f, 606f), Offset(302.5f, 732f), 1.8f)

    // JOSEPH
    drawJoseph()

    // MARY
    drawMary()

    // MANGER WITH BABY JESUS
    drawMangerAndChild(childHaloAlpha)

    // Foreground stones and grass tufts
    drawOval(Color(0xFF1F1610).copy(alpha = 0.88f), Offset(88f, 740f), Size(20f, 8f))
    drawOval(Color(0xFF2A1D14).copy(alpha = 0.88f), Offset(104f, 743.2f), Size(12f, 5.6f))
    drawOval(Color(0xFF1F1610).copy(alpha = 0.88f), Offset(281f, 741.2f), Size(18f, 7.6f))

    val grassColor = Color(0xFF17120E).copy(alpha = 0.85f)
    drawPath(
        Path().apply {
            moveTo(18f, 838f); quadraticTo(22f, 818f, 14f, 806f)
            moveTo(22f, 838f); quadraticTo(28f, 814f, 33f, 802f)
            moveTo(26f, 838f); quadraticTo(36f, 822f, 42f, 812f)
            moveTo(372f, 838f); quadraticTo(368f, 818f, 376f, 806f)
            moveTo(368f, 838f); quadraticTo(362f, 814f, 357f, 802f)
            moveTo(364f, 838f); quadraticTo(354f, 822f, 348f, 812f)
        },
        grassColor,
        style = Stroke(width = 2f, cap = StrokeCap.Round),
    )
}

private fun DrawScope.drawJoseph() {
    drawLine(Color(0xFF8F5E3B), Offset(114f, 598f), Offset(108f, 732f), 3.6f, StrokeCap.Round)
    drawPath(
        Path().apply {
            moveTo(114f, 598f)
            quadraticTo(116f, 589f, 122f, 591f)
        },
        Color(0xFF8F5E3B),
        style = Stroke(width = 3.6f, cap = StrokeCap.Round),
    )
    drawLine(
        Color(0xFFFFE084).copy(alpha = 0.32f),
        Offset(115f, 604f),
        Offset(110f, 726f),
        0.9f,
        StrokeCap.Round,
    )

    // Inner tunic shadow
    drawPath(
        Path().apply {
            moveTo(128f, 624f)
            quadraticTo(118f, 664f, 117f, 732f)
            lineTo(162f, 732f)
            quadraticTo(161f, 672f, 153f, 626f)
            close()
        },
        Color(0xFF3B2112),
    )

    // Draped outer mantle
    drawPath(
        Path().apply {
            moveTo(130f, 620f)
            quadraticTo(145f, 617f, 156f, 633f)
            quadraticTo(164f, 668f, 160f, 728f)
            quadraticTo(142f, 732f, 127f, 726f)
            quadraticTo(123f, 668f, 130f, 620f)
            close()
        },
        Brush.linearGradient(
            colorStops = arrayOf(
                0.0f to Color(0xFF7D4E30),
                0.55f to Color(0xFF59351F),
                1.0f to Color(0xFF3A2112),
            ),
            start = Offset(164f, 617f),
            end = Offset(123f, 732f),
        ),
    )

    drawPath(
        Path().apply {
            moveTo(133f, 636f)
            quadraticTo(137f, 674f, 133f, 724f)
        },
        Color(0xFF361E10).copy(alpha = 0.65f),
        style = Stroke(width = 2.2f, cap = StrokeCap.Round),
    )
    drawPath(
        Path().apply {
            moveTo(144f, 644f)
            quadraticTo(148f, 680f, 145f, 725f)
        },
        Color(0xFF8F5D3B).copy(alpha = 0.55f),
        style = Stroke(width = 1.5f, cap = StrokeCap.Round),
    )

    // Forearm & hand resting on staff
    drawPath(
        Path().apply {
            moveTo(135f, 638f)
            quadraticTo(123f, 646f, 114f, 648f)
            quadraticTo(112f, 653f, 118f, 655f)
            quadraticTo(128f, 654f, 139f, 647f)
            close()
        },
        Color(0xFF6B4026),
    )
    drawCircle(Color(0xFFC99974), radius = 3.6f, center = Offset(114f, 651f))

    // Rim light on cloak
    drawPath(
        Path().apply {
            moveTo(154f, 629f)
            quadraticTo(162f, 668f, 159f, 720f)
        },
        Color(0xFFFFE084).copy(alpha = 0.65f),
        style = Stroke(width = 2f, cap = StrokeCap.Round),
    )

    // Head profile, beard & keffiyeh
    drawPath(
        Path().apply {
            moveTo(141f, 596f)
            quadraticTo(151f, 596f, 154f, 603f)
            lineTo(156f, 607f)
            lineTo(154f, 609f)
            quadraticTo(154f, 614f, 150f, 616f)
            quadraticTo(143f, 617f, 139f, 611f)
            close()
        },
        Color(0xFFC79672),
    )
    drawPath(
        Path().apply {
            moveTo(151f, 599f)
            quadraticTo(154f, 603f, 156f, 607f)
            lineTo(154f, 609f)
        },
        Color(0xFFFFE084).copy(alpha = 0.72f),
        style = Stroke(width = 1.3f, cap = StrokeCap.Round),
    )
    drawPath(
        Path().apply {
            moveTo(142f, 611f)
            quadraticTo(149f, 611f, 154f, 610f)
            quadraticTo(153f, 619f, 146f, 621f)
            quadraticTo(139f, 619f, 139f, 613f)
            close()
        },
        Color(0xFF4A2D1B),
    )
    drawPath(
        Path().apply {
            moveTo(128f, 608f)
            quadraticTo(129f, 589f, 144f, 589f)
            quadraticTo(153f, 589f, 155f, 597f)
            quadraticTo(148f, 595f, 142f, 601f)
            quadraticTo(139f, 609f, 142f, 618f)
            quadraticTo(132f, 621f, 128f, 608f)
            close()
        },
        Color(0xFF855739),
    )
    drawPath(
        Path().apply {
            moveTo(131f, 596f)
            quadraticTo(142f, 592f, 152f, 596f)
        },
        Color(0xFF3B2214),
        style = Stroke(width = 2f, cap = StrokeCap.Round),
    )
    drawPath(
        Path().apply {
            moveTo(144f, 589f)
            quadraticTo(152f, 590f, 155f, 597f)
        },
        Color(0xFFFFE084).copy(alpha = 0.65f),
        style = Stroke(width = 1.6f, cap = StrokeCap.Round),
    )
}

private fun DrawScope.drawMary() {
    drawPath(
        Path().apply {
            moveTo(236f, 642f)
            quadraticTo(216f, 676f, 211f, 732f)
            lineTo(272f, 732f)
            quadraticTo(266f, 680f, 253f, 644f)
            close()
        },
        Brush.linearGradient(
            colorStops = arrayOf(
                0.0f to Color(0xFF264478),
                0.55f to Color(0xFF182D54),
                1.0f to Color(0xFF0F1D38),
            ),
            start = Offset(211f, 642f),
            end = Offset(272f, 732f),
        ),
    )
    drawPath(
        Path().apply {
            moveTo(233f, 622f)
            quadraticTo(249f, 620f, 258f, 638f)
            quadraticTo(265f, 672f, 259f, 716f)
            quadraticTo(240f, 720f, 226f, 700f)
            quadraticTo(225f, 658f, 233f, 622f)
            close()
        },
        Color(0xFF223C6E),
    )
    drawPath(
        Path().apply {
            moveTo(245f, 648f); quadraticTo(248f, 684f, 241f, 726f)
            moveTo(252f, 658f); quadraticTo(256f, 690f, 251f, 724f)
        },
        Color(0xFF10203D).copy(alpha = 0.6f),
        style = Stroke(width = 1.8f, cap = StrokeCap.Round),
    )
    drawPath(
        Path().apply {
            moveTo(236f, 654f)
            quadraticTo(233f, 688f, 228f, 722f)
        },
        Color(0xFF3A60A6).copy(alpha = 0.48f),
        style = Stroke(width = 1.4f, cap = StrokeCap.Round),
    )

    // Face profile
    drawPath(
        Path().apply {
            moveTo(239f, 616f)
            quadraticTo(230f, 616f, 227f, 623f)
            lineTo(225f, 627f)
            lineTo(227f, 629f)
            quadraticTo(228f, 634f, 233f, 636f)
            quadraticTo(240f, 636f, 242f, 628f)
            close()
        },
        Color(0xFFD6A987),
    )
    drawPath(
        Path().apply {
            moveTo(229f, 619f)
            quadraticTo(227f, 623f, 225f, 627f)
            lineTo(227f, 629f)
        },
        Color(0xFFFFE084).copy(alpha = 0.78f),
        style = Stroke(width = 1.3f, cap = StrokeCap.Round),
    )

    // Cream-and-gold veil
    drawPath(
        Path().apply {
            moveTo(231f, 614f)
            quadraticTo(243f, 609f, 253f, 618f)
            quadraticTo(259f, 634f, 256f, 654f)
            quadraticTo(246f, 654f, 240f, 646f)
            quadraticTo(242f, 630f, 238f, 620f)
            quadraticTo(234f, 617f, 231f, 614f)
            close()
        },
        Color(0xFFF3E7D0).copy(alpha = 0.95f),
    )
    drawPath(
        Path().apply {
            moveTo(244f, 619f)
            quadraticTo(249f, 632f, 247f, 649f)
        },
        Color(0xFFD6C4A3).copy(alpha = 0.7f),
        style = Stroke(width = 1.4f, cap = StrokeCap.Round),
    )

    // Forearm & folded hands in prayer
    drawPath(
        Path().apply {
            moveTo(235f, 648f)
            quadraticTo(228f, 654f, 221f, 656f)
        },
        Color(0xFF223C6E),
        style = Stroke(width = 6f, cap = StrokeCap.Round),
    )
    drawPath(
        Path().apply {
            moveTo(224f, 653f)
            quadraticTo(217f, 650f, 215f, 657f)
            quadraticTo(219f, 663f, 227f, 661f)
            close()
        },
        Color(0xFFDFB696),
    )

    // Rim light facing the manger
    drawPath(
        Path().apply {
            moveTo(232f, 614f)
            quadraticTo(227f, 624f, 230f, 640f)
            quadraticTo(219f, 674f, 215f, 720f)
        },
        Color(0xFFFFE084).copy(alpha = 0.72f),
        style = Stroke(width = 2f, cap = StrokeCap.Round),
    )
}

private fun DrawScope.drawMangerAndChild(childHaloAlpha: Float) {
    // Soft luminous halo behind Baby Jesus
    drawCircle(
        brush = Brush.radialGradient(
            colorStops = arrayOf(
                0.0f to Color.White.copy(alpha = 0.95f * childHaloAlpha),
                0.30f to Color(0xFFFFF0CA).copy(alpha = 0.72f * childHaloAlpha),
                0.65f to Color(0xFFFFE084).copy(alpha = 0.25f * childHaloAlpha),
                1.0f to Color(0xFFE8C349).copy(alpha = 0f),
            ),
            center = Offset(195f, 694f),
            radius = 40f,
        ),
        radius = 40f,
        center = Offset(195f, 694f),
    )

    // Golden straw bed
    drawPath(
        Path().apply {
            moveTo(166f, 705f)
            quadraticTo(176f, 693f, 195f, 694f)
            quadraticTo(214f, 693f, 224f, 705f)
            close()
        },
        Color(0xFFE8C349).copy(alpha = 0.96f),
    )
    val strawColor = Color(0xFFFFF0CA).copy(alpha = 0.88f)
    listOf(
        Offset(167f, 704f) to Offset(176f, 696f),
        Offset(178f, 703f) to Offset(185f, 695f),
        Offset(205f, 695f) to Offset(211f, 703f),
        Offset(215f, 696f) to Offset(223f, 704f),
        Offset(164f, 706f) to Offset(171f, 702f),
        Offset(226f, 706f) to Offset(219f, 702f),
    ).forEach { (start, end) ->
        drawLine(strawColor, start, end, 1.4f, StrokeCap.Round)
    }

    // Swaddled Baby Jesus
    drawOval(Color(0xFFFAF3E6), Offset(183f, 690f), Size(30f, 16f))
    drawCircle(Color(0xFFF0CCA8), radius = 5.8f, center = Offset(184.5f, 694.5f))
    drawCircle(Color(0xFFE6B28E).copy(alpha = 0.65f), radius = 1.8f, center = Offset(183.5f, 695.5f))
    drawPath(
        Path().apply {
            moveTo(188f, 692f); quadraticTo(198f, 698f, 211f, 695f)
            moveTo(191f, 699f); quadraticTo(200f, 702f, 209f, 699f)
            moveTo(189f, 696f); quadraticTo(196f, 693f, 204f, 696f)
        },
        Color(0xFFDCC9AC),
        style = Stroke(width = 1.2f, cap = StrokeCap.Round),
    )

    // Wooden manger crib
    val mangerPath = Path().apply {
        moveTo(165f, 704f)
        lineTo(225f, 704f)
        lineTo(217f, 721f)
        lineTo(173f, 721f)
        close()
    }
    drawPath(mangerPath, Color(0xFF664127))
    drawPath(
        mangerPath,
        Color(0xFF3E2210),
        style = Stroke(width = 1.5f, join = StrokeJoin.Round),
    )
    drawLine(Color(0xFF472A16), Offset(167f, 710f), Offset(223f, 710f), 1.2f)
    drawLine(Color(0xFFFFE084).copy(alpha = 0.45f), Offset(169f, 706f), Offset(221f, 706f), 1.4f)

    drawLine(Color(0xFF422410), Offset(175f, 716f), Offset(167f, 735f), 4.2f, StrokeCap.Round)
    drawLine(Color(0xFF5E3A22), Offset(177f, 718f), Offset(188f, 735f), 4.2f, StrokeCap.Round)
    drawLine(Color(0xFF422410), Offset(215f, 716f), Offset(223f, 735f), 4.2f, StrokeCap.Round)
    drawLine(Color(0xFF5E3A22), Offset(213f, 718f), Offset(202f, 735f), 4.2f, StrokeCap.Round)
}
