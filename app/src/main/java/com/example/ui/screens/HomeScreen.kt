package com.example.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shop
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppEntry
import com.example.model.AppFolder
import com.example.model.ShutterBarColor
import com.example.ui.components.AppIconTile
import com.example.ui.components.FolderTile
import com.example.ui.components.QuickControlsBar
import com.example.ui.theme.shutterPaletteFor
import com.example.viewmodel.LauncherUiState

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: LauncherUiState,
    loadIcon: suspend (AppEntry) -> ImageBitmap?,
    onLaunchApp: (AppEntry) -> Unit,
    onLongPressApp: (AppEntry) -> Unit,
    onOpenFolder: (String) -> Unit,
    onOpenDrawer: (Boolean) -> Unit,
    onOpenShutter: () -> Unit,
    onOpenWallpapers: () -> Unit,
    onOpenSettings: () -> Unit,
    onCreateFolder: () -> Unit,
    onOpenDefaultHomeSettings: () -> Unit,
    onOpenClock: () -> Unit,
    onOpenCalendar: () -> Unit,
    onToggleTorch: () -> Unit,
    onOpenWifi: () -> Unit,
    onOpenBluetooth: () -> Unit,
    onOpenSound: () -> Unit,
    onOpenPlayStore: () -> Unit,
    onSetQuickCustomizeVisible: (Boolean) -> Unit
) {
    val strings = uiState.strings
    val settings = uiState.settings
    val haptic = LocalHapticFeedback.current
    var dragAccumulated by remember { mutableFloatStateOf(0f) }
    val dockPalette = if (settings.applyColorToDock) {
        shutterPaletteFor(settings.shutterBarColor)
    } else {
        shutterPaletteFor(ShutterBarColor.MIDNIGHT)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { dragAccumulated = 0f },
                    onVerticalDrag = { _, dragAmount ->
                        dragAccumulated += dragAmount
                    },
                    onDragEnd = {
                        if (dragAccumulated < -90f) {
                            onOpenDrawer(false)
                        } else if (dragAccumulated > 90f) {
                            onOpenShutter()
                        }
                        dragAccumulated = 0f
                    }
                )
            }
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onSetQuickCustomizeVisible(true)
                }
            )
    ) {
        val isWide = maxWidth >= 600.dp
        val effectiveColumns = if (isWide) settings.gridColumns + 2 else settings.gridColumns

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.Center)
                .statusBarsPadding()
                .padding(horizontal = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // Top bar: Greeting + Battery Pill + Quick Wallpaper/Settings Icons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.34f),
                        modifier = Modifier.border(0.75.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = if (uiState.battery.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                                contentDescription = stringResource(R.string.cd_battery_status),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "${uiState.battery.percent}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White
                            )
                        }
                    }

                    if (!uiState.isDefaultHome) {
                        Surface(
                            onClick = onOpenDefaultHomeSettings,
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.88f),
                            modifier = Modifier.testTag("home_set_default_chip")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Home,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = strings.setDefaultButton,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(
                        onClick = onOpenShutter,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(dockPalette.container.copy(alpha = 0.72f))
                            .border(0.75.dp, dockPalette.border, CircleShape)
                            .testTag("home_shutter_top_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = strings.shutterTitle,
                            tint = dockPalette.accent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    IconButton(
                        onClick = onOpenWallpapers,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.32f))
                            .border(0.75.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                            .testTag("wallpaper_studio_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Wallpaper,
                            contentDescription = stringResource(R.string.cd_open_wallpapers),
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.32f))
                            .border(0.75.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                            .testTag("settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = stringResource(R.string.cd_open_settings),
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Hero Asymmetric Clock & Date Widget
            HeroClockWidget(
                uiState = uiState,
                onClickClock = onOpenClock,
                onClickDate = onOpenCalendar
            )

            if (settings.showQuickControls) {
                Spacer(modifier = Modifier.height(14.dp))
                QuickControlsBar(
                    isTorchOn = uiState.isTorchOn,
                    shutterBarColor = settings.shutterBarColor,
                    shutterBarOpacity = settings.shutterBarOpacity,
                    applyBarColor = settings.applyColorToDock,
                    strings = strings,
                    onToggleTorch = onToggleTorch,
                    onOpenWifi = onOpenWifi,
                    onOpenBluetooth = onOpenBluetooth,
                    onOpenSound = onOpenSound,
                    onOpenShutter = onOpenShutter
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Home Grid: Folders + Pinned Apps
            val folders = settings.folders
            val pinnedApps = uiState.homePinnedApps
            val appMap = uiState.appMap

            LazyVerticalGrid(
                columns = GridCells.Fixed(effectiveColumns),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(folders, key = { "folder_${it.id}" }) { folder: AppFolder ->
                    val folderApps = folder.appKeys.mapNotNull { appMap[it] }
                    FolderTile(
                        folder = folder,
                        folderApps = folderApps,
                        loadIcon = loadIcon,
                        iconShape = settings.iconShape,
                        iconSize = settings.iconSize,
                        showLabel = settings.showAppLabels,
                        onClick = { onOpenFolder(folder.id) }
                    )
                }

                items(pinnedApps, key = { "pinned_${it.componentKey}" }) { app ->
                    AppIconTile(
                        app = app,
                        loadIcon = loadIcon,
                        iconShape = settings.iconShape,
                        iconStyle = settings.iconStyle,
                        iconSize = settings.iconSize,
                        showLabel = settings.showAppLabels,
                        onWallpaperText = true,
                        onClick = { onLaunchApp(app) },
                        onLongClick = { onLongPressApp(app) }
                    )
                }
            }

            // Floating Universal Search Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 52.dp)
                    .clip(CircleShape)
                    .background(dockPalette.container.copy(alpha = (settings.shutterBarOpacity * 0.80f).coerceIn(0.45f, 0.90f)))
                    .border(1.dp, dockPalette.border, CircleShape)
                    .clickable { onOpenDrawer(true) }
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .testTag("home_search_bar"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = stringResource(R.string.cd_search_apps),
                    tint = dockPalette.accent,
                    modifier = Modifier.size(21.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = strings.searchPlaceholder,
                    style = MaterialTheme.typography.bodyLarge,
                    color = dockPalette.content.copy(alpha = 0.78f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(dockPalette.accent.copy(alpha = 0.22f))
                        .clickable(onClick = onOpenPlayStore)
                        .testTag("home_play_store_shortcut"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shop,
                        contentDescription = stringResource(R.string.cd_play_store),
                        tint = dockPalette.accent,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Swipe-up handle + All Apps indicator
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { onOpenDrawer(false) }
                    .padding(horizontal = 14.dp, vertical = 4.dp)
                    .testTag("app_drawer_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowUp,
                    contentDescription = stringResource(R.string.cd_open_drawer),
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = strings.allApps,
                    style = MaterialTheme.typography.labelMedium.copy(
                        shadow = Shadow(Color.Black.copy(alpha = 0.7f), Offset(0f, 1f), 4f)
                    ),
                    color = Color.White.copy(alpha = 0.9f)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Floating Glass Dock with explicit navigationBarsPadding and customizable color
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(bottom = 12.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(dockPalette.container.copy(alpha = (settings.shutterBarOpacity * 0.82f).coerceIn(0.45f, 0.92f)))
                    .border(1.dp, dockPalette.border, RoundedCornerShape(28.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                uiState.dockApps.forEach { app ->
                    AppIconTile(
                        app = app,
                        loadIcon = loadIcon,
                        iconShape = settings.iconShape,
                        iconStyle = settings.iconStyle,
                        iconSize = settings.iconSize,
                        showLabel = false,
                        onWallpaperText = true,
                        onClick = { onLaunchApp(app) },
                        onLongClick = { onLongPressApp(app) },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Dedicated App Drawer launcher icon in Dock
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(dockPalette.accent)
                        .clickable { onOpenDrawer(false) }
                        .testTag("dock_all_apps_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Apps,
                        contentDescription = stringResource(R.string.cd_open_drawer),
                        tint = Color.Black,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
    }

    // Long-press empty desktop Quick Customize Sheet
    if (uiState.showQuickCustomizeSheet) {
        ModalBottomSheet(
            onDismissRequest = { onSetQuickCustomizeVisible(false) },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp)
            ) {
                Text(
                    text = strings.quickCustomize,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CustomizeShortcutCard(
                        icon = Icons.Rounded.Wallpaper,
                        title = strings.wallpapers,
                        onClick = onOpenWallpapers,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_wallpapers_card")
                    )
                    CustomizeShortcutCard(
                        icon = Icons.Rounded.CreateNewFolder,
                        title = strings.createFolder,
                        onClick = onCreateFolder,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_create_folder_card")
                    )
                    CustomizeShortcutCard(
                        icon = Icons.Rounded.Settings,
                        title = strings.launcherSettings,
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_settings_card")
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroClockWidget(
    uiState: LauncherUiState,
    onClickClock: () -> Unit,
    onClickDate: () -> Unit
) {
    val strings = uiState.strings
    val greeting = when (uiState.clock.hourOfDay) {
        in 5..11 -> strings.goodMorning
        in 12..16 -> strings.goodAfternoon
        in 17..20 -> strings.goodEvening
        else -> strings.goodNight
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = greeting.uppercase(),
            style = MaterialTheme.typography.labelLarge.copy(
                shadow = Shadow(Color.Black.copy(alpha = 0.65f), Offset(0f, 1.5f), 6f)
            ),
            color = MaterialTheme.colorScheme.primary
        )
        Row(
            verticalAlignment = Alignment.Bottom,
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = onClickClock)
                .testTag("hero_clock_widget")
        ) {
            Text(
                text = uiState.clock.timeText.ifEmpty { "12:00" },
                style = MaterialTheme.typography.displayLarge.copy(
                    shadow = Shadow(Color.Black.copy(alpha = 0.55f), Offset(0f, 3f), 12f)
                ),
                color = Color.White
            )
            if (uiState.clock.amPmText.isNotEmpty()) {
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = uiState.clock.amPmText,
                    style = MaterialTheme.typography.titleLarge.copy(
                        shadow = Shadow(Color.Black.copy(alpha = 0.6f), Offset(0f, 2f), 8f)
                    ),
                    color = Color.White.copy(alpha = 0.84f),
                    modifier = Modifier.padding(bottom = 10.dp)
                )
            }
        }
        Text(
            text = "${uiState.clock.dateText}  •  ${strings.appsCountLabel(uiState.visibleApps.size)}",
            style = MaterialTheme.typography.titleMedium.copy(
                shadow = Shadow(Color.Black.copy(alpha = 0.7f), Offset(0f, 1.5f), 6f)
            ),
            color = Color.White.copy(alpha = 0.88f),
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onClickDate)
                .padding(vertical = 2.dp)
                .testTag("hero_date_widget")
        )
    }
}

@Composable
private fun CustomizeShortcutCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier.height(92.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
