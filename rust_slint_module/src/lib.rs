mod calendar;
mod holidays;
mod settings;

use calendar::{date_from_unix_days, day_of_week_sunday_first, days_in_month, is_weekend, month_name};
use holidays::{holidays_for_date, HolidayCategory};
use slint::{Color, ModelRc, SharedString, VecModel};
use std::rc::Rc;
use std::time::{SystemTime, UNIX_EPOCH};

slint::include_modules!();

fn build_month_cells(year: i32, month: u8, today: calendar::Date) -> ModelRc<DayCell> {
    let offset = day_of_week_sunday_first(year, month, 1) as i32;
    let current_days = days_in_month(year, month) as i32;
    let (prev_y, prev_m) = calendar::shift_month(year, month, -1);
    let prev_days = days_in_month(prev_y, prev_m) as i32;
    let (next_y, next_m) = calendar::shift_month(year, month, 1);

    let mut cells = Vec::with_capacity(42);
    for idx in 0..42 {
        let col = (idx % 7) as u8;
        let rel = idx - offset + 1;
        let (cell_y, cell_m, cell_d, in_month) = if rel < 1 {
            (prev_y, prev_m, (prev_days + rel) as u8, false)
        } else if rel > current_days {
            (next_y, next_m, (rel - current_days) as u8, false)
        } else {
            (year, month, rel as u8, true)
        };

        let mut has_nat = false;
        let mut has_rel = false;
        let mut has_reg = false;
        for h in holidays_for_date(cell_y, cell_m, cell_d) {
            match h.category {
                HolidayCategory::National => has_nat = true,
                HolidayCategory::Religious => has_rel = true,
                HolidayCategory::Regional => has_reg = true,
            }
        }

        cells.push(DayCell {
            day: cell_d,
            year: cell_y,
            month: cell_m as i32,
            in_month,
            is_today: cell_y == today.year && cell_m == today.month && cell_d == today.day,
            is_weekend: is_weekend(col),
            has_national: has_nat,
            has_religious: has_rel,
            has_regional: has_reg,
        });
    }
    ModelRc::from(Rc::new(VecModel::from(cells)))
}

#[no_mangle]
pub fn android_main(app: slint::android::AndroidApp) {
    slint::android::init(app).expect("Failed to initialize Slint Android backend");

    let epoch_days = SystemTime::now()
        .duration_since(UNIX_EPOCH)
        .map(|d| (d.as_secs() / 86_400) as i64)
        .unwrap_or(0);
    let today = date_from_unix_days(epoch_days);

    let window = CalendarWindow::new().expect("Failed to create CalendarWindow");
    window.set_current_year(today.year);
    window.set_current_month(today.month as i32);
    window.set_header_title(SharedString::from(format!("{} {}", month_name(today.month), today.year)));
    window.set_days(build_month_cells(today.year, today.month, today));

    // Default Material You tonal fallback (updated at runtime via JNI bridge from Android system colors)
    window.set_primary_color(Color::from_rgb_u8(0x1F, 0x5D, 0x78));
    window.set_secondary_color(Color::from_rgb_u8(0x4D, 0x61, 0x6C));
    window.set_tertiary_color(Color::from_rgb_u8(0x5D, 0x5B, 0x7D));
    window.set_weekend_red(Color::from_rgb_u8(0xD9, 0x1F, 0x26));

    let w_weak = window.as_weak();
    window.on_shift_month(move |delta| {
        if let Some(w) = w_weak.upgrade() {
            let (ny, nm) = calendar::shift_month(w.get_current_year(), w.get_current_month() as u8, delta);
            w.set_current_year(ny);
            w.set_current_month(nm as i32);
            w.set_header_title(SharedString::from(format!("{} {}", month_name(nm), ny)));
            w.set_days(build_month_cells(ny, nm, today));
        }
    });

    let w_weak2 = window.as_weak();
    window.on_select_day(move |y, m, d| {
        if let Some(w) = w_weak2.upgrade() {
            let names: Vec<HolidayChip> = holidays_for_date(y, m as u8, d as u8)
                .map(|h| HolidayChip {
                    name: SharedString::from(h.name),
                    category: SharedString::from(h.category.label()),
                    kind: h.category as i32,
                })
                .collect();
            w.set_selected_title(SharedString::from(format!("{} {} {}", d, month_name(m as u8), y)));
            w.set_selected_holidays(ModelRc::from(Rc::new(VecModel::from(names))));
            w.set_sheet_open(true);
        }
    });

    window.run().expect("Calendar UI event loop failed");
}
