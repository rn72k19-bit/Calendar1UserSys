package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CalendarMath
import com.example.data.CalendarUiState
import com.example.data.FontOption
import com.example.data.HolidayRepository
import com.example.data.ThemeMode
import com.example.data.UserPreferences
import com.example.data.ZoomLevel
import com.example.ui.components.DecadeCalendarView
import com.example.ui.components.FrostedBackdrop
import com.example.ui.components.HolidayBottomSheetOverlay
import com.example.ui.components.MonthCalendarView
import com.example.ui.components.PinchHierarchyContainer
import com.example.ui.components.YearCalendarView
import com.example.ui.theme.LocalCalendarColors
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun CalendarApp(
    uiState: CalendarUiState,
    preferences: UserPreferences,
    onVisibleMonthChanged: (YearMonth) -> Unit,
    onVisibleYearChanged: (Int) -> Unit,
    onScrollRequestConsumed: () -> Unit,
    onDayTapped: (LocalDate) -> Unit,
    onDismissSheet: () -> Unit,
    onZoomOut: () -> Unit,
    onZoomIn: () -> Unit,
    onMonthSelected: (YearMonth) -> Unit,
    onYearSelected: (Int) -> Unit,
    onJumpToToday: () -> Unit,
    onOpenSettings: () -> Unit,
    onCloseSettings: () -> Unit,
    onFontSelected: (FontOption) -> Unit,
    onThemeSelected: (ThemeMode) -> Unit,
    onBackgroundModeSelected: (com.example.data.BackgroundMode) -> Unit,
    onFrostIntensityChanged: (Float) -> Unit,
    onCustomPhotoPicked: (android.net.Uri) -> Unit,
    onClearCustomPhoto: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Handle hardware/predictive back cleanly across sheet and zoom hierarchy
    BackHandler(enabled = !uiState.showSettings && uiState.isSheetVisible) {
        onDismissSheet()
    }
    BackHandler(enabled = !uiState.showSettings && !uiState.isSheetVisible && uiState.zoomLevel != ZoomLevel.MONTH) {
        onZoomIn()
    }

    val colorScheme = MaterialTheme.colorScheme
    val isDark = LocalCalendarColors.current.isDark
    val haptics = LocalHapticFeedback.current

    Box(modifier = modifier.fillMaxSize()) {
        // Full-bleed frosted glass backdrop
        FrostedBackdrop(preferences = preferences)

        AnimatedContent(
            targetState = uiState.showSettings,
            transitionSpec = {
                if (targetState) {
                    (slideInHorizontally(spring(stiffness = Spring.StiffnessMediumLow)) { it / 5 } + fadeIn()) togetherWith
                        (fadeOut(spring(stiffness = Spring.StiffnessMedium)))
                } else {
                    fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) togetherWith
                        (slideOutHorizontally(spring(stiffness = Spring.StiffnessMedium)) { it / 5 } + fadeOut())
                }
            },
            label = "main_settings_switch"
        ) { inSettings ->
            if (inSettings) {
                SettingsScreen(
                    today = uiState.today,
                    preferences = preferences,
                    photoErrorMessage = uiState.photoErrorMessage,
                    onBack = onCloseSettings,
                    onFontSelected = onFontSelected,
                    onThemeSelected = onThemeSelected,
                    onBackgroundModeSelected = onBackgroundModeSelected,
                    onFrostIntensityChanged = onFrostIntensityChanged,
                    onCustomPhotoPicked = onCustomPhotoPicked,
                    onClearCustomPhoto = onClearCustomPhoto
                )
            } else {
                Box(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                    ) {
                        CalendarTopBar(
                            zoomLevel = uiState.zoomLevel,
                            focusedYearMonth = uiState.focusedYearMonth,
                            onTitleClick = {
                                if (uiState.zoomLevel != ZoomLevel.DECADE) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onZoomOut()
                                }
                            },
                            onOpenSettings = onOpenSettings
                        )

                        PinchHierarchyContainer(
                            canZoomOut = uiState.zoomLevel != ZoomLevel.DECADE,
                            canZoomIn = uiState.zoomLevel != ZoomLevel.MONTH,
                            onZoomOut = onZoomOut,
                            onZoomIn = onZoomIn,
                            modifier = Modifier.weight(1f)
                        ) {
                            AnimatedContent(
                                targetState = uiState.zoomLevel,
                                transitionSpec = {
                                    val zoomingOut = targetState.ordinal > initialState.ordinal
                                    if (zoomingOut) {
                                        (scaleIn(
                                            initialScale = 1.08f,
                                            animationSpec = spring(dampingRatio = 0.88f, stiffness = 420f)
                                        ) + fadeIn()) togetherWith
                                            (scaleOut(
                                                targetScale = 0.90f,
                                                animationSpec = spring(stiffness = 500f)
                                            ) + fadeOut())
                                    } else {
                                        (scaleIn(
                                            initialScale = 0.90f,
                                            animationSpec = spring(dampingRatio = 0.88f, stiffness = 420f)
                                        ) + fadeIn()) togetherWith
                                            (scaleOut(
                                                targetScale = 1.08f,
                                                animationSpec = spring(stiffness = 500f)
                                            ) + fadeOut())
                                    }
                                },
                                label = "zoom_hierarchy_transition"
                            ) { level ->
                                when (level) {
                                    ZoomLevel.MONTH -> MonthCalendarView(
                                        today = uiState.today,
                                        selectedDate = uiState.selectedDate,
                                        focusedYearMonth = uiState.focusedYearMonth,
                                        scrollToMonthRequest = uiState.scrollToMonthRequest,
                                        onScrollRequestConsumed = onScrollRequestConsumed,
                                        onVisibleMonthChanged = onVisibleMonthChanged,
                                        onDayTapped = onDayTapped
                                    )
                                    ZoomLevel.YEAR -> YearCalendarView(
                                        today = uiState.today,
                                        focusedYear = uiState.focusedYearMonth.year,
                                        onVisibleYearChanged = onVisibleYearChanged,
                                        onMonthSelected = onMonthSelected
                                    )
                                    ZoomLevel.DECADE -> DecadeCalendarView(
                                        today = uiState.today,
                                        focusedYear = uiState.focusedYearMonth.year,
                                        onYearSelected = onYearSelected
                                    )
                                }
                            }
                        }
                    }

                    // Floating frosted Today pill when scrolled away from today
                    AnimatedVisibility(
                        visible = uiState.isTodayPillVisible && !uiState.isSheetVisible,
                        enter = scaleIn(spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
                        exit = scaleOut(spring(stiffness = Spring.StiffnessMedium)) + fadeOut(),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .navigationBarsPadding()
                            .padding(end = 20.dp, bottom = 20.dp)
                    ) {
                        Surface(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onJumpToToday()
                            },
                            shape = RoundedCornerShape(50),
                            color = colorScheme.primaryContainer.copy(alpha = if (isDark) 0.90f else 0.94f),
                            tonalElevation = 6.dp,
                            shadowElevation = 6.dp,
                            border = BorderStroke(
                                1.dp,
                                colorScheme.outlineVariant.copy(alpha = 0.5f)
                            ),
                            modifier = Modifier.testTag("today_fab_pill")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Today,
                                    contentDescription = null,
                                    tint = colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = stringResource(R.string.action_today),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }

                    // Minimal frosted-glass floating bottom card for date & holiday details
                    val selectedHolidays = remember(uiState.selectedDate) {
                        uiState.selectedDate?.let { HolidayRepository.getHolidaysForDate(it) }.orEmpty()
                    }
                    HolidayBottomSheetOverlay(
                        visible = uiState.isSheetVisible,
                        date = uiState.selectedDate,
                        today = uiState.today,
                        holidays = selectedHolidays,
                        onDismiss = onDismissSheet
                    )
                }
            }
        }
    }
}

@Composable
private fun CalendarTopBar(
    zoomLevel: ZoomLevel,
    focusedYearMonth: YearMonth,
    onTitleClick: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val titleText = remember(zoomLevel, focusedYearMonth) {
        when (zoomLevel) {
            ZoomLevel.MONTH -> {
                val m = focusedYearMonth.month.getDisplayName(TextStyle.FULL, Locale.getDefault())
                "$m ${focusedYearMonth.year}"
            }
            ZoomLevel.YEAR -> focusedYearMonth.year.toString()
            ZoomLevel.DECADE -> {
                val start = CalendarMath.decadeStart(focusedYearMonth.year)
                "$start – ${(start + 9).coerceAtMost(CalendarMath.MAX_YEAR)}"
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(enabled = zoomLevel != ZoomLevel.DECADE, onClick = onTitleClick)
                    .padding(horizontal = 10.dp, vertical = 8.dp)
                    .testTag("top_bar_period_button")
            ) {
                Text(
                    text = titleText,
                    style = MaterialTheme.typography.headlineSmall,
                    color = colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold
                )
                if (zoomLevel != ZoomLevel.DECADE) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = stringResource(R.string.cd_zoom_out),
                        tint = colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.testTag("open_settings_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = stringResource(R.string.cd_settings),
                    tint = colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}
