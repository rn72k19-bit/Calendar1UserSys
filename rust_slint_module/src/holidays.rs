//! Zero-allocation static holiday and festival dataset for 2026 and 2027.

#[derive(Copy, Clone, Debug, Eq, PartialEq)]
#[repr(u8)]
pub enum HolidayCategory {
    National = 0,
    Religious = 1,
    Regional = 2,
}

impl HolidayCategory {
    pub const fn label(self) -> &'static str {
        match self {
            HolidayCategory::National => "National",
            HolidayCategory::Religious => "Religious",
            HolidayCategory::Regional => "Regional",
        }
    }
}

#[derive(Copy, Clone, Debug)]
pub struct HolidayEntry {
    pub year: i32,
    pub month: u8,
    pub day: u8,
    pub name: &'static str,
    pub category: HolidayCategory,
}

pub const HOLIDAYS_2026_2027: &[HolidayEntry] = &[
    // --- 2026 National ---
    HolidayEntry { year: 2026, month: 1, day: 26, name: "Republic Day", category: HolidayCategory::National },
    HolidayEntry { year: 2026, month: 8, day: 15, name: "Independence Day", category: HolidayCategory::National },
    HolidayEntry { year: 2026, month: 10, day: 2, name: "Gandhi Jayanti", category: HolidayCategory::National },

    // --- 2026 Religious ---
    HolidayEntry { year: 2026, month: 1, day: 14, name: "Makar Sankranti", category: HolidayCategory::Religious },
    HolidayEntry { year: 2026, month: 1, day: 23, name: "Vasant Panchami", category: HolidayCategory::Religious },
    HolidayEntry { year: 2026, month: 2, day: 15, name: "Maha Shivaratri", category: HolidayCategory::Religious },
    HolidayEntry { year: 2026, month: 3, day: 3, name: "Holika Dahan", category: HolidayCategory::Religious },
    HolidayEntry { year: 2026, month: 3, day: 4, name: "Holi", category: HolidayCategory::Religious },
    HolidayEntry { year: 2026, month: 3, day: 21, name: "Id-ul-Fitr (Eid)", category: HolidayCategory::Religious },
    HolidayEntry { year: 2026, month: 3, day: 26, name: "Ram Navami", category: HolidayCategory::Religious },
    HolidayEntry { year: 2026, month: 3, day: 31, name: "Mahavir Jayanti", category: HolidayCategory::Religious },
    HolidayEntry { year: 2026, month: 4, day: 3, name: "Good Friday", category: HolidayCategory::Religious },
    HolidayEntry { year: 2026, month: 4, day: 5, name: "Easter Sunday", category: HolidayCategory::Religious },
    HolidayEntry { year: 2026, month: 5, day: 1, name: "Buddha Purnima", category: HolidayCategory::Religious },
    HolidayEntry { year: 2026, month: 5, day: 27, name: "Bakrid / Eid-ul-Adha", category: HolidayCategory::Religious },
    HolidayEntry { year: 2026, month: 6, day: 26, name: "Muharram (Ashura)", category: HolidayCategory::Religious },
    HolidayEntry { year: 2026, month: 7, day: 16, name: "Rath Yatra", category: HolidayCategory::Religious },
    HolidayEntry { year: 2026, month: 7, day: 29, name: "Guru Purnima", category: HolidayCategory::Religious },
    HolidayEntry { year: 2026, month: 8, day: 25, name: "Milad-un-Nabi", category: HolidayCategory::Religious },
    HolidayEntry { year: 2026, month: 8, day: 28, name: "Raksha Bandhan", category: HolidayCategory::Religious },
    HolidayEntry { year: 2026, month: 9, day: 4, name: "Janmashtami", category: HolidayCategory::Religious },
    HolidayEntry { year: 2026, month: 9, day: 14, name: "Ganesh Chaturthi", category: HolidayCategory::Religious },
    HolidayEntry { year: 2026, month: 10, day: 11, name: "Sharad Navratri Begins", category: HolidayCategory::Religious },
    HolidayEntry { year: 2026, month: 10, day: 19, name: "Maha Ashtami", category: HolidayCategory::Religious },
    HolidayEntry { year: 2026, month: 10, day: 20, name: "Dussehra (Vijayadashami)", category: HolidayCategory::Religious },
    HolidayEntry { year: 2026, month: 10, day: 29, name: "Karva Chauth", category: HolidayCategory::Religious },
    HolidayEntry { year: 2026, month: 11, day: 6, name: "Dhanteras", category: HolidayCategory::Religious },
    HolidayEntry { year: 2026, month: 11, day: 8, name: "Diwali (Deepavali)", category: HolidayCategory::Religious },
    HolidayEntry { year: 2026, month: 11, day: 10, name: "Govardhan Puja", category: HolidayCategory::Religious },
    HolidayEntry { year: 2026, month: 11, day: 11, name: "Bhai Dooj", category: HolidayCategory::Religious },
    HolidayEntry { year: 2026, month: 11, day: 15, name: "Chhath Puja", category: HolidayCategory::Religious },
    HolidayEntry { year: 2026, month: 11, day: 24, name: "Guru Nanak Jayanti", category: HolidayCategory::Religious },
    HolidayEntry { year: 2026, month: 12, day: 25, name: "Christmas Day", category: HolidayCategory::Religious },

    // --- 2026 Regional ---
    HolidayEntry { year: 2026, month: 1, day: 1, name: "New Year's Day", category: HolidayCategory::Regional },
    HolidayEntry { year: 2026, month: 1, day: 13, name: "Lohri", category: HolidayCategory::Regional },
    HolidayEntry { year: 2026, month: 1, day: 14, name: "Pongal", category: HolidayCategory::Regional },
    HolidayEntry { year: 2026, month: 1, day: 15, name: "Magh Bihu", category: HolidayCategory::Regional },
    HolidayEntry { year: 2026, month: 1, day: 15, name: "Thiruvalluvar Day", category: HolidayCategory::Regional },
    HolidayEntry { year: 2026, month: 1, day: 23, name: "Netaji Subhas Chandra Bose Jayanti", category: HolidayCategory::Regional },
    HolidayEntry { year: 2026, month: 2, day: 19, name: "Chhatrapati Shivaji Maharaj Jayanti", category: HolidayCategory::Regional },
    HolidayEntry { year: 2026, month: 3, day: 19, name: "Ugadi / Gudi Padwa", category: HolidayCategory::Regional },
    HolidayEntry { year: 2026, month: 3, day: 20, name: "Cheti Chand", category: HolidayCategory::Regional },
    HolidayEntry { year: 2026, month: 4, day: 14, name: "Baisakhi / Puthandu", category: HolidayCategory::Regional },
    HolidayEntry { year: 2026, month: 4, day: 14, name: "Ambedkar Jayanti", category: HolidayCategory::Regional },
    HolidayEntry { year: 2026, month: 4, day: 14, name: "Vishu", category: HolidayCategory::Regional },
    HolidayEntry { year: 2026, month: 4, day: 15, name: "Pohela Boishakh / Bohag Bihu", category: HolidayCategory::Regional },
    HolidayEntry { year: 2026, month: 5, day: 1, name: "Maharashtra / Labour Day", category: HolidayCategory::Regional },
    HolidayEntry { year: 2026, month: 5, day: 9, name: "Rabindranath Tagore Jayanti", category: HolidayCategory::Regional },
    HolidayEntry { year: 2026, month: 8, day: 16, name: "Parsi New Year (Navroz)", category: HolidayCategory::Regional },
    HolidayEntry { year: 2026, month: 8, day: 26, name: "Thiruvonam (Onam)", category: HolidayCategory::Regional },
    HolidayEntry { year: 2026, month: 9, day: 17, name: "Vishwakarma Puja", category: HolidayCategory::Regional },
    HolidayEntry { year: 2026, month: 10, day: 17, name: "Kati Bihu", category: HolidayCategory::Regional },
    HolidayEntry { year: 2026, month: 10, day: 20, name: "Durga Puja (Dashami)", category: HolidayCategory::Regional },
    HolidayEntry { year: 2026, month: 10, day: 25, name: "Maharishi Valmiki Jayanti", category: HolidayCategory::Regional },
    HolidayEntry { year: 2026, month: 11, day: 1, name: "Karnataka Rajyotsava", category: HolidayCategory::Regional },
    HolidayEntry { year: 2026, month: 11, day: 14, name: "Children's Day", category: HolidayCategory::Regional },
    HolidayEntry { year: 2026, month: 12, day: 24, name: "Christmas Eve", category: HolidayCategory::Regional },
    HolidayEntry { year: 2026, month: 12, day: 31, name: "New Year's Eve", category: HolidayCategory::Regional },

    // --- 2027 National ---
    HolidayEntry { year: 2027, month: 1, day: 26, name: "Republic Day", category: HolidayCategory::National },
    HolidayEntry { year: 2027, month: 8, day: 15, name: "Independence Day", category: HolidayCategory::National },
    HolidayEntry { year: 2027, month: 10, day: 2, name: "Gandhi Jayanti", category: HolidayCategory::National },

    // --- 2027 Religious ---
    HolidayEntry { year: 2027, month: 1, day: 14, name: "Makar Sankranti", category: HolidayCategory::Religious },
    HolidayEntry { year: 2027, month: 2, day: 11, name: "Vasant Panchami", category: HolidayCategory::Religious },
    HolidayEntry { year: 2027, month: 3, day: 6, name: "Maha Shivaratri", category: HolidayCategory::Religious },
    HolidayEntry { year: 2027, month: 3, day: 10, name: "Id-ul-Fitr (Eid)", category: HolidayCategory::Religious },
    HolidayEntry { year: 2027, month: 3, day: 21, name: "Holika Dahan", category: HolidayCategory::Religious },
    HolidayEntry { year: 2027, month: 3, day: 22, name: "Holi", category: HolidayCategory::Religious },
    HolidayEntry { year: 2027, month: 3, day: 26, name: "Good Friday", category: HolidayCategory::Religious },
    HolidayEntry { year: 2027, month: 3, day: 28, name: "Easter Sunday", category: HolidayCategory::Religious },
    HolidayEntry { year: 2027, month: 4, day: 15, name: "Ram Navami", category: HolidayCategory::Religious },
    HolidayEntry { year: 2027, month: 4, day: 18, name: "Mahavir Jayanti", category: HolidayCategory::Religious },
    HolidayEntry { year: 2027, month: 5, day: 17, name: "Bakrid / Eid-ul-Adha", category: HolidayCategory::Religious },
    HolidayEntry { year: 2027, month: 5, day: 20, name: "Buddha Purnima", category: HolidayCategory::Religious },
    HolidayEntry { year: 2027, month: 6, day: 16, name: "Muharram (Ashura)", category: HolidayCategory::Religious },
    HolidayEntry { year: 2027, month: 7, day: 5, name: "Rath Yatra", category: HolidayCategory::Religious },
    HolidayEntry { year: 2027, month: 7, day: 18, name: "Guru Purnima", category: HolidayCategory::Religious },
    HolidayEntry { year: 2027, month: 8, day: 15, name: "Milad-un-Nabi", category: HolidayCategory::Religious },
    HolidayEntry { year: 2027, month: 8, day: 17, name: "Raksha Bandhan", category: HolidayCategory::Religious },
    HolidayEntry { year: 2027, month: 8, day: 25, name: "Janmashtami", category: HolidayCategory::Religious },
    HolidayEntry { year: 2027, month: 9, day: 4, name: "Ganesh Chaturthi", category: HolidayCategory::Religious },
    HolidayEntry { year: 2027, month: 9, day: 30, name: "Sharad Navratri Begins", category: HolidayCategory::Religious },
    HolidayEntry { year: 2027, month: 10, day: 8, name: "Maha Ashtami", category: HolidayCategory::Religious },
    HolidayEntry { year: 2027, month: 10, day: 9, name: "Dussehra (Vijayadashami)", category: HolidayCategory::Religious },
    HolidayEntry { year: 2027, month: 10, day: 18, name: "Karva Chauth", category: HolidayCategory::Religious },
    HolidayEntry { year: 2027, month: 10, day: 27, name: "Dhanteras", category: HolidayCategory::Religious },
    HolidayEntry { year: 2027, month: 10, day: 29, name: "Diwali (Deepavali)", category: HolidayCategory::Religious },
    HolidayEntry { year: 2027, month: 10, day: 30, name: "Govardhan Puja", category: HolidayCategory::Religious },
    HolidayEntry { year: 2027, month: 10, day: 31, name: "Bhai Dooj", category: HolidayCategory::Religious },
    HolidayEntry { year: 2027, month: 11, day: 4, name: "Chhath Puja", category: HolidayCategory::Religious },
    HolidayEntry { year: 2027, month: 11, day: 14, name: "Guru Nanak Jayanti", category: HolidayCategory::Religious },
    HolidayEntry { year: 2027, month: 12, day: 25, name: "Christmas Day", category: HolidayCategory::Religious },

    // --- 2027 Regional ---
    HolidayEntry { year: 2027, month: 1, day: 1, name: "New Year's Day", category: HolidayCategory::Regional },
    HolidayEntry { year: 2027, month: 1, day: 13, name: "Lohri", category: HolidayCategory::Regional },
    HolidayEntry { year: 2027, month: 1, day: 15, name: "Pongal", category: HolidayCategory::Regional },
    HolidayEntry { year: 2027, month: 1, day: 15, name: "Magh Bihu", category: HolidayCategory::Regional },
    HolidayEntry { year: 2027, month: 1, day: 16, name: "Thiruvalluvar Day", category: HolidayCategory::Regional },
    HolidayEntry { year: 2027, month: 1, day: 23, name: "Netaji Subhas Chandra Bose Jayanti", category: HolidayCategory::Regional },
    HolidayEntry { year: 2027, month: 2, day: 19, name: "Chhatrapati Shivaji Maharaj Jayanti", category: HolidayCategory::Regional },
    HolidayEntry { year: 2027, month: 4, day: 7, name: "Ugadi / Gudi Padwa", category: HolidayCategory::Regional },
    HolidayEntry { year: 2027, month: 4, day: 8, name: "Cheti Chand", category: HolidayCategory::Regional },
    HolidayEntry { year: 2027, month: 4, day: 14, name: "Baisakhi / Puthandu", category: HolidayCategory::Regional },
    HolidayEntry { year: 2027, month: 4, day: 14, name: "Ambedkar Jayanti", category: HolidayCategory::Regional },
    HolidayEntry { year: 2027, month: 4, day: 15, name: "Pohela Boishakh / Bohag Bihu", category: HolidayCategory::Regional },
    HolidayEntry { year: 2027, month: 4, day: 15, name: "Vishu", category: HolidayCategory::Regional },
    HolidayEntry { year: 2027, month: 5, day: 1, name: "Maharashtra / Labour Day", category: HolidayCategory::Regional },
    HolidayEntry { year: 2027, month: 5, day: 9, name: "Rabindranath Tagore Jayanti", category: HolidayCategory::Regional },
    HolidayEntry { year: 2027, month: 8, day: 16, name: "Parsi New Year (Navroz)", category: HolidayCategory::Regional },
    HolidayEntry { year: 2027, month: 9, day: 12, name: "Thiruvonam (Onam)", category: HolidayCategory::Regional },
    HolidayEntry { year: 2027, month: 9, day: 17, name: "Vishwakarma Puja", category: HolidayCategory::Regional },
    HolidayEntry { year: 2027, month: 10, day: 9, name: "Durga Puja (Dashami)", category: HolidayCategory::Regional },
    HolidayEntry { year: 2027, month: 10, day: 15, name: "Maharishi Valmiki Jayanti", category: HolidayCategory::Regional },
    HolidayEntry { year: 2027, month: 10, day: 18, name: "Kati Bihu", category: HolidayCategory::Regional },
    HolidayEntry { year: 2027, month: 11, day: 1, name: "Karnataka Rajyotsava", category: HolidayCategory::Regional },
    HolidayEntry { year: 2027, month: 11, day: 14, name: "Children's Day", category: HolidayCategory::Regional },
    HolidayEntry { year: 2027, month: 12, day: 24, name: "Christmas Eve", category: HolidayCategory::Regional },
    HolidayEntry { year: 2027, month: 12, day: 31, name: "New Year's Eve", category: HolidayCategory::Regional },
];

pub fn holidays_for_date(year: i32, month: u8, day: u8) -> impl Iterator<Item = &'static HolidayEntry> {
    HOLIDAYS_2026_2027
        .iter()
        .filter(move |h| h.year == year && h.month == month && h.day == day)
}
