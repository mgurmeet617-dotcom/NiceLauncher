package com.example

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.model.ActiveOverlay
import com.example.model.WallpaperPreset
import com.example.ui.components.AppActionSheet
import com.example.ui.components.CreateFolderDialog
import com.example.ui.components.FolderExpandedDialog
import com.example.ui.components.ShutterBarOverlay
import com.example.ui.screens.AppDrawerScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LauncherSettingsScreen
import com.example.ui.screens.WallpaperStudioScreen
import com.example.ui.theme.VayuLauncherTheme
import com.example.viewmodel.LauncherUiState
import com.example.viewmodel.LauncherViewModel
import java.io.File

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels()

    private val packageReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            viewModel.onPackagesChanged()
        }
    }

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent == null) return
            val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
            val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL
            if (level >= 0 && scale > 0) {
                val pct = (level * 100) / scale
                viewModel.updateBattery(pct, isCharging)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        registerReceivers()

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val snackbarHostState = remember { SnackbarHostState() }

            LaunchedEffect(Unit) {
                viewModel.messages.collect { msg ->
                    snackbarHostState.showSnackbar(msg)
                }
            }

            VayuLauncherTheme(
                accentTheme = uiState.settings.accentTheme,
                glassThemeMode = uiState.settings.glassThemeMode
            ) {
                VayuLauncherRoot(
                    uiState = uiState,
                    viewModel = viewModel,
                    snackbarHostState = snackbarHostState
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshDefaultHomeStatus()
        viewModel.refreshInstalledApps()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // Pressing device Home button while in drawer/settings returns cleanly to Home desktop
        if (intent.action == Intent.ACTION_MAIN && intent.hasCategory(Intent.CATEGORY_HOME)) {
            viewModel.closeOverlay()
        }
    }

    override fun onDestroy() {
        runCatching { unregisterReceiver(packageReceiver) }
        runCatching { unregisterReceiver(batteryReceiver) }
        super.onDestroy()
    }

    private fun registerReceivers() {
        val pkgFilter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addDataScheme("package")
        }
        val batFilter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(packageReceiver, pkgFilter, Context.RECEIVER_EXPORTED)
            registerReceiver(batteryReceiver, batFilter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(packageReceiver, pkgFilter)
            registerReceiver(batteryReceiver, batFilter)
        }
    }
}

@Composable
private fun VayuLauncherRoot(
    uiState: LauncherUiState,
    viewModel: LauncherViewModel,
    snackbarHostState: SnackbarHostState
) {
    // When running as default Home launcher, back press on desktop stays on desktop smoothly
    BackHandler(enabled = uiState.activeOverlay == ActiveOverlay.NONE && uiState.isDefaultHome) {
        // Consume back on root home screen when set as default launcher
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Full-bleed edge-to-edge wallpaper background
        LauncherWallpaperLayer(uiState = uiState)

        // Core Home Desktop
        HomeScreen(
            uiState = uiState,
            loadIcon = viewModel::loadIcon,
            onLaunchApp = viewModel::launchApp,
            onLongPressApp = viewModel::openAppContextMenu,
            onOpenFolder = viewModel::openFolder,
            onOpenDrawer = viewModel::openDrawer,
            onOpenShutter = viewModel::openShutter,
            onOpenWallpapers = viewModel::openWallpapers,
            onOpenSettings = viewModel::openSettings,
            onCreateFolder = { viewModel.startCreateFolder(null) },
            onOpenDefaultHomeSettings = viewModel::openDefaultHomeSettings,
            onOpenClock = viewModel::openClockApp,
            onOpenCalendar = viewModel::openCalendarApp,
            onToggleTorch = viewModel::toggleTorch,
            onOpenWifi = viewModel::openWifiSettings,
            onOpenBluetooth = viewModel::openBluetoothSettings,
            onOpenSound = viewModel::openSoundSettings,
            onOpenPlayStore = { viewModel.openPlayStoreSearch("") },
            onSetQuickCustomizeVisible = viewModel::setQuickCustomizeVisible
        )

        // Pull-down Customizable Shutter Bar Overlay
        AnimatedVisibility(
            visible = uiState.isShutterOpen,
            enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut()
        ) {
            ShutterBarOverlay(
                uiState = uiState,
                onSelectShutterColor = viewModel::setShutterBarColor,
                onToggleTorch = viewModel::toggleTorch,
                onOpenWifi = viewModel::openWifiSettings,
                onOpenBluetooth = viewModel::openBluetoothSettings,
                onOpenSound = viewModel::openSoundSettings,
                onOpenDisplay = viewModel::openDisplaySettings,
                onOpenBattery = viewModel::openBatterySettings,
                onOpenCamera = viewModel::openCameraApp,
                onOpenDeviceSettings = viewModel::openDeviceSettings,
                onOpenPlayStore = { viewModel.openPlayStoreSearch("") },
                onOpenDefaultHome = viewModel::openDefaultHomeSettings,
                onOpenLauncherSettings = viewModel::openSettings,
                onClose = viewModel::closeShutter
            )
        }

        // App Drawer Overlay
        AnimatedVisibility(
            visible = uiState.activeOverlay == ActiveOverlay.DRAWER,
            enter = slideInVertically(initialOffsetY = { it / 3 }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it / 3 }) + fadeOut()
        ) {
            AppDrawerScreen(
                uiState = uiState,
                loadIcon = viewModel::loadIcon,
                onSearchQueryChange = viewModel::updateSearchQuery,
                onSelectCategory = viewModel::selectCategory,
                onToggleViewMode = viewModel::toggleDrawerViewMode,
                onLaunchApp = viewModel::launchApp,
                onLongPressApp = viewModel::openAppContextMenu,
                onSearchPlayStore = viewModel::openPlayStoreSearch,
                onSearchWeb = viewModel::openWebSearch,
                onClose = viewModel::closeOverlay
            )
        }

        // Wallpaper Studio Overlay
        AnimatedVisibility(
            visible = uiState.activeOverlay == ActiveOverlay.WALLPAPERS,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            WallpaperStudioScreen(
                uiState = uiState,
                onSelectPreset = viewModel::setWallpaperPreset,
                onPickGalleryUri = viewModel::importGalleryWallpaper,
                onChangeDimming = viewModel::setWallpaperDimming,
                onApplyToSystemWallpaper = viewModel::applyCurrentWallpaperToSystem,
                onBack = viewModel::closeOverlay
            )
        }

        // Launcher Settings Overlay
        AnimatedVisibility(
            visible = uiState.activeOverlay == ActiveOverlay.SETTINGS,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            LauncherSettingsScreen(
                uiState = uiState,
                onOpenDefaultHomeSettings = viewModel::openDefaultHomeSettings,
                onOpenWallpapers = viewModel::openWallpapers,
                onOpenShutterPreview = {
                    viewModel.closeOverlay()
                    viewModel.openShutter()
                },
                onSetLanguage = viewModel::setLanguage,
                onSetGridColumns = viewModel::setGridColumns,
                onSetIconShape = viewModel::setIconShape,
                onSetIconStyle = viewModel::setIconStyle,
                onSetIconSize = viewModel::setIconSize,
                onSetShowLabels = viewModel::setShowAppLabels,
                onSetUse24HourClock = viewModel::setUse24HourClock,
                onSetShowQuickControls = viewModel::setShowQuickControls,
                onSetShutterBarColor = viewModel::setShutterBarColor,
                onSetShutterBarOpacity = viewModel::setShutterBarOpacity,
                onSetApplyColorToDock = viewModel::setApplyColorToDock,
                onSetThemeMode = viewModel::setGlassThemeMode,
                onSetAccentTheme = viewModel::setAccentTheme,
                onUnhideApp = viewModel::toggleHideApp,
                onResetLayout = viewModel::resetHomeLayout,
                onBack = viewModel::closeOverlay
            )
        }

        // Expanded Folder Dialog
        val activeFolder = uiState.activeFolder
        if (activeFolder != null) {
            val appMap = uiState.appMap
            val folderApps = activeFolder.appKeys.mapNotNull { appMap[it] }
            FolderExpandedDialog(
                folder = activeFolder,
                folderApps = folderApps,
                allVisibleApps = uiState.visibleApps,
                loadIcon = viewModel::loadIcon,
                iconShape = uiState.settings.iconShape,
                iconStyle = uiState.settings.iconStyle,
                strings = uiState.strings,
                onLaunchApp = viewModel::launchApp,
                onLongPressApp = viewModel::openAppContextMenu,
                onToggleAppInFolder = { key -> viewModel.toggleAppInFolder(activeFolder.id, key) },
                onRenameFolder = { newName -> viewModel.renameFolder(activeFolder.id, newName) },
                onDeleteFolder = { viewModel.deleteFolder(activeFolder.id) },
                onDismiss = viewModel::closeFolder
            )
        }

        // Create Folder Dialog
        if (uiState.showCreateFolderDialog) {
            CreateFolderDialog(
                strings = uiState.strings,
                onCreate = viewModel::createFolder,
                onDismiss = viewModel::dismissCreateFolder
            )
        }

        // Long-press App Context Action Sheet
        val contextApp = uiState.contextMenuApp
        if (contextApp != null) {
            AppActionSheet(
                app = contextApp,
                isPinnedHome = contextApp.componentKey in uiState.settings.pinnedHomeKeys,
                isPinnedDock = contextApp.componentKey in uiState.settings.dockKeys,
                isHidden = contextApp.componentKey in uiState.settings.hiddenKeys,
                folders = uiState.settings.folders,
                strings = uiState.strings,
                loadIcon = viewModel::loadIcon,
                onTogglePinHome = { viewModel.togglePinToHome(contextApp) },
                onTogglePinDock = { viewModel.togglePinToDock(contextApp) },
                onAddToFolder = { folderId -> viewModel.addAppToFolder(folderId, contextApp.componentKey) },
                onCreateNewFolderWithApp = { viewModel.startCreateFolder(contextApp.componentKey) },
                onToggleHide = { viewModel.toggleHideApp(contextApp) },
                onOpenAppInfo = { viewModel.openAppInfo(contextApp) },
                onOpenPlayStore = { viewModel.openPlayStoreApp(contextApp) },
                onUninstall = { viewModel.uninstallApp(contextApp) },
                onDismiss = viewModel::dismissAppContextMenu
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 86.dp)
        )
    }
}

@Composable
private fun LauncherWallpaperLayer(uiState: LauncherUiState) {
    val settings = uiState.settings
    Box(modifier = Modifier.fillMaxSize()) {
        val customFile = File(settings.customWallpaperPath)
        if (settings.wallpaperPreset == WallpaperPreset.CUSTOM && settings.customWallpaperPath.isNotBlank() && customFile.exists()) {
            AsyncImage(
                model = "${customFile.absolutePath}?v=${uiState.wallpaperVersion}",
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            val resId = when (settings.wallpaperPreset) {
                WallpaperPreset.DUNES -> R.drawable.img_wall_dunes_clean_1797248985737
                WallpaperPreset.PRISM -> R.drawable.img_wall_prism_1797248968051
                else -> R.drawable.img_wall_aurora_1797248968384
            }
            Image(
                painter = painterResource(id = resId),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }

        // Adaptive readability scrim controlled by Wallpaper Studio slider
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = settings.wallpaperDimming))
        )
    }
}
