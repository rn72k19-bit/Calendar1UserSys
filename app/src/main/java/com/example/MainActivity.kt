package com.example

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.BackgroundMode
import com.example.data.ThemeMode
import com.example.system.DailyIconManager
import com.example.ui.CalendarApp
import com.example.ui.CalendarViewModel
import com.example.ui.theme.CalendarTheme

class MainActivity : ComponentActivity() {

    private val viewModel: CalendarViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Fallback check keeping the frameless daily launcher icon synced with today's date
        DailyIconManager.syncDailyIcon(applicationContext)

        viewModel.handleIncomingIntent(intent)

        enableEdgeToEdge()
        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val preferences by viewModel.preferences.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val isDark = when (preferences.themeMode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            // Keep system bars cleanly legible over frosted light/dark surfaces
            LaunchedEffect(isDark) {
                enableEdgeToEdge(
                    statusBarStyle = if (isDark) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    },
                    navigationBarStyle = if (isDark) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    }
                )
            }

            // Toggle Android 12+ native window blur behind for Live Wallpaper Blur mode
            LaunchedEffect(preferences.backgroundMode, preferences.frostIntensity) {
                applyWindowBlurMode(
                    enabled = preferences.backgroundMode == BackgroundMode.LIVE_WALLPAPER_BLUR,
                    frostIntensity = preferences.frostIntensity
                )
            }

            CalendarTheme(
                themeMode = preferences.themeMode,
                fontOption = preferences.fontOption
            ) {
                CalendarApp(
                    uiState = uiState,
                    preferences = preferences,
                    onVisibleMonthChanged = viewModel::onVisibleMonthChanged,
                    onVisibleYearChanged = viewModel::onVisibleYearChanged,
                    onScrollRequestConsumed = viewModel::consumeScrollRequest,
                    onDayTapped = viewModel::onDayTapped,
                    onDismissSheet = viewModel::dismissSheet,
                    onZoomOut = viewModel::zoomOut,
                    onZoomIn = viewModel::zoomIn,
                    onMonthSelected = viewModel::selectMonthFromYearView,
                    onYearSelected = viewModel::selectYearFromDecadeView,
                    onJumpToToday = viewModel::jumpToToday,
                    onOpenSettings = viewModel::openSettings,
                    onCloseSettings = viewModel::closeSettings,
                    onFontSelected = viewModel::setFontOption,
                    onThemeSelected = viewModel::setThemeMode,
                    onBackgroundModeSelected = viewModel::setBackgroundMode,
                    onFrostIntensityChanged = viewModel::setFrostIntensity,
                    onCustomPhotoPicked = viewModel::saveCustomPhoto,
                    onClearCustomPhoto = viewModel::clearCustomPhoto
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        viewModel.handleIncomingIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshToday()
        DailyIconManager.syncDailyIcon(applicationContext)
    }

    private fun applyWindowBlurMode(enabled: Boolean, frostIntensity: Float) {
        if (enabled) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER)
            window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
            window.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val radiusPx = (24 + frostIntensity * 72).toInt()
                val attrs = window.attributes
                attrs.blurBehindRadius = radiusPx
                window.attributes = attrs
                runCatching { window.setBackgroundBlurRadius(radiusPx) }
            }
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER)
            window.clearFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val attrs = window.attributes
                attrs.blurBehindRadius = 0
                window.attributes = attrs
                runCatching { window.setBackgroundBlurRadius(0) }
            }
        }
    }
}
