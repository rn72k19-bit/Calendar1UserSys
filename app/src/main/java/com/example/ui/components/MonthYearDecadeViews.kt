package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CalendarMath
import com.example.data.DayCellData
import com.example.data.HolidayCategory
import com.example.data.HolidayRepository
import com.example.data.MonthGridData
import com.example.ui.theme.LocalCalendarColors
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import java.time.LocalDate
import java.time.Month
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.hypot

/**
 * Multi-touch pinch detector that strictly ignores single-finger gestures so vertical
 * LazyColumn scrolling remains buttery and conflict-free.
 */
@Composable
fun PinchHierarchyContainer(
    modifier: Modifier = Modifier,
    canZoomOut: Boolean,
    canZoomIn: Boolean,
    onZoomOut: () -> Unit,
    onZoomIn: () -> Unit,
    content: @Composable () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    var liveScale by remember { mutableFloatStateOf(1f) }
    val animatedScale by animateFloatAsState(
        targetValue = liveScale,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 500f),
        label = "pinch_scale"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(canZoomOut, canZoomIn) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    var initialSpan = -1f
                    var triggered = false

                    while (true) {
                        val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                        val pressed = event.changes.filter { it.pressed }

                        if (pressed.isEmpty()) {
                            liveScale = 1f
                            break
                        }

                        if (pressed.size >= 2) {
                            val p0 = pressed[0].position
                            val p1 = pressed[1].position
                            val span = hypot(p1.x - p0.x, p1.y - p0.y)

                            if (initialSpan <= 0f) {
                                initialSpan = span.coerceAtLeast(1f)
                            } else if (!triggered && initialSpan > 16f) {
                                val ratio = (span / initialSpan).coerceIn(0.65f, 1.45f)
                                liveScale = 1f + (ratio - 1f) * 0.35f

                                // Consume multi-touch so vertical scroll never fights the pinch
                                pressed.forEach { it.consume() }

                                if (ratio < 0.78f && canZoomOut) {
                                    triggered = true
                                    liveScale = 1f
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onZoomOut()
                                } else if (ratio > 1.28f && canZoomIn) {
                                    triggered = true
                                    liveScale = 1f
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onZoomIn()
                                }
                            } else {
                                pressed.forEach { it.consume() }
                            }
                        } else if (initialSpan > 0f) {
                            // Released back to 1 finger after a pinch
                            liveScale = 1f
                            initialSpan = -1f
                            triggered = false
                        }
                    }
                }
            }
            .graphicsLayer {
                scaleX = animatedScale
                scaleY = animatedScale
            }
    ) {
        content()
    }
}

/**
 * Sticky Sunday-first weekday row (`S M T W T F S`) with Saturday and Sunday in bright red.
 */
@Composable
fun WeekdayHeaderRow(modifier: Modifier = Modifier) {
    val colorScheme = MaterialTheme.colorScheme
    val weekendColor = LocalCalendarColors.current.weekend

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        CalendarMath.WEEKDAY_HEADERS.forEachIndexed { index, letter ->
            val isWeekend = index == 0 || index == 6
            Text(
                text = letter,
                style = MaterialTheme.typography.labelLarge,
                color = if (isWeekend) weekendColor else colorScheme.onSurfaceVariant,
                fontWeight = if (isWeekend) FontWeight.Bold else FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

/**
 * Continuous vertical scrolling Month View starting at the current month.
 */
@Composable
fun MonthCalendarView(
    today: LocalDate,
    selectedDate: LocalDate?,
    focusedYearMonth: YearMonth,
    scrollToMonthRequest: Pair<YearMonth, Long>?,
    onScrollRequestConsumed: () -> Unit,
    onVisibleMonthChanged: (YearMonth) -> Unit,
    onDayTapped: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val initialIndex = remember { CalendarMath.monthToIndex(focusedYearMonth) }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)

    LaunchedEffect(scrollToMonthRequest?.second) {
        val target = scrollToMonthRequest?.first ?: return@LaunchedEffect
        val idx = CalendarMath.monthToIndex(target)
        val distance = kotlin.math.abs(listState.firstVisibleItemIndex - idx)
        if (distance <= 6) {
            listState.animateScrollToItem(idx)
        } else {
            listState.scrollToItem(idx)
        }
        onScrollRequestConsumed()
    }

    LaunchedEffect(listState) {
        snapshotFlow {
            val layoutInfo = listState.layoutInfo
            val visible = layoutInfo.visibleItemsInfo
            if (visible.isEmpty()) null
            else {
                // Pick the month occupying the upper-center reading band
                val centerY = layoutInfo.viewportStartOffset + (layoutInfo.viewportEndOffset - layoutInfo.viewportStartOffset) / 3
                val best = visible.minByOrNull { item ->
                    val itemCenter = item.offset + item.size / 2
                    kotlin.math.abs(itemCenter - centerY)
                } ?: visible.first()
                CalendarMath.indexToMonth(best.index)
            }
        }
            .filterNotNull()
            .distinctUntilChanged()
            .collect { ym -> onVisibleMonthChanged(ym) }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            WeekdayHeaderRow()
        }
        HorizontalDivider(
            thickness = 0.5.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
        )

        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(top = 8.dp, bottom = 104.dp),
            modifier = Modifier
                .fillMaxSize()
                .testTag("month_lazy_column")
        ) {
            items(
                count = CalendarMath.TOTAL_MONTHS,
                key = { it }
            ) { index ->
                val yearMonth = remember(index) { CalendarMath.indexToMonth(index) }
                val grid = remember(yearMonth, today) { CalendarMath.buildMonthGrid(yearMonth, today) }

                Box(
                    modifier = Modifier
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    MonthSection(
                        grid = grid,
                        today = today,
                        selectedDate = selectedDate,
                        onDayTapped = onDayTapped,
                        modifier = Modifier.widthIn(max = 640.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MonthSection(
    grid: MonthGridData,
    today: LocalDate,
    selectedDate: LocalDate?,
    onDayTapped: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val isCurrentMonth = grid.yearMonth == YearMonth.from(today)
    val monthName = remember(grid.yearMonth) {
        grid.yearMonth.month.getDisplayName(TextStyle.FULL, Locale.getDefault())
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 14.dp)
    ) {
        // Month title row with crisp year label
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = monthName,
                    style = MaterialTheme.typography.headlineMedium,
                    color = if (isCurrentMonth) colorScheme.primary else colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold
                )
                if (grid.yearMonth.year != today.year) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = grid.yearMonth.year.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        color = colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }
            }

            if (isCurrentMonth) {
                Box(
                    modifier = Modifier
                        .padding(bottom = 4.dp)
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(colorScheme.primary)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        grid.weeks.forEach { week ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                week.forEach { cell ->
                    DayCell(
                        cell = cell,
                        isSelected = cell.date == selectedDate,
                        onClick = { onDayTapped(cell.date) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(
            thickness = 0.5.dp,
            color = colorScheme.outlineVariant.copy(alpha = 0.28f),
            modifier = Modifier.padding(horizontal = 10.dp)
        )
    }
}

@Composable
private fun DayCell(
    cell: DayCellData,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val weekendColor = LocalCalendarColors.current.weekend
    val haptics = LocalHapticFeedback.current

    val hasNational = remember(cell.holidays) {
        cell.holidays.any { it.category == HolidayCategory.NATIONAL }
    }
    val hasReligious = remember(cell.holidays) {
        cell.holidays.any { it.category == HolidayCategory.RELIGIOUS }
    }
    val hasRegional = remember(cell.holidays) {
        cell.holidays.any { it.category == HolidayCategory.REGIONAL }
    }
    val hasAnyHoliday = hasNational || hasReligious || hasRegional

    val textColor = when {
        cell.isToday -> colorScheme.onPrimary
        !cell.isInCurrentMonth && cell.isWeekend -> weekendColor.copy(alpha = 0.30f)
        !cell.isInCurrentMonth -> colorScheme.onSurface.copy(alpha = 0.26f)
        cell.isWeekend -> weekendColor
        hasNational -> colorScheme.primary
        else -> colorScheme.onSurface
    }

    val cellTint = when {
        cell.isToday -> Color.Transparent
        isSelected -> colorScheme.primaryContainer.copy(alpha = 0.65f)
        hasNational && cell.isInCurrentMonth -> colorScheme.primaryContainer.copy(alpha = 0.38f)
        hasReligious && cell.isInCurrentMonth -> colorScheme.tertiaryContainer.copy(alpha = 0.24f)
        else -> Color.Transparent
    }

    val cdText = remember(cell) {
        val base = cell.date.toString()
        if (cell.holidays.isEmpty()) base
        else "$base, ${cell.holidays.joinToString { it.name }}"
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .semantics { contentDescription = cdText }
            .testTag("day_${cell.date}")
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(vertical = 4.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            cell.isToday -> colorScheme.primary
                            else -> cellTint
                        }
                    )
                    .then(
                        if (isSelected && !cell.isToday) {
                            Modifier.border(
                                width = 1.5.dp,
                                color = colorScheme.primary,
                                shape = CircleShape
                            )
                        } else {
                            Modifier
                        }
                    )
            ) {
                Text(
                    text = cell.date.dayOfMonth.toString(),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 17.sp,
                        fontWeight = when {
                            cell.isToday -> FontWeight.Bold
                            isSelected || (hasNational && cell.isInCurrentMonth) -> FontWeight.SemiBold
                            cell.isWeekend && cell.isInCurrentMonth -> FontWeight.Medium
                            else -> FontWeight.Normal
                        }
                    ),
                    color = textColor,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(3.dp))

            // Distinct Material You holiday indicators
            Row(
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.height(6.dp)
            ) {
                if (cell.isInCurrentMonth && hasAnyHoliday) {
                    val alpha = if (cell.isToday) 0.9f else 1f
                    if (hasNational) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(colorScheme.primary.copy(alpha = alpha))
                        )
                    }
                    if (hasReligious) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .border(
                                    width = 1.4.dp,
                                    color = colorScheme.tertiary.copy(alpha = alpha),
                                    shape = CircleShape
                                )
                        )
                    }
                    if (hasRegional) {
                        Box(
                            modifier = Modifier
                                .width(8.dp)
                                .height(3.dp)
                                .clip(CircleShape)
                                .background(colorScheme.secondary.copy(alpha = alpha))
                        )
                    }
                }
            }
        }
    }
}

/**
 * Vertically scrolling 12-month Year View grid. Tapping any month drills back into Month View.
 */
@Composable
fun YearCalendarView(
    today: LocalDate,
    focusedYear: Int,
    onVisibleYearChanged: (Int) -> Unit,
    onMonthSelected: (YearMonth) -> Unit,
    modifier: Modifier = Modifier
) {
    val initialYearIndex = remember { CalendarMath.yearToIndex(focusedYear) }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialYearIndex)

    LaunchedEffect(listState) {
        snapshotFlow {
            CalendarMath.indexToYear(listState.firstVisibleItemIndex)
        }
            .distinctUntilChanged()
            .collect { onVisibleYearChanged(it) }
    }

    val isDark = LocalCalendarColors.current.isDark

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val columns = if (maxWidth >= 600.dp) 4 else 3
        val rows = 12 / columns

        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier
                .fillMaxSize()
                .testTag("year_lazy_column")
        ) {
            items(
                count = CalendarMath.MAX_YEAR - CalendarMath.MIN_YEAR + 1,
                key = { CalendarMath.indexToYear(it) }
            ) { index ->
                val year = CalendarMath.indexToYear(index)
                val isCurrentYear = year == today.year

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp)
                        .padding(bottom = 8.dp)
                ) {
                    Text(
                        text = year.toString(),
                        style = MaterialTheme.typography.headlineLarge,
                        color = if (isCurrentYear) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    for (r in 0 until rows) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            for (c in 0 until columns) {
                                val monthNumber = r * columns + c + 1
                                val ym = YearMonth.of(year, monthNumber)
                                MiniMonthCard(
                                    yearMonth = ym,
                                    today = today,
                                    isDark = isDark,
                                    onClick = { onMonthSelected(ym) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniMonthCard(
    yearMonth: YearMonth,
    today: LocalDate,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val weekendColor = LocalCalendarColors.current.weekend
    val haptics = LocalHapticFeedback.current
    val isCurrentMonth = yearMonth == YearMonth.from(today)

    val monthShort = remember(yearMonth) {
        yearMonth.month.getDisplayName(TextStyle.SHORT, Locale.getDefault())
    }
    val offset = remember(yearMonth) {
        CalendarMath.sundayFirstOffset(yearMonth.atDay(1).dayOfWeek)
    }
    val daysCount = remember(yearMonth) { yearMonth.lengthOfMonth() }
    val holidayDays = remember(yearMonth) {
        HolidayRepository.getHolidaysForMonth(yearMonth).map { it.date.dayOfMonth }.toSet()
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isCurrentMonth) {
            colorScheme.primaryContainer.copy(alpha = if (isDark) 0.34f else 0.48f)
        } else {
            colorScheme.surfaceContainerLow.copy(alpha = if (isDark) 0.56f else 0.68f)
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (isCurrentMonth) {
                colorScheme.primary.copy(alpha = 0.48f)
            } else {
                colorScheme.outlineVariant.copy(alpha = 0.32f)
            }
        ),
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .testTag("mini_month_${yearMonth}")
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)) {
            Text(
                text = monthShort,
                style = MaterialTheme.typography.titleSmall,
                color = if (isCurrentMonth) colorScheme.primary else colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 2.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))

            val totalSlots = offset + daysCount
            val weekCount = ((totalSlots + 6) / 7).coerceAtLeast(5)
            for (w in 0 until weekCount) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 1.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    for (col in 0 until 7) {
                        val dayNum = w * 7 + col - offset + 1
                        val valid = dayNum in 1..daysCount
                        val isWeekend = col == 0 || col == 6
                        val isToday = valid && yearMonth.atDay(dayNum) == today
                        val isHoliday = valid && dayNum in holidayDays

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .height(13.dp)
                                .then(
                                    if (isToday) {
                                        Modifier
                                            .clip(CircleShape)
                                            .background(colorScheme.primary)
                                    } else {
                                        Modifier
                                    }
                                )
                        ) {
                            if (valid) {
                                Text(
                                    text = dayNum.toString(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 8.5.sp,
                                        lineHeight = 9.sp,
                                        fontWeight = if (isToday || isHoliday) FontWeight.Bold else FontWeight.Normal
                                    ),
                                    color = when {
                                        isToday -> colorScheme.onPrimary
                                        isHoliday -> colorScheme.primary
                                        isWeekend -> weekendColor
                                        else -> colorScheme.onSurface.copy(alpha = 0.85f)
                                    },
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * 10-year Decade View grid with vertical scrolling across decades.
 * Tapping any year drills into Year View.
 */
@Composable
fun DecadeCalendarView(
    today: LocalDate,
    focusedYear: Int,
    onYearSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val startDecade = CalendarMath.decadeStart(focusedYear)
    val initialDecadeIdx = remember {
        ((startDecade - CalendarMath.FIRST_DECADE_START) / 10)
            .coerceIn(0, CalendarMath.TOTAL_DECADES - 1)
    }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialDecadeIdx)
    val isDark = LocalCalendarColors.current.isDark

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val columns = if (maxWidth >= 600.dp) 5 else 2
        val rows = 10 / columns

        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(28.dp),
            modifier = Modifier
                .fillMaxSize()
                .testTag("decade_lazy_column")
        ) {
            items(
                count = CalendarMath.TOTAL_DECADES,
                key = { CalendarMath.FIRST_DECADE_START + it * 10 }
            ) { idx ->
                val decStart = CalendarMath.FIRST_DECADE_START + idx * 10
                val decEnd = (decStart + 9).coerceAtMost(CalendarMath.MAX_YEAR)
                val isCurrentDecade = today.year in decStart..decEnd

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp)
                ) {
                    Text(
                        text = "$decStart – $decEnd",
                        style = MaterialTheme.typography.headlineSmall,
                        color = if (isCurrentDecade) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 10.dp)
                    )

                    for (r in 0 until rows) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            for (c in 0 until columns) {
                                val year = decStart + r * columns + c
                                if (year <= CalendarMath.MAX_YEAR) {
                                    DecadeYearTile(
                                        year = year,
                                        isCurrentYear = year == today.year,
                                        hasFestivals = HolidayRepository.hasEntriesInYear(year),
                                        isDark = isDark,
                                        onClick = { onYearSelected(year) },
                                        modifier = Modifier.weight(1f)
                                    )
                                } else {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DecadeYearTile(
    year: Int,
    isCurrentYear: Boolean,
    hasFestivals: Boolean,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = when {
            isCurrentYear -> colorScheme.primaryContainer.copy(alpha = if (isDark) 0.52f else 0.72f)
            else -> colorScheme.surfaceContainerLow.copy(alpha = if (isDark) 0.62f else 0.76f)
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (isCurrentYear) {
                colorScheme.primary.copy(alpha = 0.65f)
            } else {
                colorScheme.outlineVariant.copy(alpha = 0.36f)
            }
        ),
        modifier = modifier
            .height(92.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .testTag("decade_year_$year")
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = year.toString(),
                    style = MaterialTheme.typography.headlineMedium,
                    color = if (isCurrentYear) colorScheme.onPrimaryContainer else colorScheme.onSurface,
                    fontWeight = if (isCurrentYear) FontWeight.Bold else FontWeight.Medium
                )
                if (hasFestivals) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(colorScheme.primary)
                        )
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .border(1.2.dp, colorScheme.tertiary, CircleShape)
                        )
                        Box(
                            modifier = Modifier
                                .width(8.dp)
                                .height(3.dp)
                                .clip(CircleShape)
                                .background(colorScheme.secondary)
                        )
                    }
                }
            }
        }
    }
}
