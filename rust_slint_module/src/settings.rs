use serde::{Deserialize, Serialize};
use std::fs;
use std::path::Path;

#[derive(Copy, Clone, Debug, Serialize, Deserialize, Eq, PartialEq)]
pub enum FontChoice {
    SystemDefault,
    Roboto,
    RealmeSans,
}

#[derive(Copy, Clone, Debug, Serialize, Deserialize, Eq, PartialEq)]
pub enum ThemeChoice {
    SystemDefault,
    Light,
    Dark,
}

#[derive(Copy, Clone, Debug, Serialize, Deserialize, Eq, PartialEq)]
pub enum BackdropChoice {
    MaterialYouFrosted,
    LiveWallpaperBlur,
    CustomImage,
}

#[derive(Clone, Debug, Serialize, Deserialize)]
pub struct AppSettings {
    pub font: FontChoice,
    pub theme: ThemeChoice,
    pub backdrop: BackdropChoice,
    pub custom_image_path: Option<String>,
    pub frost_intensity: f32,
}

impl Default for AppSettings {
    fn default() -> Self {
        Self {
            font: FontChoice::SystemDefault,
            theme: ThemeChoice::SystemDefault,
            backdrop: BackdropChoice::MaterialYouFrosted,
            custom_image_path: None,
            frost_intensity: 0.72,
        }
    }
}

impl AppSettings {
    pub fn load(path: &Path) -> Self {
        fs::read_to_string(path)
            .ok()
            .and_then(|s| serde_json::from_str(&s).ok())
            .unwrap_or_default()
    }

    pub fn save(&self, path: &Path) {
        if let Ok(json) = serde_json::to_string(self) {
            let _ = fs::write(path, json);
        }
    }
}
