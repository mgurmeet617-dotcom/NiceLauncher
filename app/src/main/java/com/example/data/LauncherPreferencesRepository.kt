package com.example.data

import android.app.WallpaperManager
import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.R
import com.example.model.AccentTheme
import com.example.model.AppFolder
import com.example.model.GlassThemeMode
import com.example.model.IconShapeStyle
import com.example.model.IconSizeOption
import com.example.model.IconStylePreset
import com.example.model.LauncherLanguage
import com.example.model.LauncherSettings
import com.example.model.ShutterBarColor
import com.example.model.WallpaperPreset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

private val Context.vayuDataStore: DataStore<Preferences> by preferencesDataStore(name = "vayu_launcher_prefs")

class LauncherPreferencesRepository(private val context: Context) {

    private object Keys {
        val GRID_COLUMNS = intPreferencesKey("grid_columns")
        val ICON_SHAPE = stringPreferencesKey("icon_shape")
        val ICON_STYLE = stringPreferencesKey("icon_style")
        val ICON_SIZE = stringPreferencesKey("icon_size")
        val SHOW_LABELS = booleanPreferencesKey("show_labels")
        val USE_24H_CLOCK = booleanPreferencesKey("use_24h_clock")
        val SHOW_QUICK_CONTROLS = booleanPreferencesKey("show_quick_controls")
        val DRAWER_GRID_MODE = booleanPreferencesKey("drawer_grid_mode")
        val WALLPAPER_PRESET = stringPreferencesKey("wallpaper_preset")
        val CUSTOM_WALLPAPER_PATH = stringPreferencesKey("custom_wallpaper_path")
        val WALLPAPER_DIMMING = floatPreferencesKey("wallpaper_dimming")
        val ACCENT_THEME = stringPreferencesKey("accent_theme")
        val GLASS_THEME_MODE = stringPreferencesKey("glass_theme_mode")
        val SHUTTER_BAR_COLOR = stringPreferencesKey("shutter_bar_color")
        val SHUTTER_BAR_OPACITY = floatPreferencesKey("shutter_bar_opacity")
        val APPLY_COLOR_TO_DOCK = booleanPreferencesKey("apply_color_to_dock")
        val LANGUAGE = stringPreferencesKey("language")
        val PINNED_HOME = stringPreferencesKey("pinned_home_json")
        val DOCK_APPS = stringPreferencesKey("dock_apps_json")
        val HIDDEN_APPS = stringPreferencesKey("hidden_apps_json")
        val RECENT_APPS = stringPreferencesKey("recent_apps_json")
        val FOLDERS = stringPreferencesKey("folders_json")
        val HAS_SEEDED = booleanPreferencesKey("has_seeded_defaults")
    }

    private fun readSettings(prefs: Preferences): LauncherSettings = LauncherSettings(
        gridColumns = (prefs[Keys.GRID_COLUMNS] ?: 4).coerceIn(4, 5),
        iconShape = enumOrDefault(prefs[Keys.ICON_SHAPE], IconShapeStyle.SQUIRCLE),
        iconStyle = enumOrDefault(prefs[Keys.ICON_STYLE], IconStylePreset.GLASS_FROST),
        iconSize = enumOrDefault(prefs[Keys.ICON_SIZE], IconSizeOption.STANDARD),
        showAppLabels = prefs[Keys.SHOW_LABELS] ?: true,
        use24HourClock = prefs[Keys.USE_24H_CLOCK] ?: false,
        showQuickControls = prefs[Keys.SHOW_QUICK_CONTROLS] ?: true,
        drawerGridMode = prefs[Keys.DRAWER_GRID_MODE] ?: true,
        wallpaperPreset = enumOrDefault(prefs[Keys.WALLPAPER_PRESET], WallpaperPreset.AURORA),
        customWallpaperPath = prefs[Keys.CUSTOM_WALLPAPER_PATH] ?: "",
        wallpaperDimming = (prefs[Keys.WALLPAPER_DIMMING] ?: 0.28f).coerceIn(0f, 0.7f),
        accentTheme = enumOrDefault(prefs[Keys.ACCENT_THEME], AccentTheme.CYAN),
        glassThemeMode = enumOrDefault(prefs[Keys.GLASS_THEME_MODE], GlassThemeMode.DARK),
        shutterBarColor = enumOrDefault(prefs[Keys.SHUTTER_BAR_COLOR], ShutterBarColor.MIDNIGHT),
        shutterBarOpacity = (prefs[Keys.SHUTTER_BAR_OPACITY] ?: 0.88f).coerceIn(0.45f, 1f),
        applyColorToDock = prefs[Keys.APPLY_COLOR_TO_DOCK] ?: true,
        language = enumOrDefault(prefs[Keys.LANGUAGE], LauncherLanguage.ENGLISH),
        pinnedHomeKeys = parseStringList(prefs[Keys.PINNED_HOME]),
        dockKeys = parseStringList(prefs[Keys.DOCK_APPS]),
        hiddenKeys = parseStringList(prefs[Keys.HIDDEN_APPS]).toSet(),
        recentKeys = parseStringList(prefs[Keys.RECENT_APPS]),
        folders = parseFolders(prefs[Keys.FOLDERS]),
        hasSeededDefaults = prefs[Keys.HAS_SEEDED] ?: false
    )

    val settingsFlow: Flow<LauncherSettings> = context.vayuDataStore.data.map(::readSettings)

    suspend fun updateSettings(transform: (LauncherSettings) -> LauncherSettings) {
        context.vayuDataStore.edit { prefs ->
            val current = readSettings(prefs)
            val updated = transform(current)
            prefs[Keys.GRID_COLUMNS] = updated.gridColumns
            prefs[Keys.ICON_SHAPE] = updated.iconShape.name
            prefs[Keys.ICON_STYLE] = updated.iconStyle.name
            prefs[Keys.ICON_SIZE] = updated.iconSize.name
            prefs[Keys.SHOW_LABELS] = updated.showAppLabels
            prefs[Keys.USE_24H_CLOCK] = updated.use24HourClock
            prefs[Keys.SHOW_QUICK_CONTROLS] = updated.showQuickControls
            prefs[Keys.DRAWER_GRID_MODE] = updated.drawerGridMode
            prefs[Keys.WALLPAPER_PRESET] = updated.wallpaperPreset.name
            prefs[Keys.CUSTOM_WALLPAPER_PATH] = updated.customWallpaperPath
            prefs[Keys.WALLPAPER_DIMMING] = updated.wallpaperDimming
            prefs[Keys.ACCENT_THEME] = updated.accentTheme.name
            prefs[Keys.GLASS_THEME_MODE] = updated.glassThemeMode.name
            prefs[Keys.SHUTTER_BAR_COLOR] = updated.shutterBarColor.name
            prefs[Keys.SHUTTER_BAR_OPACITY] = updated.shutterBarOpacity
            prefs[Keys.APPLY_COLOR_TO_DOCK] = updated.applyColorToDock
            prefs[Keys.LANGUAGE] = updated.language.name
            prefs[Keys.PINNED_HOME] = serializeStringList(updated.pinnedHomeKeys)
            prefs[Keys.DOCK_APPS] = serializeStringList(updated.dockKeys)
            prefs[Keys.HIDDEN_APPS] = serializeStringList(updated.hiddenKeys.toList())
            prefs[Keys.RECENT_APPS] = serializeStringList(updated.recentKeys)
            prefs[Keys.FOLDERS] = serializeFolders(updated.folders)
            prefs[Keys.HAS_SEEDED] = updated.hasSeededDefaults
        }
    }

    suspend fun saveCustomWallpaperFromUri(uri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            val outFile = File(context.filesDir, "vayu_custom_wallpaper.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(outFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext null
            outFile.absolutePath
        } catch (_: Exception) {
            null
        }
    }

    suspend fun applySystemWallpaper(preset: WallpaperPreset, customPath: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val wm = WallpaperManager.getInstance(context)
            val bitmap = when (preset) {
                WallpaperPreset.AURORA -> BitmapFactory.decodeResource(context.resources, R.drawable.img_wall_aurora_1797248968384)
                WallpaperPreset.DUNES -> BitmapFactory.decodeResource(context.resources, R.drawable.img_wall_dunes_clean_1797248985737)
                WallpaperPreset.PRISM -> BitmapFactory.decodeResource(context.resources, R.drawable.img_wall_prism_1797248968051)
                WallpaperPreset.CUSTOM -> {
                    val file = File(customPath)
                    if (file.exists()) BitmapFactory.decodeFile(file.absolutePath) else null
                }
            }
            if (bitmap != null) {
                wm.setBitmap(bitmap)
                true
            } else {
                false
            }
        } catch (_: Exception) {
            false
        }
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(value: String?, default: T): T {
        if (value.isNullOrBlank()) return default
        return runCatching { enumValueOf<T>(value) }.getOrDefault(default)
    }

    private fun parseStringList(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val array = JSONArray(raw)
            List(array.length()) { index -> array.optString(index) }.filter { it.isNotBlank() }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun serializeStringList(items: List<String>): String {
        val array = JSONArray()
        items.forEach { array.put(it) }
        return array.toString()
    }

    private fun parseFolders(raw: String?): List<AppFolder> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val array = JSONArray(raw)
            val list = mutableListOf<AppFolder>()
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val id = obj.optString("id")
                val name = obj.optString("name")
                val appsJson = obj.optJSONArray("apps")
                val appKeys = if (appsJson != null) {
                    List(appsJson.length()) { idx -> appsJson.optString(idx) }.filter { it.isNotBlank() }
                } else emptyList()
                if (id.isNotBlank() && name.isNotBlank()) {
                    list.add(AppFolder(id = id, name = name, appKeys = appKeys))
                }
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun serializeFolders(folders: List<AppFolder>): String {
        val array = JSONArray()
        for (folder in folders) {
            val obj = JSONObject().apply {
                put("id", folder.id)
                put("name", folder.name)
                val appsArr = JSONArray()
                folder.appKeys.forEach { appsArr.put(it) }
                put("apps", appsArr)
            }
            array.put(obj)
        }
        return array.toString()
    }
}
