package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Explicit pure bright red reserved solely for Saturday & Sunday headers/dates.
val WeekendRedLight = Color(0xFFD91F26)
val WeekendRedDark = Color(0xFFFF4D52)

// Fallback cool blue-slate Material You tonal palette (no orange, amber, or coral).
val SlatePrimaryLight = Color(0xFF1F5D78)
val SlateOnPrimaryLight = Color(0xFFFFFFFF)
val SlatePrimaryContainerLight = Color(0xFFC5E7F9)
val SlateOnPrimaryContainerLight = Color(0xFF001E2B)
val SlateSecondaryLight = Color(0xFF4D616C)
val SlateOnSecondaryLight = Color(0xFFFFFFFF)
val SlateSecondaryContainerLight = Color(0xFFD0E6F3)
val SlateOnSecondaryContainerLight = Color(0xFF081E27)
val SlateTertiaryLight = Color(0xFF5D5B7D)
val SlateOnTertiaryLight = Color(0xFFFFFFFF)
val SlateTertiaryContainerLight = Color(0xFFE3DFFF)
val SlateOnTertiaryContainerLight = Color(0xFF1A1836)
val SlateBackgroundLight = Color(0xFFF6F9FB)
val SlateSurfaceLight = Color(0xFFF6F9FB)
val SlateOnSurfaceLight = Color(0xFF171C1F)
val SlateOnSurfaceVariantLight = Color(0xFF40484C)
val SlateOutlineVariantLight = Color(0xFFC0C8CD)

val SlatePrimaryDark = Color(0xFF90CDED)
val SlateOnPrimaryDark = Color(0xFF00344A)
val SlatePrimaryContainerDark = Color(0xFF004C6A)
val SlateOnPrimaryContainerDark = Color(0xFFC5E7F9)
val SlateSecondaryDark = Color(0xFFB4CAD6)
val SlateOnSecondaryDark = Color(0xFF1F333D)
val SlateSecondaryContainerDark = Color(0xFF354A54)
val SlateOnSecondaryContainerDark = Color(0xFFD0E6F3)
val SlateTertiaryDark = Color(0xFFC6C2EA)
val SlateOnTertiaryDark = Color(0xFF2F2D4C)
val SlateTertiaryContainerDark = Color(0xFF454364)
val SlateOnTertiaryContainerDark = Color(0xFFE3DFFF)
val SlateBackgroundDark = Color(0xFF0F1417)
val SlateSurfaceDark = Color(0xFF0F1417)
val SlateOnSurfaceDark = Color(0xFFDFE3E7)
val SlateOnSurfaceVariantDark = Color(0xFFC0C8CD)
val SlateOutlineVariantDark = Color(0xFF40484C)

@Immutable
data class CalendarSemanticColors(
    val weekend: Color,
    val isDark: Boolean
)

val LocalCalendarColors = staticCompositionLocalOf {
    CalendarSemanticColors(
        weekend = WeekendRedLight,
        isDark = false
    )
}
