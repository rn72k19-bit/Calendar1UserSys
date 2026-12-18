package com.example.data

import androidx.compose.runtime.Immutable
import java.time.LocalDate
import java.time.YearMonth

@Immutable
enum class HolidayCategory(val label: String) {
    NATIONAL("National"),
    RELIGIOUS("Religious"),
    REGIONAL("Regional")
}

@Immutable
data class HolidayEntry(
    val date: LocalDate,
    val name: String,
    val category: HolidayCategory
)

enum class ZoomLevel {
    MONTH,
    YEAR,
    DECADE
}

enum class FontOption {
    SYSTEM,
    ROBOTO,
    REALME_SANS
}

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

enum class BackgroundMode {
    MATERIAL_YOU_FROSTED,
    LIVE_WALLPAPER_BLUR,
    CUSTOM_IMAGE
}

@Immutable
data class UserPreferences(
    val fontOption: FontOption = FontOption.SYSTEM,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val backgroundMode: BackgroundMode = BackgroundMode.MATERIAL_YOU_FROSTED,
    val customImagePath: String? = null,
    val frostIntensity: Float = 0.72f
)

@Immutable
data class DayCellData(
    val date: LocalDate,
    val isInCurrentMonth: Boolean,
    val isToday: Boolean,
    val isWeekend: Boolean,
    val holidays: List<HolidayEntry>
)

@Immutable
data class MonthGridData(
    val yearMonth: YearMonth,
    val weeks: List<List<DayCellData>>
)

@Immutable
data class CalendarUiState(
    val today: LocalDate = LocalDate.now(),
    val zoomLevel: ZoomLevel = ZoomLevel.MONTH,
    val focusedYearMonth: YearMonth = YearMonth.now(),
    val selectedDate: LocalDate? = null,
    val isSheetVisible: Boolean = false,
    val showSettings: Boolean = false,
    val isTodayPillVisible: Boolean = false,
    val scrollToMonthRequest: Pair<YearMonth, Long>? = null,
    val photoErrorMessage: String? = null
)
