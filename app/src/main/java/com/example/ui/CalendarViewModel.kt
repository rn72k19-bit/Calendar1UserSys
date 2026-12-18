package com.example.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BackgroundMode
import com.example.data.CalendarUiState
import com.example.data.FontOption
import com.example.data.SettingsStore
import com.example.data.ThemeMode
import com.example.data.UserPreferences
import com.example.data.ZoomLevel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

class CalendarViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsStore = SettingsStore(application.applicationContext)

    val preferences: StateFlow<UserPreferences> = settingsStore.preferences.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UserPreferences()
    )

    private val _uiState = MutableStateFlow(CalendarUiState())
    val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()

    fun refreshToday() {
        val now = LocalDate.now()
        _uiState.update { state ->
            if (state.today != now) state.copy(today = now) else state
        }
    }

    fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return
        val action = intent.action ?: return
        if (action == Intent.ACTION_VIEW) {
            val data = intent.data
            val epochMillis = when {
                data != null && data.scheme == "content" && data.host == "com.android.calendar" -> {
                    data.lastPathSegment?.toLongOrNull()
                }
                intent.hasExtra("beginTime") -> {
                    intent.getLongExtra("beginTime", -1L).takeIf { it > 0L }
                }
                else -> null
            }
            if (epochMillis != null) {
                val targetDate = Instant.ofEpochMilli(epochMillis)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate()
                jumpToDate(targetDate, openSheet = false)
            }
        }
    }

    fun onVisibleMonthChanged(yearMonth: YearMonth) {
        val todayYm = YearMonth.from(_uiState.value.today)
        val awayFromToday = yearMonth != todayYm
        _uiState.update { state ->
            if (state.focusedYearMonth == yearMonth && state.isTodayPillVisible == awayFromToday) {
                state
            } else {
                state.copy(
                    focusedYearMonth = yearMonth,
                    isTodayPillVisible = awayFromToday
                )
            }
        }
    }

    fun onVisibleYearChanged(year: Int) {
        val currentMonth = _uiState.value.focusedYearMonth.monthValue
        val updated = YearMonth.of(year, currentMonth)
        val awayFromToday = year != _uiState.value.today.year
        _uiState.update { state ->
            state.copy(
                focusedYearMonth = updated,
                isTodayPillVisible = awayFromToday
            )
        }
    }

    fun onDayTapped(date: LocalDate) {
        val targetYm = YearMonth.from(date)
        _uiState.update { state ->
            state.copy(
                selectedDate = date,
                focusedYearMonth = targetYm,
                isSheetVisible = true
            )
        }
    }

    fun dismissSheet() {
        _uiState.update { it.copy(isSheetVisible = false) }
    }

    fun zoomOut() {
        _uiState.update { state ->
            val next = when (state.zoomLevel) {
                ZoomLevel.MONTH -> ZoomLevel.YEAR
                ZoomLevel.YEAR -> ZoomLevel.DECADE
                ZoomLevel.DECADE -> ZoomLevel.DECADE
            }
            state.copy(
                zoomLevel = next,
                isSheetVisible = false,
                isTodayPillVisible = when (next) {
                    ZoomLevel.MONTH -> state.focusedYearMonth != YearMonth.from(state.today)
                    ZoomLevel.YEAR -> state.focusedYearMonth.year != state.today.year
                    ZoomLevel.DECADE -> (state.focusedYearMonth.year / 10) != (state.today.year / 10)
                }
            )
        }
    }

    fun zoomIn() {
        _uiState.update { state ->
            val next = when (state.zoomLevel) {
                ZoomLevel.DECADE -> ZoomLevel.YEAR
                ZoomLevel.YEAR -> ZoomLevel.MONTH
                ZoomLevel.MONTH -> ZoomLevel.MONTH
            }
            state.copy(
                zoomLevel = next,
                isSheetVisible = false,
                scrollToMonthRequest = if (next == ZoomLevel.MONTH) {
                    state.focusedYearMonth to System.nanoTime()
                } else {
                    state.scrollToMonthRequest
                },
                isTodayPillVisible = when (next) {
                    ZoomLevel.MONTH -> state.focusedYearMonth != YearMonth.from(state.today)
                    ZoomLevel.YEAR -> state.focusedYearMonth.year != state.today.year
                    ZoomLevel.DECADE -> (state.focusedYearMonth.year / 10) != (state.today.year / 10)
                }
            )
        }
    }

    fun selectMonthFromYearView(yearMonth: YearMonth) {
        _uiState.update { state ->
            state.copy(
                zoomLevel = ZoomLevel.MONTH,
                focusedYearMonth = yearMonth,
                isSheetVisible = false,
                scrollToMonthRequest = yearMonth to System.nanoTime(),
                isTodayPillVisible = yearMonth != YearMonth.from(state.today)
            )
        }
    }

    fun selectYearFromDecadeView(year: Int) {
        val month = _uiState.value.focusedYearMonth.monthValue
        val updated = YearMonth.of(year, month)
        _uiState.update { state ->
            state.copy(
                zoomLevel = ZoomLevel.YEAR,
                focusedYearMonth = updated,
                isSheetVisible = false,
                isTodayPillVisible = year != state.today.year
            )
        }
    }

    fun jumpToToday() {
        jumpToDate(_uiState.value.today, openSheet = false)
    }

    private fun jumpToDate(date: LocalDate, openSheet: Boolean) {
        val targetYm = YearMonth.from(date)
        _uiState.update { state ->
            state.copy(
                zoomLevel = ZoomLevel.MONTH,
                focusedYearMonth = targetYm,
                selectedDate = if (openSheet) date else state.selectedDate,
                isSheetVisible = openSheet,
                isTodayPillVisible = targetYm != YearMonth.from(state.today),
                scrollToMonthRequest = targetYm to System.nanoTime()
            )
        }
    }

    fun consumeScrollRequest() {
        _uiState.update { it.copy(scrollToMonthRequest = null) }
    }

    fun openSettings() {
        _uiState.update { it.copy(showSettings = true, isSheetVisible = false) }
    }

    fun closeSettings() {
        _uiState.update { it.copy(showSettings = false, photoErrorMessage = null) }
    }

    fun setFontOption(option: FontOption) {
        viewModelScope.launch { settingsStore.setFontOption(option) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settingsStore.setThemeMode(mode) }
    }

    fun setBackgroundMode(mode: BackgroundMode) {
        viewModelScope.launch { settingsStore.setBackgroundMode(mode) }
    }

    fun setFrostIntensity(value: Float) {
        viewModelScope.launch { settingsStore.setFrostIntensity(value) }
    }

    fun saveCustomPhoto(uri: Uri) {
        viewModelScope.launch {
            val result = settingsStore.saveCustomBackgroundImage(uri)
            if (result.isFailure) {
                _uiState.update { it.copy(photoErrorMessage = "Unable to load the selected image.") }
            } else {
                _uiState.update { it.copy(photoErrorMessage = null) }
            }
        }
    }

    fun clearCustomPhoto() {
        viewModelScope.launch {
            settingsStore.clearCustomBackgroundImage()
            _uiState.update { it.copy(photoErrorMessage = null) }
        }
    }
}
