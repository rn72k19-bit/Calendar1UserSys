package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

private val Context.calendarDataStore: DataStore<Preferences> by preferencesDataStore(name = "calendar_prefs")

class SettingsStore(private val context: Context) {

    private object Keys {
        val FONT_OPTION = stringPreferencesKey("font_option")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val BACKGROUND_MODE = stringPreferencesKey("background_mode")
        val CUSTOM_IMAGE_PATH = stringPreferencesKey("custom_image_path")
        val FROST_INTENSITY = floatPreferencesKey("frost_intensity")
    }

    val preferences: Flow<UserPreferences> = context.calendarDataStore.data.map { prefs ->
        val font = prefs[Keys.FONT_OPTION]?.let {
            runCatching { FontOption.valueOf(it) }.getOrNull()
        } ?: FontOption.SYSTEM

        val theme = prefs[Keys.THEME_MODE]?.let {
            runCatching { ThemeMode.valueOf(it) }.getOrNull()
        } ?: ThemeMode.SYSTEM

        val bg = prefs[Keys.BACKGROUND_MODE]?.let {
            runCatching { BackgroundMode.valueOf(it) }.getOrNull()
        } ?: BackgroundMode.MATERIAL_YOU_FROSTED

        val path = prefs[Keys.CUSTOM_IMAGE_PATH]?.takeIf { File(it).exists() }
        val frost = (prefs[Keys.FROST_INTENSITY] ?: 0.72f).coerceIn(0.25f, 0.96f)

        UserPreferences(
            fontOption = font,
            themeMode = theme,
            backgroundMode = bg,
            customImagePath = path,
            frostIntensity = frost
        )
    }

    suspend fun setFontOption(option: FontOption) {
        context.calendarDataStore.edit { it[Keys.FONT_OPTION] = option.name }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.calendarDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setBackgroundMode(mode: BackgroundMode) {
        context.calendarDataStore.edit { it[Keys.BACKGROUND_MODE] = mode.name }
    }

    suspend fun setFrostIntensity(value: Float) {
        context.calendarDataStore.edit { it[Keys.FROST_INTENSITY] = value.coerceIn(0.25f, 0.96f) }
    }

    /**
     * Copies a permissionless Photo Picker image into app-private storage (downsampled to keep RAM low)
     * so it persists cleanly across reboots with zero storage permissions.
     */
    suspend fun saveCustomBackgroundImage(uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            } ?: error("Unable to open image stream")

            val maxDim = 1440
            var sampleSize = 1
            while (bounds.outWidth / sampleSize > maxDim || bounds.outHeight / sampleSize > maxDim) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val bitmap = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: error("Unable to decode image")

            val targetFile = File(context.filesDir, "custom_background_${System.currentTimeMillis()}.jpg")
            // Remove older copies to keep storage clean
            context.filesDir.listFiles { f ->
                f.name.startsWith("custom_background_") && f.name.endsWith(".jpg")
            }?.forEach { it.delete() }

            FileOutputStream(targetFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 88, out)
            }
            bitmap.recycle()

            context.calendarDataStore.edit { prefs ->
                prefs[Keys.CUSTOM_IMAGE_PATH] = targetFile.absolutePath
                prefs[Keys.BACKGROUND_MODE] = BackgroundMode.CUSTOM_IMAGE.name
            }
            targetFile.absolutePath
        }
    }

    suspend fun clearCustomBackgroundImage() = withContext(Dispatchers.IO) {
        context.filesDir.listFiles { f ->
            f.name.startsWith("custom_background_") && f.name.endsWith(".jpg")
        }?.forEach { it.delete() }

        context.calendarDataStore.edit { prefs ->
            prefs.remove(Keys.CUSTOM_IMAGE_PATH)
            prefs[Keys.BACKGROUND_MODE] = BackgroundMode.MATERIAL_YOU_FROSTED.name
        }
    }
}
