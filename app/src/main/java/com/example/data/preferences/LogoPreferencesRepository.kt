package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.LogoCorner
import com.example.data.model.LogoSettings
import com.example.data.model.LogoStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.logoDataStore: DataStore<Preferences> by preferencesDataStore(name = "bin_kamel_logo_prefs")

class LogoPreferencesRepository(private val context: Context) {

    private object Keys {
        val AUTO_MERGE = booleanPreferencesKey("auto_merge_on_download")
        val STYLE = stringPreferencesKey("logo_style")
        val CORNER = stringPreferencesKey("logo_corner")
        val OPACITY = floatPreferencesKey("logo_opacity")
        val SCALE = floatPreferencesKey("logo_scale")
        val SHOW_TAGLINE = booleanPreferencesKey("show_tagline")
    }

    val logoSettingsFlow: Flow<LogoSettings> = context.logoDataStore.data.map { prefs ->
        val styleName = prefs[Keys.STYLE] ?: LogoStyle.LUXURY_GOLD.name
        val cornerName = prefs[Keys.CORNER] ?: LogoCorner.TOP_RIGHT.name
        LogoSettings(
            autoMergeOnDownload = prefs[Keys.AUTO_MERGE] ?: true,
            style = runCatching { LogoStyle.valueOf(styleName) }.getOrDefault(LogoStyle.LUXURY_GOLD),
            corner = runCatching { LogoCorner.valueOf(cornerName) }.getOrDefault(LogoCorner.TOP_RIGHT),
            opacity = (prefs[Keys.OPACITY] ?: 0.90f).coerceIn(0.2f, 1.0f),
            scale = (prefs[Keys.SCALE] ?: 0.24f).coerceIn(0.14f, 0.42f),
            showTagline = prefs[Keys.SHOW_TAGLINE] ?: true
        )
    }

    suspend fun updateSettings(transform: (LogoSettings) -> LogoSettings) {
        context.logoDataStore.edit { prefs ->
            val current = LogoSettings(
                autoMergeOnDownload = prefs[Keys.AUTO_MERGE] ?: true,
                style = runCatching {
                    LogoStyle.valueOf(prefs[Keys.STYLE] ?: LogoStyle.LUXURY_GOLD.name)
                }.getOrDefault(LogoStyle.LUXURY_GOLD),
                corner = runCatching {
                    LogoCorner.valueOf(prefs[Keys.CORNER] ?: LogoCorner.TOP_RIGHT.name)
                }.getOrDefault(LogoCorner.TOP_RIGHT),
                opacity = prefs[Keys.OPACITY] ?: 0.90f,
                scale = prefs[Keys.SCALE] ?: 0.24f,
                showTagline = prefs[Keys.SHOW_TAGLINE] ?: true
            )
            val updated = transform(current)
            prefs[Keys.AUTO_MERGE] = updated.autoMergeOnDownload
            prefs[Keys.STYLE] = updated.style.name
            prefs[Keys.CORNER] = updated.corner.name
            prefs[Keys.OPACITY] = updated.opacity
            prefs[Keys.SCALE] = updated.scale
            prefs[Keys.SHOW_TAGLINE] = updated.showTagline
        }
    }
}
