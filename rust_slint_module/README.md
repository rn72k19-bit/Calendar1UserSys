# Exportable Rust + Slint Android Module

This directory mirrors the live Kotlin/Jetpack Compose calendar engine as a standalone, zero-allocation **Rust + Slint** Android library ready to compile locally with `cargo-apk` and the Android NDK.

## Prerequisites
- Rust toolchain (`rustup`)
- Android SDK (API 31–35) & Android NDK r26+
- `cargo-apk`

## Build Commands

```bash
# 1. Install Android ARM64 target
rustup target add aarch64-linux-android

# 2. Install cargo-apk
cargo install cargo-apk

# 3. Export environment variables (point to your local SDK & NDK)
export ANDROID_HOME="$HOME/Android/Sdk"
export ANDROID_NDK_ROOT="$ANDROID_HOME/ndk/<your-ndk-version>"

# 4. Build debug APK
cd rust_slint_module
cargo apk build

# 5. Build optimized release APK
cargo apk build --release
```

For the live Android project in the repository root, run:

```bash
./gradlew assembleDebug
```
