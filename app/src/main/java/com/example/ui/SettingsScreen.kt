package com.example.ui

import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.BlurOn
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.SettingsBrightness
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BackgroundMode
import com.example.data.FontOption
import com.example.data.ThemeMode
import com.example.data.UserPreferences
import com.example.ui.theme.LocalCalendarColors
import com.example.ui.theme.fontFamilyFor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate

@Composable
fun SettingsScreen(
    today: LocalDate,
    preferences: UserPreferences,
    photoErrorMessage: String?,
    onBack: () -> Unit,
    onFontSelected: (FontOption) -> Unit,
    onThemeSelected: (ThemeMode) -> Unit,
    onBackgroundModeSelected: (BackgroundMode) -> Unit,
    onFrostIntensityChanged: (Float) -> Unit,
    onCustomPhotoPicked: (android.net.Uri) -> Unit,
    onClearCustomPhoto: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val colorScheme = MaterialTheme.colorScheme
    val isDark = LocalCalendarColors.current.isDark
    val haptics = LocalHapticFeedback.current

    // Zero-permission Android Photo Picker
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onCustomPhotoPicked(uri)
        }
    }

    var previewBitmap by remember(preferences.customImagePath) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(preferences.customImagePath) {
        val path = preferences.customImagePath
        previewBitmap = if (path != null && File(path).exists()) {
            withContext(Dispatchers.IO) {
                runCatching { BitmapFactory.decodeFile(path)?.asImageBitmap() }.getOrNull()
            }
        } else {
            null
        }
    }

    val cardColor = colorScheme.surfaceContainerLow.copy(alpha = if (isDark) 0.72f else 0.80f)
    val cardBorder = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = if (isDark) 0.40f else 0.58f))

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .testTag("settings_screen")
    ) {
        // Minimal frosted top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("settings_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineSmall,
                color = colorScheme.onSurface
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            // Live frameless daily icon preview
            item {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = cardColor,
                        border = cardBorder,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 600.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Frameless numeral preview matching adaptive launcher icon
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(colorScheme.surface)
                            ) {
                                Text(
                                    text = today.dayOfMonth.toString(),
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.settings_icon_preview),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = stringResource(R.string.settings_icon_preview_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Section 1: Typography
            item {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()) {
                        SectionLabel(text = stringResource(R.string.settings_section_typography))
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = cardColor,
                            border = cardBorder,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                val options = listOf(
                                    Triple(
                                        FontOption.SYSTEM,
                                        stringResource(R.string.settings_font_system),
                                        stringResource(R.string.settings_font_subtitle_system)
                                    ),
                                    Triple(
                                        FontOption.ROBOTO,
                                        stringResource(R.string.settings_font_roboto),
                                        stringResource(R.string.settings_font_subtitle_roboto)
                                    ),
                                    Triple(
                                        FontOption.REALME_SANS,
                                        stringResource(R.string.settings_font_realme_sans),
                                        stringResource(R.string.settings_font_subtitle_realme)
                                    )
                                )
                                options.forEachIndexed { idx, (option, title, subtitle) ->
                                    val selected = preferences.fontOption == option
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onFontSelected(option)
                                            }
                                            .padding(horizontal = 18.dp, vertical = 14.dp)
                                            .testTag("font_option_${option.name.lowercase()}"),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = title,
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontFamily = fontFamilyFor(option),
                                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                                ),
                                                color = if (selected) colorScheme.primary else colorScheme.onSurface
                                            )
                                            Text(
                                                text = subtitle,
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    fontFamily = fontFamilyFor(option)
                                                ),
                                                color = colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (selected) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier
                                                    .size(24.dp)
                                                    .clip(CircleShape)
                                                    .background(colorScheme.primary)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    tint = colorScheme.onPrimary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                    if (idx < options.lastIndex) {
                                        HorizontalDivider(
                                            thickness = 0.5.dp,
                                            color = colorScheme.outlineVariant.copy(alpha = 0.35f),
                                            modifier = Modifier.padding(horizontal = 18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Section 2: Theme Mode
            item {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()) {
                        SectionLabel(text = stringResource(R.string.settings_section_theme))
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = cardColor,
                            border = cardBorder,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ThemeSegmentChip(
                                    label = stringResource(R.string.settings_theme_system),
                                    icon = Icons.Outlined.SettingsBrightness,
                                    selected = preferences.themeMode == ThemeMode.SYSTEM,
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onThemeSelected(ThemeMode.SYSTEM)
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("theme_option_system")
                                )
                                ThemeSegmentChip(
                                    label = stringResource(R.string.settings_theme_light),
                                    icon = Icons.Outlined.LightMode,
                                    selected = preferences.themeMode == ThemeMode.LIGHT,
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onThemeSelected(ThemeMode.LIGHT)
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("theme_option_light")
                                )
                                ThemeSegmentChip(
                                    label = stringResource(R.string.settings_theme_dark),
                                    icon = Icons.Outlined.DarkMode,
                                    selected = preferences.themeMode == ThemeMode.DARK,
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onThemeSelected(ThemeMode.DARK)
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("theme_option_dark")
                                )
                            }
                        }
                    }
                }
            }

            // Section 3: App Background (Frosted Glass Modes + Zero-Permission Photo Picker)
            item {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()) {
                        SectionLabel(text = stringResource(R.string.settings_section_background))
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = cardColor,
                            border = cardBorder,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                BackgroundOptionRow(
                                    icon = Icons.Outlined.Palette,
                                    title = stringResource(R.string.settings_bg_material_frosted),
                                    subtitle = stringResource(R.string.settings_bg_material_frosted_desc),
                                    selected = preferences.backgroundMode == BackgroundMode.MATERIAL_YOU_FROSTED,
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onBackgroundModeSelected(BackgroundMode.MATERIAL_YOU_FROSTED)
                                    },
                                    modifier = Modifier.testTag("bg_option_material_frosted")
                                )
                                HorizontalDivider(
                                    thickness = 0.5.dp,
                                    color = colorScheme.outlineVariant.copy(alpha = 0.35f),
                                    modifier = Modifier.padding(horizontal = 18.dp)
                                )
                                BackgroundOptionRow(
                                    icon = Icons.Outlined.BlurOn,
                                    title = stringResource(R.string.settings_bg_wallpaper_blur),
                                    subtitle = stringResource(R.string.settings_bg_wallpaper_blur_desc),
                                    selected = preferences.backgroundMode == BackgroundMode.LIVE_WALLPAPER_BLUR,
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onBackgroundModeSelected(BackgroundMode.LIVE_WALLPAPER_BLUR)
                                    },
                                    modifier = Modifier.testTag("bg_option_wallpaper_blur")
                                )
                                HorizontalDivider(
                                    thickness = 0.5.dp,
                                    color = colorScheme.outlineVariant.copy(alpha = 0.35f),
                                    modifier = Modifier.padding(horizontal = 18.dp)
                                )
                                BackgroundOptionRow(
                                    icon = Icons.Outlined.Image,
                                    title = stringResource(R.string.settings_bg_custom_photo),
                                    subtitle = stringResource(R.string.settings_bg_custom_photo_desc),
                                    selected = preferences.backgroundMode == BackgroundMode.CUSTOM_IMAGE,
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        if (preferences.customImagePath != null) {
                                            onBackgroundModeSelected(BackgroundMode.CUSTOM_IMAGE)
                                        } else {
                                            photoPickerLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        }
                                    },
                                    modifier = Modifier.testTag("bg_option_custom_photo")
                                )

                                // Photo picker controls
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 18.dp, end = 18.dp, bottom = 14.dp, top = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    previewBitmap?.let { bmp ->
                                        Image(
                                            bitmap = bmp,
                                            contentDescription = stringResource(R.string.cd_selected_bg_preview),
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .border(
                                                    1.dp,
                                                    colorScheme.outlineVariant.copy(alpha = 0.5f),
                                                    RoundedCornerShape(12.dp)
                                                )
                                        )
                                    }
                                    Button(
                                        onClick = {
                                            photoPickerLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = colorScheme.primaryContainer,
                                            contentColor = colorScheme.onPrimaryContainer
                                        ),
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier.testTag("pick_photo_button")
                                    ) {
                                        Text(
                                            text = if (previewBitmap != null) {
                                                stringResource(R.string.settings_change_photo)
                                            } else {
                                                stringResource(R.string.settings_pick_photo)
                                            },
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }

                                    if (previewBitmap != null) {
                                        TextButton(
                                            onClick = onClearCustomPhoto,
                                            modifier = Modifier.testTag("clear_photo_button")
                                        ) {
                                            Text(
                                                text = stringResource(R.string.settings_clear_photo),
                                                color = colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }

                                AnimatedVisibility(visible = photoErrorMessage != null) {
                                    Text(
                                        text = photoErrorMessage.orEmpty(),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = LocalCalendarColors.current.weekend,
                                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp)
                                    )
                                }

                                HorizontalDivider(
                                    thickness = 0.5.dp,
                                    color = colorScheme.outlineVariant.copy(alpha = 0.35f),
                                    modifier = Modifier.padding(horizontal = 18.dp)
                                )

                                // Frost intensity slider
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 18.dp, vertical = 14.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = stringResource(R.string.settings_blur_strength),
                                            style = MaterialTheme.typography.titleSmall,
                                            color = colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${(preferences.frostIntensity * 100).toInt()}%",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = colorScheme.primary
                                        )
                                    }
                                    Slider(
                                        value = preferences.frostIntensity,
                                        onValueChange = onFrostIntensityChanged,
                                        valueRange = 0.25f..0.96f,
                                        colors = SliderDefaults.colors(
                                            thumbColor = colorScheme.primary,
                                            activeTrackColor = colorScheme.primary,
                                            inactiveTrackColor = colorScheme.outlineVariant.copy(alpha = 0.5f)
                                        ),
                                        modifier = Modifier.testTag("frost_intensity_slider")
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Minimal privacy badge
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(colorScheme.surfaceContainer.copy(alpha = 0.65f))
                            .border(
                                1.dp,
                                colorScheme.outlineVariant.copy(alpha = 0.3f),
                                RoundedCornerShape(50)
                            )
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Shield,
                            contentDescription = null,
                            tint = colorScheme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = stringResource(R.string.settings_app_version),
                            style = MaterialTheme.typography.labelMedium,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 6.dp)
    )
}

@Composable
private fun ThemeSegmentChip(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) colorScheme.primaryContainer else colorScheme.surface.copy(alpha = 0.0f),
        border = if (selected) {
            BorderStroke(1.dp, colorScheme.primary.copy(alpha = 0.35f))
        } else {
            null
        },
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) colorScheme.onPrimaryContainer else colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) colorScheme.onPrimaryContainer else colorScheme.onSurfaceVariant,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun BackgroundOptionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    if (selected) colorScheme.primaryContainer else colorScheme.surfaceContainerHighest.copy(alpha = 0.55f)
                )
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) colorScheme.onPrimaryContainer else colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (selected) colorScheme.primary else colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant
            )
        }
        if (selected) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(colorScheme.primary)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = colorScheme.onPrimary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
