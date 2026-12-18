package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDiscoveryRepository
import com.example.data.LauncherPreferencesRepository
import com.example.model.AccentTheme
import com.example.model.ActiveOverlay
import com.example.model.AppCategory
import com.example.model.AppEntry
import com.example.model.AppFolder
import com.example.model.GlassThemeMode
import com.example.model.IconShapeStyle
import com.example.model.IconSizeOption
import com.example.model.IconStylePreset
import com.example.model.LauncherLanguage
import com.example.model.LauncherSettings
import com.example.model.LauncherStrings
import com.example.model.ShutterBarColor
import com.example.model.WallpaperPreset
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

data class ClockSnapshot(
    val timeText: String = "",
    val amPmText: String = "",
    val dateText: String = "",
    val hourOfDay: Int = 9
)

data class BatterySnapshot(
    val percent: Int = 100,
    val isCharging: Boolean = false
)

data class LauncherUiState(
    val isLoadingApps: Boolean = true,
    val allApps: List<AppEntry> = emptyList(),
    val settings: LauncherSettings = LauncherSettings(),
    val clock: ClockSnapshot = ClockSnapshot(),
    val battery: BatterySnapshot = BatterySnapshot(),
    val isDefaultHome: Boolean = false,
    val isTorchOn: Boolean = false,
    val isShutterOpen: Boolean = false,
    val activeOverlay: ActiveOverlay = ActiveOverlay.NONE,
    val autoFocusDrawerSearch: Boolean = false,
    val searchQuery: String = "",
    val selectedCategory: AppCategory = AppCategory.ALL,
    val contextMenuApp: AppEntry? = null,
    val activeFolderId: String? = null,
    val showCreateFolderDialog: Boolean = false,
    val pendingFolderAppKey: String? = null,
    val showQuickCustomizeSheet: Boolean = false,
    val wallpaperVersion: Long = 0L
) {
    val strings: LauncherStrings get() = LauncherStrings.forLanguage(settings.language)

    val appMap: Map<String, AppEntry> get() = allApps.associateBy { it.componentKey }

    val visibleApps: List<AppEntry>
        get() = allApps.filter { it.componentKey !in settings.hiddenKeys }

    val hiddenApps: List<AppEntry>
        get() = allApps.filter { it.componentKey in settings.hiddenKeys }

    val dockApps: List<AppEntry>
        get() {
            val map = appMap
            return settings.dockKeys.mapNotNull { map[it] }.take(5)
        }

    val homePinnedApps: List<AppEntry>
        get() {
            val map = appMap
            return settings.pinnedHomeKeys.mapNotNull { key ->
                map[key]?.takeIf { key !in settings.hiddenKeys }
            }
        }

    val activeFolder: AppFolder?
        get() = settings.folders.firstOrNull { it.id == activeFolderId }

    val filteredDrawerApps: List<AppEntry>
        get() {
            val base = visibleApps
            val query = searchQuery.trim()
            if (query.isNotEmpty()) {
                val lower = query.lowercase()
                return base.filter {
                    it.label.lowercase().contains(lower) || it.packageName.lowercase().contains(lower)
                }
            }
            return when (selectedCategory) {
                AppCategory.ALL -> base
                AppCategory.RECENT -> {
                    val map = base.associateBy { it.componentKey }
                    val recents = settings.recentKeys.mapNotNull { map[it] }
                    if (recents.isNotEmpty()) recents else base.take(12)
                }
                else -> base.filter { it.category == selectedCategory }
            }
        }
}

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val appRepo = AppDiscoveryRepository(application)
    private val prefsRepo = LauncherPreferencesRepository(application)

    private val _uiState = MutableStateFlow(LauncherUiState())
    val uiState: StateFlow<LauncherUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private val installedAppsFlow = MutableStateFlow<List<AppEntry>>(emptyList())

    init {
        refreshInstalledApps()
        refreshDefaultHomeStatus()
        observeSettingsAndApps()
        startClockTicker()
    }

    private fun observeSettingsAndApps() {
        viewModelScope.launch {
            combine(prefsRepo.settingsFlow, installedAppsFlow) { settings, apps ->
                Pair(settings, apps)
            }.collect { (settings, apps) ->
                if (!settings.hasSeededDefaults && apps.isNotEmpty()) {
                    seedInitialHomeAndDock(apps)
                }
                _uiState.update { current ->
                    val updatedClock = buildClockSnapshot(settings.use24HourClock, settings.language)
                    current.copy(
                        settings = settings,
                        allApps = apps,
                        clock = updatedClock,
                        isLoadingApps = apps.isEmpty() && current.isLoadingApps
                    )
                }
            }
        }
    }

    private fun startClockTicker() {
        viewModelScope.launch {
            while (isActive) {
                val state = _uiState.value
                val snap = buildClockSnapshot(state.settings.use24HourClock, state.settings.language)
                _uiState.update { it.copy(clock = snap) }
                delay(15_000L)
            }
        }
    }

    private fun buildClockSnapshot(use24Hour: Boolean, language: LauncherLanguage): ClockSnapshot {
        val now = Date()
        val cal = Calendar.getInstance()
        val locale = if (language == LauncherLanguage.HINDI) Locale("hi", "IN") else Locale.getDefault()
        val timeFmt = if (use24Hour) {
            SimpleDateFormat("HH:mm", Locale.getDefault())
        } else {
            SimpleDateFormat("h:mm", Locale.getDefault())
        }
        val amPmFmt = SimpleDateFormat("a", Locale.getDefault())
        val dateFmt = SimpleDateFormat("EEE, d MMM", locale)
        return ClockSnapshot(
            timeText = timeFmt.format(now),
            amPmText = if (use24Hour) "" else amPmFmt.format(now).uppercase(),
            dateText = dateFmt.format(now),
            hourOfDay = cal.get(Calendar.HOUR_OF_DAY)
        )
    }

    private suspend fun seedInitialHomeAndDock(apps: List<AppEntry>) {
        val dockPriority = listOf(
            listOf("dialer", "phone", "telecom", "call"),
            listOf("messaging", "mms", "sms", "whatsapp"),
            listOf("chrome", "browser", "firefox", "opera", "brave"),
            listOf("camera"),
            listOf("settings")
        )
        val dockPicked = mutableListOf<String>()
        for (keywords in dockPriority) {
            val match = apps.firstOrNull { app ->
                app.componentKey !in dockPicked &&
                    keywords.any { kw ->
                        app.packageName.lowercase().contains(kw) || app.label.lowercase().contains(kw)
                    }
            }
            if (match != null) {
                dockPicked.add(match.componentKey)
            }
        }
        for (app in apps) {
            if (dockPicked.size >= 4) break
            if (app.componentKey !in dockPicked) {
                dockPicked.add(app.componentKey)
            }
        }

        val homePriority = listOf(
            "vending", "play", "photos", "gallery", "youtube", "gmail", "mail",
            "maps", "calendar", "clock", "deskclock", "contacts", "calculator", "files", "music", "notes"
        )
        val homePicked = mutableListOf<String>()
        for (kw in homePriority) {
            val match = apps.firstOrNull { app ->
                app.componentKey !in dockPicked &&
                    app.componentKey !in homePicked &&
                    (app.packageName.lowercase().contains(kw) || app.label.lowercase().contains(kw))
            }
            if (match != null && homePicked.size < 8) {
                homePicked.add(match.componentKey)
            }
        }
        for (app in apps) {
            if (homePicked.size >= 8) break
            if (app.componentKey !in dockPicked && app.componentKey !in homePicked) {
                homePicked.add(app.componentKey)
            }
        }

        val socialApps = apps.filter { it.category == AppCategory.SOCIAL }.take(4).map { it.componentKey }
        val initialFolders = if (socialApps.size >= 2) {
            listOf(AppFolder(id = UUID.randomUUID().toString(), name = "Social", appKeys = socialApps))
        } else {
            emptyList()
        }

        prefsRepo.updateSettings { s ->
            s.copy(
                dockKeys = dockPicked.take(5),
                pinnedHomeKeys = homePicked.filterNot { it in socialApps },
                folders = initialFolders,
                hasSeededDefaults = true
            )
        }
    }

    fun refreshInstalledApps() {
        viewModelScope.launch {
            val apps = appRepo.loadInstalledApps()
            installedAppsFlow.value = apps
            _uiState.update { it.copy(isLoadingApps = false, allApps = apps) }
        }
    }

    fun onPackagesChanged() {
        appRepo.clearIconCache()
        refreshInstalledApps()
    }

    fun refreshDefaultHomeStatus() {
        val isDefault = appRepo.isDefaultHomeLauncher()
        _uiState.update { it.copy(isDefaultHome = isDefault) }
    }

    fun updateBattery(percent: Int, isCharging: Boolean) {
        _uiState.update {
            it.copy(battery = BatterySnapshot(percent = percent.coerceIn(0, 100), isCharging = isCharging))
        }
    }

    suspend fun loadIcon(app: AppEntry): ImageBitmap? = appRepo.loadAppIcon(app)

    fun launchApp(app: AppEntry) {
        val launched = appRepo.launchApp(app)
        if (launched) {
            _uiState.update {
                it.copy(
                    activeOverlay = ActiveOverlay.NONE,
                    activeFolderId = null,
                    searchQuery = ""
                )
            }
            viewModelScope.launch {
                prefsRepo.updateSettings { s ->
                    val nextRecents = (listOf(app.componentKey) + s.recentKeys.filterNot { it == app.componentKey }).take(16)
                    s.copy(recentKeys = nextRecents)
                }
            }
        }
    }

    fun openShutter() {
        _uiState.update {
            it.copy(
                isShutterOpen = true,
                showQuickCustomizeSheet = false
            )
        }
    }

    fun closeShutter() {
        _uiState.update { it.copy(isShutterOpen = false) }
    }

    fun openDrawer(autoFocusSearch: Boolean = false) {
        _uiState.update {
            it.copy(
                isShutterOpen = false,
                activeOverlay = ActiveOverlay.DRAWER,
                autoFocusDrawerSearch = autoFocusSearch,
                showQuickCustomizeSheet = false
            )
        }
    }

    fun closeOverlay() {
        _uiState.update {
            it.copy(
                isShutterOpen = false,
                activeOverlay = ActiveOverlay.NONE,
                autoFocusDrawerSearch = false,
                searchQuery = "",
                selectedCategory = AppCategory.ALL,
                activeFolderId = null,
                contextMenuApp = null,
                showQuickCustomizeSheet = false,
                showCreateFolderDialog = false,
                pendingFolderAppKey = null
            )
        }
    }

    fun openWallpapers() {
        _uiState.update {
            it.copy(
                isShutterOpen = false,
                activeOverlay = ActiveOverlay.WALLPAPERS,
                showQuickCustomizeSheet = false
            )
        }
    }

    fun openSettings() {
        refreshDefaultHomeStatus()
        _uiState.update {
            it.copy(
                isShutterOpen = false,
                activeOverlay = ActiveOverlay.SETTINGS,
                showQuickCustomizeSheet = false
            )
        }
    }

    fun setQuickCustomizeVisible(visible: Boolean) {
        _uiState.update { it.copy(showQuickCustomizeSheet = visible) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectCategory(category: AppCategory) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun toggleDrawerViewMode() {
        viewModelScope.launch {
            prefsRepo.updateSettings { it.copy(drawerGridMode = !it.drawerGridMode) }
        }
    }

    fun openAppContextMenu(app: AppEntry) {
        _uiState.update { it.copy(contextMenuApp = app) }
    }

    fun dismissAppContextMenu() {
        _uiState.update { it.copy(contextMenuApp = null) }
    }

    fun togglePinToHome(app: AppEntry) {
        viewModelScope.launch {
            prefsRepo.updateSettings { s ->
                val exists = app.componentKey in s.pinnedHomeKeys
                val next = if (exists) {
                    s.pinnedHomeKeys - app.componentKey
                } else {
                    s.pinnedHomeKeys + app.componentKey
                }
                s.copy(pinnedHomeKeys = next)
            }
            dismissAppContextMenu()
        }
    }

    fun togglePinToDock(app: AppEntry) {
        viewModelScope.launch {
            val currentDock = _uiState.value.settings.dockKeys
            if (app.componentKey !in currentDock && currentDock.size >= 5) {
                _messages.tryEmit(_uiState.value.strings.dockFullMessage)
                dismissAppContextMenu()
                return@launch
            }
            prefsRepo.updateSettings { s ->
                val exists = app.componentKey in s.dockKeys
                val next = if (exists) {
                    s.dockKeys - app.componentKey
                } else {
                    (s.dockKeys + app.componentKey).take(5)
                }
                s.copy(dockKeys = next)
            }
            dismissAppContextMenu()
        }
    }

    fun toggleHideApp(app: AppEntry) {
        viewModelScope.launch {
            prefsRepo.updateSettings { s ->
                val isHidden = app.componentKey in s.hiddenKeys
                val nextHidden = if (isHidden) {
                    s.hiddenKeys - app.componentKey
                } else {
                    s.hiddenKeys + app.componentKey
                }
                val nextPinned = if (!isHidden) s.pinnedHomeKeys - app.componentKey else s.pinnedHomeKeys
                val nextDock = if (!isHidden) s.dockKeys - app.componentKey else s.dockKeys
                s.copy(
                    hiddenKeys = nextHidden,
                    pinnedHomeKeys = nextPinned,
                    dockKeys = nextDock
                )
            }
            dismissAppContextMenu()
        }
    }

    fun openFolder(folderId: String) {
        _uiState.update { it.copy(activeFolderId = folderId) }
    }

    fun closeFolder() {
        _uiState.update { it.copy(activeFolderId = null) }
    }

    fun startCreateFolder(initialAppKey: String? = null) {
        _uiState.update {
            it.copy(
                showCreateFolderDialog = true,
                pendingFolderAppKey = initialAppKey,
                contextMenuApp = null,
                showQuickCustomizeSheet = false
            )
        }
    }

    fun dismissCreateFolder() {
        _uiState.update {
            it.copy(showCreateFolderDialog = false, pendingFolderAppKey = null)
        }
    }

    fun createFolder(name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        val initialKey = _uiState.value.pendingFolderAppKey
        viewModelScope.launch {
            val newFolder = AppFolder(
                id = UUID.randomUUID().toString(),
                name = trimmed,
                appKeys = listOfNotNull(initialKey)
            )
            prefsRepo.updateSettings { s ->
                s.copy(folders = s.folders + newFolder)
            }
            _uiState.update {
                it.copy(
                    showCreateFolderDialog = false,
                    pendingFolderAppKey = null,
                    activeFolderId = newFolder.id
                )
            }
        }
    }

    fun addAppToFolder(folderId: String, appKey: String) {
        viewModelScope.launch {
            prefsRepo.updateSettings { s ->
                val updated = s.folders.map { f ->
                    if (f.id == folderId && appKey !in f.appKeys) {
                        f.copy(appKeys = f.appKeys + appKey)
                    } else f
                }
                s.copy(folders = updated)
            }
            dismissAppContextMenu()
        }
    }

    fun toggleAppInFolder(folderId: String, appKey: String) {
        viewModelScope.launch {
            prefsRepo.updateSettings { s ->
                val updated = s.folders.map { f ->
                    if (f.id == folderId) {
                        val next = if (appKey in f.appKeys) f.appKeys - appKey else f.appKeys + appKey
                        f.copy(appKeys = next)
                    } else f
                }
                s.copy(folders = updated)
            }
        }
    }

    fun renameFolder(folderId: String, newName: String) {
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            prefsRepo.updateSettings { s ->
                s.copy(folders = s.folders.map { if (it.id == folderId) it.copy(name = trimmed) else it })
            }
        }
    }

    fun deleteFolder(folderId: String) {
        viewModelScope.launch {
            prefsRepo.updateSettings { s ->
                s.copy(folders = s.folders.filterNot { it.id == folderId })
            }
            closeFolder()
        }
    }

    // Customization setters
    fun setGridColumns(cols: Int) = updatePref { it.copy(gridColumns = cols.coerceIn(4, 5)) }
    fun setIconShape(shape: IconShapeStyle) = updatePref { it.copy(iconShape = shape) }
    fun setIconStyle(style: IconStylePreset) = updatePref { it.copy(iconStyle = style) }
    fun setIconSize(size: IconSizeOption) = updatePref { it.copy(iconSize = size) }
    fun setShowAppLabels(show: Boolean) = updatePref { it.copy(showAppLabels = show) }
    fun setUse24HourClock(use24: Boolean) = updatePref { it.copy(use24HourClock = use24) }
    fun setShowQuickControls(show: Boolean) = updatePref { it.copy(showQuickControls = show) }
    fun setAccentTheme(accent: AccentTheme) = updatePref { it.copy(accentTheme = accent) }
    fun setGlassThemeMode(mode: GlassThemeMode) = updatePref { it.copy(glassThemeMode = mode) }
    fun setShutterBarColor(color: ShutterBarColor) = updatePref { it.copy(shutterBarColor = color) }
    fun setShutterBarOpacity(opacity: Float) = updatePref { it.copy(shutterBarOpacity = opacity.coerceIn(0.45f, 1f)) }
    fun setApplyColorToDock(apply: Boolean) = updatePref { it.copy(applyColorToDock = apply) }
    fun setLanguage(language: LauncherLanguage) = updatePref { it.copy(language = language) }
    fun setWallpaperPreset(preset: WallpaperPreset) = updatePref { it.copy(wallpaperPreset = preset) }
    fun setWallpaperDimming(dimming: Float) = updatePref { it.copy(wallpaperDimming = dimming.coerceIn(0f, 0.7f)) }

    fun importGalleryWallpaper(uri: Uri) {
        viewModelScope.launch {
            val savedPath = prefsRepo.saveCustomWallpaperFromUri(uri)
            if (savedPath != null) {
                prefsRepo.updateSettings { s ->
                    s.copy(
                        wallpaperPreset = WallpaperPreset.CUSTOM,
                        customWallpaperPath = savedPath
                    )
                }
                _uiState.update { it.copy(wallpaperVersion = System.currentTimeMillis()) }
            }
        }
    }

    fun applyCurrentWallpaperToSystem() {
        viewModelScope.launch {
            val s = _uiState.value.settings
            val ok = prefsRepo.applySystemWallpaper(s.wallpaperPreset, s.customWallpaperPath)
            if (ok) {
                _messages.tryEmit(_uiState.value.strings.systemWallpaperApplied)
            }
        }
    }

    fun resetHomeLayout() {
        viewModelScope.launch {
            val apps = installedAppsFlow.value
            prefsRepo.updateSettings { s ->
                s.copy(
                    pinnedHomeKeys = emptyList(),
                    dockKeys = emptyList(),
                    folders = emptyList(),
                    hasSeededDefaults = false
                )
            }
            if (apps.isNotEmpty()) {
                seedInitialHomeAndDock(apps)
            }
        }
    }

    // Real system & hardware actions
    fun openAppInfo(app: AppEntry) {
        dismissAppContextMenu()
        appRepo.openAppInfo(app.packageName)
    }

    fun uninstallApp(app: AppEntry) {
        dismissAppContextMenu()
        appRepo.uninstallApp(app.packageName)
    }

    fun openPlayStoreApp(app: AppEntry) {
        dismissAppContextMenu()
        appRepo.openPlayStoreApp(app.packageName)
    }

    fun openPlayStoreSearch(query: String) = appRepo.openPlayStoreSearch(query)
    fun openWebSearch(query: String) = appRepo.openWebSearch(query)
    fun openDefaultHomeSettings() = appRepo.openDefaultHomeSettings()
    fun openClockApp() = appRepo.openClockApp()
    fun openCalendarApp() = appRepo.openCalendarApp()
    fun openWifiSettings() = appRepo.openWifiSettings()
    fun openBluetoothSettings() = appRepo.openBluetoothSettings()
    fun openSoundSettings() = appRepo.openSoundSettings()
    fun openDisplaySettings() = appRepo.openDisplaySettings()
    fun openBatterySettings() = appRepo.openBatterySettings()
    fun openDeviceSettings() = appRepo.openDeviceSettings()
    fun openCameraApp() = appRepo.openCameraApp()

    fun toggleTorch() {
        val next = !_uiState.value.isTorchOn
        val success = appRepo.toggleTorch(next)
        if (success) {
            _uiState.update { it.copy(isTorchOn = next) }
        }
    }

    private fun updatePref(transform: (LauncherSettings) -> LauncherSettings) {
        viewModelScope.launch { prefsRepo.updateSettings(transform) }
    }
}
