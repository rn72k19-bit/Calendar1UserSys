package com.example.data

import java.time.LocalDate
import java.time.YearMonth

/**
 * Offline static dataset covering 2026 and 2027 National, Religious,
 * and Regional/Cultural observances. Stored in-memory with O(1) date lookup.
 */
object HolidayRepository {

    private fun entry(year: Int, month: Int, day: Int, name: String, category: HolidayCategory) =
        HolidayEntry(LocalDate.of(year, month, day), name, category)

    val allEntries: List<HolidayEntry> = listOf(
        // ==================== 2026 NATIONAL ====================
        entry(2026, 1, 26, "Republic Day", HolidayCategory.NATIONAL),
        entry(2026, 8, 15, "Independence Day", HolidayCategory.NATIONAL),
        entry(2026, 10, 2, "Gandhi Jayanti", HolidayCategory.NATIONAL),

        // ==================== 2026 RELIGIOUS ====================
        entry(2026, 1, 14, "Makar Sankranti", HolidayCategory.RELIGIOUS),
        entry(2026, 1, 23, "Vasant Panchami", HolidayCategory.RELIGIOUS),
        entry(2026, 2, 15, "Maha Shivaratri", HolidayCategory.RELIGIOUS),
        entry(2026, 3, 3, "Holika Dahan", HolidayCategory.RELIGIOUS),
        entry(2026, 3, 4, "Holi", HolidayCategory.RELIGIOUS),
        entry(2026, 3, 21, "Id-ul-Fitr (Eid)", HolidayCategory.RELIGIOUS),
        entry(2026, 3, 26, "Ram Navami", HolidayCategory.RELIGIOUS),
        entry(2026, 3, 31, "Mahavir Jayanti", HolidayCategory.RELIGIOUS),
        entry(2026, 4, 3, "Good Friday", HolidayCategory.RELIGIOUS),
        entry(2026, 4, 5, "Easter Sunday", HolidayCategory.RELIGIOUS),
        entry(2026, 5, 1, "Buddha Purnima", HolidayCategory.RELIGIOUS),
        entry(2026, 5, 27, "Bakrid / Eid-ul-Adha", HolidayCategory.RELIGIOUS),
        entry(2026, 6, 26, "Muharram (Ashura)", HolidayCategory.RELIGIOUS),
        entry(2026, 7, 16, "Rath Yatra", HolidayCategory.RELIGIOUS),
        entry(2026, 7, 29, "Guru Purnima", HolidayCategory.RELIGIOUS),
        entry(2026, 8, 25, "Milad-un-Nabi", HolidayCategory.RELIGIOUS),
        entry(2026, 8, 28, "Raksha Bandhan", HolidayCategory.RELIGIOUS),
        entry(2026, 9, 4, "Janmashtami", HolidayCategory.RELIGIOUS),
        entry(2026, 9, 14, "Ganesh Chaturthi", HolidayCategory.RELIGIOUS),
        entry(2026, 10, 11, "Sharad Navratri Begins", HolidayCategory.RELIGIOUS),
        entry(2026, 10, 19, "Maha Ashtami", HolidayCategory.RELIGIOUS),
        entry(2026, 10, 20, "Dussehra (Vijayadashami)", HolidayCategory.RELIGIOUS),
        entry(2026, 10, 29, "Karva Chauth", HolidayCategory.RELIGIOUS),
        entry(2026, 11, 6, "Dhanteras", HolidayCategory.RELIGIOUS),
        entry(2026, 11, 8, "Diwali (Deepavali)", HolidayCategory.RELIGIOUS),
        entry(2026, 11, 10, "Govardhan Puja", HolidayCategory.RELIGIOUS),
        entry(2026, 11, 11, "Bhai Dooj", HolidayCategory.RELIGIOUS),
        entry(2026, 11, 15, "Chhath Puja", HolidayCategory.RELIGIOUS),
        entry(2026, 11, 24, "Guru Nanak Jayanti", HolidayCategory.RELIGIOUS),
        entry(2026, 12, 25, "Christmas Day", HolidayCategory.RELIGIOUS),

        // ==================== 2026 REGIONAL & CULTURAL ====================
        entry(2026, 1, 1, "New Year's Day", HolidayCategory.REGIONAL),
        entry(2026, 1, 13, "Lohri", HolidayCategory.REGIONAL),
        entry(2026, 1, 14, "Pongal", HolidayCategory.REGIONAL),
        entry(2026, 1, 15, "Magh Bihu", HolidayCategory.REGIONAL),
        entry(2026, 1, 15, "Thiruvalluvar Day", HolidayCategory.REGIONAL),
        entry(2026, 1, 23, "Netaji Subhas Chandra Bose Jayanti", HolidayCategory.REGIONAL),
        entry(2026, 2, 19, "Chhatrapati Shivaji Maharaj Jayanti", HolidayCategory.REGIONAL),
        entry(2026, 3, 19, "Ugadi / Gudi Padwa", HolidayCategory.REGIONAL),
        entry(2026, 3, 20, "Cheti Chand", HolidayCategory.REGIONAL),
        entry(2026, 4, 14, "Baisakhi / Puthandu", HolidayCategory.REGIONAL),
        entry(2026, 4, 14, "Ambedkar Jayanti", HolidayCategory.REGIONAL),
        entry(2026, 4, 14, "Vishu", HolidayCategory.REGIONAL),
        entry(2026, 4, 15, "Pohela Boishakh / Bohag Bihu", HolidayCategory.REGIONAL),
        entry(2026, 5, 1, "Maharashtra / Labour Day", HolidayCategory.REGIONAL),
        entry(2026, 5, 9, "Rabindranath Tagore Jayanti", HolidayCategory.REGIONAL),
        entry(2026, 8, 16, "Parsi New Year (Navroz)", HolidayCategory.REGIONAL),
        entry(2026, 8, 26, "Thiruvonam (Onam)", HolidayCategory.REGIONAL),
        entry(2026, 9, 17, "Vishwakarma Puja", HolidayCategory.REGIONAL),
        entry(2026, 10, 17, "Kati Bihu", HolidayCategory.REGIONAL),
        entry(2026, 10, 20, "Durga Puja (Dashami)", HolidayCategory.REGIONAL),
        entry(2026, 10, 25, "Maharishi Valmiki Jayanti", HolidayCategory.REGIONAL),
        entry(2026, 11, 1, "Karnataka Rajyotsava", HolidayCategory.REGIONAL),
        entry(2026, 11, 14, "Children's Day", HolidayCategory.REGIONAL),
        entry(2026, 12, 24, "Christmas Eve", HolidayCategory.REGIONAL),
        entry(2026, 12, 31, "New Year's Eve", HolidayCategory.REGIONAL),

        // ==================== 2027 NATIONAL ====================
        entry(2027, 1, 26, "Republic Day", HolidayCategory.NATIONAL),
        entry(2027, 8, 15, "Independence Day", HolidayCategory.NATIONAL),
        entry(2027, 10, 2, "Gandhi Jayanti", HolidayCategory.NATIONAL),

        // ==================== 2027 RELIGIOUS ====================
        entry(2027, 1, 14, "Makar Sankranti", HolidayCategory.RELIGIOUS),
        entry(2027, 2, 11, "Vasant Panchami", HolidayCategory.RELIGIOUS),
        entry(2027, 3, 6, "Maha Shivaratri", HolidayCategory.RELIGIOUS),
        entry(2027, 3, 10, "Id-ul-Fitr (Eid)", HolidayCategory.RELIGIOUS),
        entry(2027, 3, 21, "Holika Dahan", HolidayCategory.RELIGIOUS),
        entry(2027, 3, 22, "Holi", HolidayCategory.RELIGIOUS),
        entry(2027, 3, 26, "Good Friday", HolidayCategory.RELIGIOUS),
        entry(2027, 3, 28, "Easter Sunday", HolidayCategory.RELIGIOUS),
        entry(2027, 4, 15, "Ram Navami", HolidayCategory.RELIGIOUS),
        entry(2027, 4, 18, "Mahavir Jayanti", HolidayCategory.RELIGIOUS),
        entry(2027, 5, 17, "Bakrid / Eid-ul-Adha", HolidayCategory.RELIGIOUS),
        entry(2027, 5, 20, "Buddha Purnima", HolidayCategory.RELIGIOUS),
        entry(2027, 6, 16, "Muharram (Ashura)", HolidayCategory.RELIGIOUS),
        entry(2027, 7, 5, "Rath Yatra", HolidayCategory.RELIGIOUS),
        entry(2027, 7, 18, "Guru Purnima", HolidayCategory.RELIGIOUS),
        entry(2027, 8, 15, "Milad-un-Nabi", HolidayCategory.RELIGIOUS),
        entry(2027, 8, 17, "Raksha Bandhan", HolidayCategory.RELIGIOUS),
        entry(2027, 8, 25, "Janmashtami", HolidayCategory.RELIGIOUS),
        entry(2027, 9, 4, "Ganesh Chaturthi", HolidayCategory.RELIGIOUS),
        entry(2027, 9, 30, "Sharad Navratri Begins", HolidayCategory.RELIGIOUS),
        entry(2027, 10, 8, "Maha Ashtami", HolidayCategory.RELIGIOUS),
        entry(2027, 10, 9, "Dussehra (Vijayadashami)", HolidayCategory.RELIGIOUS),
        entry(2027, 10, 18, "Karva Chauth", HolidayCategory.RELIGIOUS),
        entry(2027, 10, 27, "Dhanteras", HolidayCategory.RELIGIOUS),
        entry(2027, 10, 29, "Diwali (Deepavali)", HolidayCategory.RELIGIOUS),
        entry(2027, 10, 30, "Govardhan Puja", HolidayCategory.RELIGIOUS),
        entry(2027, 10, 31, "Bhai Dooj", HolidayCategory.RELIGIOUS),
        entry(2027, 11, 4, "Chhath Puja", HolidayCategory.RELIGIOUS),
        entry(2027, 11, 14, "Guru Nanak Jayanti", HolidayCategory.RELIGIOUS),
        entry(2027, 12, 25, "Christmas Day", HolidayCategory.RELIGIOUS),

        // ==================== 2027 REGIONAL & CULTURAL ====================
        entry(2027, 1, 1, "New Year's Day", HolidayCategory.REGIONAL),
        entry(2027, 1, 13, "Lohri", HolidayCategory.REGIONAL),
        entry(2027, 1, 15, "Pongal", HolidayCategory.REGIONAL),
        entry(2027, 1, 15, "Magh Bihu", HolidayCategory.REGIONAL),
        entry(2027, 1, 16, "Thiruvalluvar Day", HolidayCategory.REGIONAL),
        entry(2027, 1, 23, "Netaji Subhas Chandra Bose Jayanti", HolidayCategory.REGIONAL),
        entry(2027, 2, 19, "Chhatrapati Shivaji Maharaj Jayanti", HolidayCategory.REGIONAL),
        entry(2027, 4, 7, "Ugadi / Gudi Padwa", HolidayCategory.REGIONAL),
        entry(2027, 4, 8, "Cheti Chand", HolidayCategory.REGIONAL),
        entry(2027, 4, 14, "Baisakhi / Puthandu", HolidayCategory.REGIONAL),
        entry(2027, 4, 14, "Ambedkar Jayanti", HolidayCategory.REGIONAL),
        entry(2027, 4, 15, "Pohela Boishakh / Bohag Bihu", HolidayCategory.REGIONAL),
        entry(2027, 4, 15, "Vishu", HolidayCategory.REGIONAL),
        entry(2027, 5, 1, "Maharashtra / Labour Day", HolidayCategory.REGIONAL),
        entry(2027, 5, 9, "Rabindranath Tagore Jayanti", HolidayCategory.REGIONAL),
        entry(2027, 8, 16, "Parsi New Year (Navroz)", HolidayCategory.REGIONAL),
        entry(2027, 9, 12, "Thiruvonam (Onam)", HolidayCategory.REGIONAL),
        entry(2027, 9, 17, "Vishwakarma Puja", HolidayCategory.REGIONAL),
        entry(2027, 10, 9, "Durga Puja (Dashami)", HolidayCategory.REGIONAL),
        entry(2027, 10, 15, "Maharishi Valmiki Jayanti", HolidayCategory.REGIONAL),
        entry(2027, 10, 18, "Kati Bihu", HolidayCategory.REGIONAL),
        entry(2027, 11, 1, "Karnataka Rajyotsava", HolidayCategory.REGIONAL),
        entry(2027, 11, 14, "Children's Day", HolidayCategory.REGIONAL),
        entry(2027, 12, 24, "Christmas Eve", HolidayCategory.REGIONAL),
        entry(2027, 12, 31, "New Year's Eve", HolidayCategory.REGIONAL),
    )

    private val byDate: Map<LocalDate, List<HolidayEntry>> = allEntries.groupBy { it.date }

    private val yearsWithEntries: Set<Int> = allEntries.map { it.date.year }.toSet()

    private val byMonth: Map<YearMonth, List<HolidayEntry>> =
        allEntries.groupBy { YearMonth.from(it.date) }

    fun getHolidaysForDate(date: LocalDate): List<HolidayEntry> = byDate[date].orEmpty()

    fun getHolidaysForMonth(yearMonth: YearMonth): List<HolidayEntry> =
        byMonth[yearMonth].orEmpty()

    fun hasEntriesInYear(year: Int): Boolean = year in yearsWithEntries
}
