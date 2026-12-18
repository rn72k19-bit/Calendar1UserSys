package com.example.ui.components

import android.graphics.BitmapFactory
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.example.data.BackgroundMode
import com.example.data.UserPreferences
import com.example.ui.theme.LocalCalendarColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Renders the full-bleed frosted glass background layer according to the user's selected mode.
 * Uses Android 12+ RenderEffect blur (Modifier.blur) and Material You dynamic tonal washes.
 */
@Composable
fun FrostedBackdrop(
    preferences: UserPreferences,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = LocalCalendarColors.current.isDark
    val frost = preferences.frostIntensity.coerceIn(0.25f, 0.96f)

    var customBitmap by remember(preferences.customImagePath) { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(preferences.customImagePath) {
        val path = preferences.customImagePath
        customBitmap = if (path != null && File(path).exists()) {
            withContext(Dispatchers.IO) {
                runCatching {
                    BitmapFactory.decodeFile(path)?.asImageBitmap()
                }.getOrNull()
            }
        } else {
            null
        }
    }

    val effectiveMode = if (
        preferences.backgroundMode == BackgroundMode.CUSTOM_IMAGE && customBitmap == null
    ) {
        BackgroundMode.MATERIAL_YOU_FROSTED
    } else {
        preferences.backgroundMode
    }

    Crossfade(
        targetState = effectiveMode,
        animationSpec = tween(durationMillis = 320),
        modifier = modifier.fillMaxSize(),
        label = "backdrop_crossfade"
    ) { mode ->
        when (mode) {
            BackgroundMode.MATERIAL_YOU_FROSTED -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colorScheme.surface)
                ) {
                    // Subtle ambient Material You tonal light pools behind the frost layer
                    val primaryOrb = colorScheme.primary.copy(alpha = if (isDark) 0.24f else 0.16f)
                    val tertiaryOrb = colorScheme.tertiary.copy(alpha = if (isDark) 0.20f else 0.14f)
                    val secondaryOrb = colorScheme.secondaryContainer.copy(alpha = if (isDark) 0.28f else 0.36f)

                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .blur(radius = (26 + (frost * 46)).dp)
                    ) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(primaryOrb, Color.Transparent),
                                center = Offset(size.width * 0.18f, size.height * 0.14f),
                                radius = size.width * 0.85f
                            ),
                            center = Offset(size.width * 0.18f, size.height * 0.14f),
                            radius = size.width * 0.85f
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(tertiaryOrb, Color.Transparent),
                                center = Offset(size.width * 0.88f, size.height * 0.42f),
                                radius = size.width * 0.78f
                            ),
                            center = Offset(size.width * 0.88f, size.height * 0.42f),
                            radius = size.width * 0.78f
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(secondaryOrb, Color.Transparent),
                                center = Offset(size.width * 0.35f, size.height * 0.86f),
                                radius = size.width * 0.9f
                            ),
                            center = Offset(size.width * 0.35f, size.height * 0.86f),
                            radius = size.width * 0.9f
                        )
                    }

                    // Frosted translucent scrim
                    val scrimAlpha = (0.35f + (frost * 0.45f)).coerceIn(0.32f, 0.82f)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        colorScheme.surface.copy(alpha = scrimAlpha * 0.88f),
                                        colorScheme.surface.copy(alpha = scrimAlpha),
                                        colorScheme.surfaceContainerLow.copy(alpha = (scrimAlpha + 0.06f).coerceAtMost(0.9f))
                                    )
                                )
                            )
                    )
                }
            }

            BackgroundMode.LIVE_WALLPAPER_BLUR -> {
                // Lets Android windowShowWallpaper + windowBlurBehindEnabled shine through
                val tintAlpha = (0.28f + frost * 0.50f).coerceIn(0.28f, 0.82f)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    colorScheme.surface.copy(alpha = tintAlpha * 0.92f),
                                    colorScheme.surface.copy(alpha = tintAlpha),
                                    colorScheme.surfaceContainer.copy(alpha = (tintAlpha + 0.04f).coerceAtMost(0.88f))
                                )
                            )
                        )
                )
            }

            BackgroundMode.CUSTOM_IMAGE -> {
                Box(modifier = Modifier.fillMaxSize()) {
                    customBitmap?.let { bmp ->
                        Image(
                            bitmap = bmp,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .blur(radius = (12 + frost * 34).dp)
                        )
                    }
                    // Frosted tinted overlay preserving razor-sharp contrast over any photo
                    val overlayAlpha = (0.42f + frost * 0.44f).coerceIn(0.42f, 0.88f)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        colorScheme.surface.copy(alpha = overlayAlpha),
                                        colorScheme.surface.copy(alpha = (overlayAlpha - 0.06f).coerceAtLeast(0.36f)),
                                        colorScheme.surfaceContainerLow.copy(alpha = (overlayAlpha + 0.05f).coerceAtMost(0.92f))
                                    )
                                )
                            )
                    )
                }
            }
        }
    }
}
