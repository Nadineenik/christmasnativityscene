package com.nadinee.christmasnativityscene.ui

import android.content.Context
import android.provider.Settings
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.edit
import com.nadinee.christmasnativityscene.R
import com.nadinee.christmasnativityscene.audio.CelestialChimePlayer
import com.nadinee.christmasnativityscene.ui.components.IllustratedNativityCanvas
import com.nadinee.christmasnativityscene.ui.components.RealisticNativityView
import com.nadinee.christmasnativityscene.ui.components.SceneMode
import com.nadinee.christmasnativityscene.ui.components.SkyParticlesCanvas
import com.nadinee.christmasnativityscene.ui.theme.ChristmasNativityTheme
import com.nadinee.christmasnativityscene.ui.theme.Cream
import com.nadinee.christmasnativityscene.ui.theme.DarkOutlineVariant
import com.nadinee.christmasnativityscene.ui.theme.DarkSurface
import com.nadinee.christmasnativityscene.ui.theme.DarkSurfaceContainer
import com.nadinee.christmasnativityscene.ui.theme.DisplayFontFamily
import com.nadinee.christmasnativityscene.ui.theme.OnStarGold
import com.nadinee.christmasnativityscene.ui.theme.StarGold

private const val PREFS_NAME = "nativity_scene_prefs"
private const val KEY_MODE = "scene_mode"
private const val KEY_SOUND = "sound_enabled"

@Composable
fun NativityScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val prefs = remember(context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    val reducedMotion = remember(context) {
        try {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f,
            ) == 0f
        } catch (_: Throwable) {
            false
        }
    }

    var mode by remember {
        mutableStateOf(
            if (prefs.getString(KEY_MODE, "illustrated") == "realistic") {
                SceneMode.Realistic
            } else {
                SceneMode.Illustrated
            }
        )
    }

    var soundEnabled by remember {
        mutableStateOf(prefs.getBoolean(KEY_SOUND, true))
    }

    var isIlluminated by remember { mutableStateOf(false) }
    var burstTrigger by remember { mutableIntStateOf(0) }

    val toggleStar: () -> Unit = {
        val next = !isIlluminated
        isIlluminated = next
        if (next) {
            burstTrigger += 1
            if (soundEnabled) {
                CelestialChimePlayer.play()
            }
        }
    }

    val greetingAlpha by animateFloatAsState(
        targetValue = if (isIlluminated) 1f else 0f,
        animationSpec = tween(
            durationMillis = 850,
            delayMillis = if (isIlluminated) 120 else 0,
            easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f),
        ),
        label = "greetingAlpha",
    )

    val greetingOffsetY by animateDpAsState(
        targetValue = if (isIlluminated) 0.dp else 10.dp,
        animationSpec = tween(
            durationMillis = 850,
            delayMillis = if (isIlluminated) 120 else 0,
            easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f),
        ),
        label = "greetingOffsetY",
    )

    val hintAlpha by animateFloatAsState(
        targetValue = if (isIlluminated) 0f else 0.88f,
        animationSpec = tween(durationMillis = 500),
        label = "hintAlpha",
    )

    val hintOffsetY by animateDpAsState(
        targetValue = if (isIlluminated) 6.dp else 0.dp,
        animationSpec = tween(durationMillis = 500),
        label = "hintOffsetY",
    )

    val starYRatio = if (mode == SceneMode.Realistic) 0.112f else 0.15f

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DarkSurface)
    ) {
        // Ambient Night Sky Gradient Layer
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color(0xFF081226),
                            0.42f to Color(0xFF0D1B35),
                            0.72f to Color(0xFF152647),
                            1.0f to Color(0xFF1C2D4F),
                        )
                    )
                )
        )

        // Active Scene Artwork Layer
        Crossfade(
            targetState = mode,
            animationSpec = tween(durationMillis = 450),
            label = "sceneModeCrossfade",
        ) { currentMode ->
            when (currentMode) {
                SceneMode.Illustrated -> IllustratedNativityCanvas(
                    isIlluminated = isIlluminated,
                    reducedMotion = reducedMotion,
                    onToggleStar = toggleStar,
                )

                SceneMode.Realistic -> RealisticNativityView(
                    isIlluminated = isIlluminated,
                    reducedMotion = reducedMotion,
                    onToggleStar = toggleStar,
                )
            }
        }

        // Twinkling Stars, Falling Snowflakes & Shimmer Motes
        SkyParticlesCanvas(
            mode = mode,
            isIlluminated = isIlluminated,
            burstTrigger = burstTrigger,
            starYRatio = starYRatio,
            reducedMotion = reducedMotion,
        )

        // Minimal Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.header_title),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp,
                    letterSpacing = 0.3.sp,
                    shadow = Shadow(
                        color = Color(0xD9081226),
                        offset = Offset(0f, 1f),
                        blurRadius = 10f,
                    ),
                ),
                color = Cream.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Illustrated | Realistic Switcher
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = DarkSurfaceContainer.copy(alpha = 0.78f),
                    border = BorderStroke(1.dp, DarkOutlineVariant.copy(alpha = 0.6f)),
                ) {
                    Row(
                        modifier = Modifier.padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ModeChipButton(
                            label = stringResource(R.string.mode_illustrated),
                            selected = mode == SceneMode.Illustrated,
                            onClick = {
                                mode = SceneMode.Illustrated
                                prefs.edit { putString(KEY_MODE, "illustrated") }
                            },
                        )
                        ModeChipButton(
                            label = stringResource(R.string.mode_realistic),
                            selected = mode == SceneMode.Realistic,
                            onClick = {
                                mode = SceneMode.Realistic
                                prefs.edit { putString(KEY_MODE, "realistic") }
                            },
                        )
                    }
                }

                // Sound Mute/Unmute Toggle
                val muteDesc = stringResource(
                    if (soundEnabled) R.string.mute_cd else R.string.unmute_cd
                )
                Surface(
                    shape = CircleShape,
                    color = DarkSurfaceContainer.copy(alpha = 0.78f),
                    border = BorderStroke(1.dp, DarkOutlineVariant.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .semantics { contentDescription = muteDesc }
                        .clickable(role = Role.Button) {
                            val nextSound = !soundEnabled
                            soundEnabled = nextSound
                            prefs.edit { putBoolean(KEY_SOUND, nextSound) }
                        },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (soundEnabled) {
                                Icons.AutoMirrored.Rounded.VolumeUp
                            } else {
                                Icons.AutoMirrored.Rounded.VolumeOff
                            },
                            contentDescription = null,
                            tint = if (soundEnabled) Cream.copy(alpha = 0.88f) else Cream.copy(alpha = 0.55f),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }

        // Upper Sky Greeting Overlay
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .padding(top = maxHeight * 0.23f)
                    .widthIn(max = 320.dp)
                    .offset(y = greetingOffsetY)
                    .alpha(greetingAlpha),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .width(48.dp)
                        .height(1.dp)
                        .background(StarGold.copy(alpha = 0.65f))
                )
                Text(
                    text = stringResource(R.string.greeting_message),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        shadow = Shadow(
                            color = Color(0xEB081226),
                            offset = Offset(0f, 2f),
                            blurRadius = 22f,
                        ),
                    ),
                    color = Cream,
                    textAlign = TextAlign.Center,
                )
                Box(
                    modifier = Modifier
                        .width(48.dp)
                        .height(1.dp)
                        .background(StarGold.copy(alpha = 0.65f))
                )
            }
        }

        // Subtle Bottom Interactive Hint
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 28.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = DarkSurfaceContainer.copy(alpha = 0.8f),
                border = BorderStroke(1.dp, DarkOutlineVariant.copy(alpha = 0.6f)),
                modifier = Modifier
                    .offset(y = hintOffsetY)
                    .alpha(hintAlpha)
                    .defaultMinSize(minHeight = 42.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .then(
                        if (!isIlluminated) {
                            Modifier.clickable(role = Role.Button, onClick = toggleStar)
                        } else {
                            Modifier
                        }
                    ),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = StarGold,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = stringResource(R.string.tap_hint),
                        style = MaterialTheme.typography.labelMedium,
                        color = Cream,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun ModeChipButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .defaultMinSize(minHeight = 34.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(if (selected) StarGold else Color.Transparent)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) OnStarGold else Cream.copy(alpha = 0.8f),
            maxLines = 1,
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun NativityScreenPreview() {
    ChristmasNativityTheme {
        NativityScreen()
    }
}
