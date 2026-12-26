package com.example.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.BrowserSettings
import com.example.data.model.CursorAutoHide
import com.example.data.model.CursorColorPreset
import com.example.data.model.CursorSize
import com.example.data.model.SearchEngine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.lumenSettingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "lumen_tv_settings",
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val CursorSpeed = floatPreferencesKey("cursor_speed")
        val CursorSizeKey = stringPreferencesKey("cursor_size")
        val CursorColorKey = stringPreferencesKey("cursor_color")
        val CursorAutoHideKey = stringPreferencesKey("cursor_auto_hide")
        val SearchEngineKey = stringPreferencesKey("search_engine")
        val DesktopModeDefault = booleanPreferencesKey("desktop_mode_default")
        val JavaScriptEnabled = booleanPreferencesKey("js_enabled")
        val TvSafeAreaEnabled = booleanPreferencesKey("tv_safe_area_enabled")
    }

    val settingsFlow: Flow<BrowserSettings> = context.lumenSettingsDataStore.data.map { prefs ->
        BrowserSettings(
            cursorSpeed = (prefs[Keys.CursorSpeed] ?: 1.0f).coerceIn(0.5f, 2.0f),
            cursorSize = prefs[Keys.CursorSizeKey]
                ?.let { name -> CursorSize.entries.firstOrNull { it.name == name } }
                ?: CursorSize.MEDIUM,
            cursorColor = prefs[Keys.CursorColorKey]
                ?.let { name -> CursorColorPreset.entries.firstOrNull { it.name == name } }
                ?: CursorColorPreset.CYAN,
            cursorAutoHide = prefs[Keys.CursorAutoHideKey]
                ?.let { name -> CursorAutoHide.entries.firstOrNull { it.name == name } }
                ?: CursorAutoHide.FIVE_SEC,
            searchEngine = prefs[Keys.SearchEngineKey]
                ?.let { name -> SearchEngine.entries.firstOrNull { it.name == name } }
                ?: SearchEngine.GOOGLE,
            desktopModeDefault = prefs[Keys.DesktopModeDefault] ?: true,
            javaScriptEnabled = prefs[Keys.JavaScriptEnabled] ?: true,
            tvSafeAreaEnabled = prefs[Keys.TvSafeAreaEnabled] ?: false,
        )
    }

    suspend fun setCursorSpeed(speed: Float) {
        context.lumenSettingsDataStore.edit { it[Keys.CursorSpeed] = speed.coerceIn(0.5f, 2.0f) }
    }

    suspend fun setCursorSize(size: CursorSize) {
        context.lumenSettingsDataStore.edit { it[Keys.CursorSizeKey] = size.name }
    }

    suspend fun setCursorColor(color: CursorColorPreset) {
        context.lumenSettingsDataStore.edit { it[Keys.CursorColorKey] = color.name }
    }

    suspend fun setCursorAutoHide(autoHide: CursorAutoHide) {
        context.lumenSettingsDataStore.edit { it[Keys.CursorAutoHideKey] = autoHide.name }
    }

    suspend fun setSearchEngine(engine: SearchEngine) {
        context.lumenSettingsDataStore.edit { it[Keys.SearchEngineKey] = engine.name }
    }

    suspend fun setDesktopModeDefault(enabled: Boolean) {
        context.lumenSettingsDataStore.edit { it[Keys.DesktopModeDefault] = enabled }
    }

    suspend fun setJavaScriptEnabled(enabled: Boolean) {
        context.lumenSettingsDataStore.edit { it[Keys.JavaScriptEnabled] = enabled }
    }

    suspend fun setTvSafeAreaEnabled(enabled: Boolean) {
        context.lumenSettingsDataStore.edit { it[Keys.TvSafeAreaEnabled] = enabled }
    }
}
