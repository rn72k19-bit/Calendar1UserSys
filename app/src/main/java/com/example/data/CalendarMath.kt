package com.example.data

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

/**
 * Pure Sunday-first calendar math aligned with the exportable Rust core engine.
 */
object CalendarMath {
    const val MIN_YEAR = 1970
    const val MAX_YEAR = 2100

    val FIRST_MONTH: YearMonth = YearMonth.of(MIN_YEAR, 1)
    val TOTAL_MONTHS: Int = (MAX_YEAR - MIN_YEAR + 1) * 12

    val FIRST_DECADE_START: Int = MIN_YEAR
    val TOTAL_DECADES: Int = ((MAX_YEAR - MIN_YEAR) / 10) + 1

    val WEEKDAY_HEADERS: List<String> = listOf("S", "M", "T", "W", "T", "F", "S")

    fun monthToIndex(yearMonth: YearMonth): Int =
        ChronoUnit.MONTHS.between(FIRST_MONTH, yearMonth).toInt().coerceIn(0, TOTAL_MONTHS - 1)

    fun indexToMonth(index: Int): YearMonth =
        FIRST_MONTH.plusMonths(index.coerceIn(0, TOTAL_MONTHS - 1).toLong())

    fun yearToIndex(year: Int): Int =
        (year - MIN_YEAR).coerceIn(0, MAX_YEAR - MIN_YEAR)

    fun indexToYear(index: Int): Int =
        (MIN_YEAR + index).coerceIn(MIN_YEAR, MAX_YEAR)

    fun decadeStart(year: Int): Int = (year / 10) * 10

    fun isWeekend(dayOfWeek: DayOfWeek): Boolean =
        dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY

    /**
     * Converts Java DayOfWeek (MON=1..SUN=7) to Sunday-first column index (SUN=0..SAT=6).
     */
    fun sundayFirstOffset(dayOfWeek: DayOfWeek): Int = dayOfWeek.value % 7

    fun buildMonthGrid(yearMonth: YearMonth, today: LocalDate): MonthGridData {
        val firstOfMonth = yearMonth.atDay(1)
        val leadingDays = sundayFirstOffset(firstOfMonth.dayOfWeek)
        val daysInMonth = yearMonth.lengthOfMonth()
        val totalCells = ((leadingDays + daysInMonth + 6) / 7) * 7
        val gridStart = firstOfMonth.minusDays(leadingDays.toLong())

        val weeks = ArrayList<List<DayCellData>>(totalCells / 7)
        for (week in 0 until totalCells / 7) {
            val row = ArrayList<DayCellData>(7)
            for (col in 0 until 7) {
                val date = gridStart.plusDays((week * 7 + col).toLong())
                row.add(
                    DayCellData(
                        date = date,
                        isInCurrentMonth = date.month == yearMonth.month && date.year == yearMonth.year,
                        isToday = date == today,
                        isWeekend = col == 0 || col == 6,
                        holidays = HolidayRepository.getHolidaysForDate(date)
                    )
                )
            }
            weeks.add(row)
        }
        return MonthGridData(yearMonth = yearMonth, weeks = weeks)
    }
}
