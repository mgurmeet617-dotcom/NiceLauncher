package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AccentTheme
import com.example.model.AppEntry
import com.example.model.GlassThemeMode
import com.example.model.IconShapeStyle
import com.example.model.IconSizeOption
import com.example.model.IconStylePreset
import com.example.model.LauncherLanguage
import com.example.model.ShutterBarColor
import com.example.ui.components.StyledIconContainer
import com.example.ui.components.iconDpFor
import com.example.ui.theme.accentPreviewColor
import com.example.ui.theme.shutterPaletteFor
import com.example.viewmodel.LauncherUiState

@Composable
fun LauncherSettingsScreen(
    uiState: LauncherUiState,
    onOpenDefaultHomeSettings: () -> Unit,
    onOpenWallpapers: () -> Unit,
    onOpenShutterPreview: () -> Unit,
    onSetLanguage: (LauncherLanguage) -> Unit,
    onSetGridColumns: (Int) -> Unit,
    onSetIconShape: (IconShapeStyle) -> Unit,
    onSetIconStyle: (IconStylePreset) -> Unit,
    onSetIconSize: (IconSizeOption) -> Unit,
    onSetShowLabels: (Boolean) -> Unit,
    onSetUse24HourClock: (Boolean) -> Unit,
    onSetShowQuickControls: (Boolean) -> Unit,
    onSetShutterBarColor: (ShutterBarColor) -> Unit,
    onSetShutterBarOpacity: (Float) -> Unit,
    onSetApplyColorToDock: (Boolean) -> Unit,
    onSetThemeMode: (GlassThemeMode) -> Unit,
    onSetAccentTheme: (AccentTheme) -> Unit,
    onUnhideApp: (AppEntry) -> Unit,
    onResetLayout: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val strings = uiState.strings
    val settings = uiState.settings
    val shutterPalette = shutterPaletteFor(settings.shutterBarColor)

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background.copy(alpha = 0.96f)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
                    .align(Alignment.Center)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("settings_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.launcherSettings,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 1. Default Home Launcher Hero Card
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = if (uiState.isDefaultHome) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f), RoundedCornerShape(24.dp))
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Home,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.defaultLauncherTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (uiState.isDefaultHome) {
                                        strings.defaultLauncherActive
                                    } else {
                                        strings.defaultLauncherInactive
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = onOpenDefaultHomeSettings,
                            shape = CircleShape,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("default_launcher_button")
                        ) {
                            Text(
                                text = if (uiState.isDefaultHome) {
                                    strings.changeDefaultButton
                                } else {
                                    strings.setDefaultButton
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // 2. Stylish Icons Studio (with Live Interactive Preview!)
                SectionHeader(strings.iconStyleSection, Icons.Rounded.AutoAwesome)
                SettingsCard {
                    // Live Preview Strip
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xFF0A1428),
                                        Color(0xFF132A46),
                                        Color(0xFF1E1B3A)
                                    )
                                )
                            )
                            .padding(vertical = 16.dp, horizontal = 10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PreviewStyledBadge(
                                icon = Icons.Rounded.Phone,
                                bgColor = Color(0xFF16A34A),
                                shape = settings.iconShape,
                                style = settings.iconStyle,
                                size = settings.iconSize
                            )
                            PreviewStyledBadge(
                                icon = Icons.Rounded.CameraAlt,
                                bgColor = Color(0xFF0284C7),
                                shape = settings.iconShape,
                                style = settings.iconStyle,
                                size = settings.iconSize
                            )
                            PreviewStyledBadge(
                                icon = Icons.Rounded.MusicNote,
                                bgColor = Color(0xFFE11D48),
                                shape = settings.iconShape,
                                style = settings.iconStyle,
                                size = settings.iconSize
                            )
                            PreviewStyledBadge(
                                icon = Icons.Rounded.Public,
                                bgColor = Color(0xFFD97706),
                                shape = settings.iconShape,
                                style = settings.iconStyle,
                                size = settings.iconSize
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(strings.iconStyleLabel, style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(IconStylePreset.entries) { style ->
                            FilterChip(
                                selected = settings.iconStyle == style,
                                onClick = { onSetIconStyle(style) },
                                label = { Text(strings.iconStyleName(style)) },
                                shape = CircleShape,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier.testTag("icon_style_${style.name.lowercase()}")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(strings.iconShapeLabel, style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(IconShapeStyle.entries) { shape ->
                            FilterChip(
                                selected = settings.iconShape == shape,
                                onClick = { onSetIconShape(shape) },
                                label = { Text(strings.shapeName(shape)) },
                                shape = CircleShape,
                                modifier = Modifier.testTag("icon_shape_${shape.name.lowercase()}")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(strings.iconSizeLabel, style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconSizeOption.entries.forEach { size ->
                            FilterChip(
                                selected = settings.iconSize == size,
                                onClick = { onSetIconSize(size) },
                                label = { Text(strings.sizeName(size)) },
                                shape = CircleShape
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // 3. Shutter Bar & Dock Colors Studio
                SectionHeader(strings.shutterSection, Icons.Rounded.Palette)
                SettingsCard {
                    // Live Mini Shutter Preview
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(shutterPalette.container.copy(alpha = settings.shutterBarOpacity))
                            .border(1.dp, shutterPalette.border, RoundedCornerShape(18.dp))
                            .padding(12.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${strings.shutterTitle} • ${strings.shutterColorName(settings.shutterBarColor)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = shutterPalette.content
                                )
                                Text(
                                    text = "${(settings.shutterBarOpacity * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = shutterPalette.accent
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(
                                    Icons.Rounded.FlashlightOn to true,
                                    Icons.Rounded.Wifi to false,
                                    Icons.Rounded.Bluetooth to false,
                                    Icons.Rounded.VolumeUp to false
                                ).forEach { (ico, active) ->
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(38.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (active) shutterPalette.accent else shutterPalette.tileSurface),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = ico,
                                            contentDescription = null,
                                            tint = if (active) Color.Black else shutterPalette.content,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(strings.shutterColorLabel, style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(ShutterBarColor.entries) { colorOpt ->
                            val p = shutterPaletteFor(colorOpt)
                            val selected = settings.shutterBarColor == colorOpt
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSetShutterBarColor(colorOpt) }
                                    .padding(4.dp)
                                    .testTag("settings_shutter_color_${colorOpt.name.lowercase()}")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(p.swatch)
                                        .border(
                                            width = if (selected) 3.dp else 1.dp,
                                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = p.content,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = strings.shutterColorName(colorOpt),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(strings.shutterOpacityLabel, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "${(settings.shutterBarOpacity * 100).toInt()}%",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Slider(
                        value = settings.shutterBarOpacity,
                        onValueChange = onSetShutterBarOpacity,
                        valueRange = 0.45f..1f,
                        modifier = Modifier.testTag("shutter_opacity_slider")
                    )

                    ToggleRow(
                        title = strings.matchDockColorLabel,
                        checked = settings.applyColorToDock,
                        onCheckedChange = onSetApplyColorToDock,
                        tag = "toggle_match_dock_color"
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onOpenShutterPreview,
                        shape = CircleShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .testTag("settings_open_shutter_preview_btn")
                    ) {
                        Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.openShutterPreview)
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // 4. Language Card (English / Hindi)
                SettingsCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Translate,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = strings.languageTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterChip(
                            selected = settings.language == LauncherLanguage.ENGLISH,
                            onClick = { onSetLanguage(LauncherLanguage.ENGLISH) },
                            label = { Text("English") },
                            shape = CircleShape,
                            modifier = Modifier.testTag("lang_english_chip")
                        )
                        FilterChip(
                            selected = settings.language == LauncherLanguage.HINDI,
                            onClick = { onSetLanguage(LauncherLanguage.HINDI) },
                            label = { Text("हिंदी (Hindi)") },
                            shape = CircleShape,
                            modifier = Modifier.testTag("lang_hindi_chip")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 5. Home & Grid Layout Section
                SectionHeader(strings.layoutSection)
                SettingsCard {
                    Text(strings.gridColumnsLabel, style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf(4, 5).forEach { cols ->
                            FilterChip(
                                selected = settings.gridColumns == cols,
                                onClick = { onSetGridColumns(cols) },
                                label = { Text("$cols ×") },
                                shape = CircleShape,
                                modifier = Modifier.testTag("grid_col_$cols")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                    ToggleRow(
                        title = strings.showLabelsLabel,
                        checked = settings.showAppLabels,
                        onCheckedChange = onSetShowLabels,
                        tag = "toggle_show_labels"
                    )
                    ToggleRow(
                        title = strings.clock24hLabel,
                        checked = settings.use24HourClock,
                        onCheckedChange = onSetUse24HourClock,
                        tag = "toggle_24h_clock"
                    )
                    ToggleRow(
                        title = strings.quickControlsLabel,
                        checked = settings.showQuickControls,
                        onCheckedChange = onSetShowQuickControls,
                        tag = "toggle_quick_controls"
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 6. Theme & Appearance Section
                SectionHeader(strings.appearanceSection)
                SettingsCard {
                    Text(strings.themeModeLabel, style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GlassThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = settings.glassThemeMode == mode,
                                onClick = { onSetThemeMode(mode) },
                                label = { Text(strings.themeModeName(mode)) },
                                shape = CircleShape
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(strings.accentColorLabel, style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        AccentTheme.entries.forEach { accent ->
                            val selected = settings.accentTheme == accent
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(accentPreviewColor(accent))
                                    .border(
                                        width = if (selected) 3.dp else 1.dp,
                                        color = if (selected) Color.White else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { onSetAccentTheme(accent) }
                                    .testTag("accent_${accent.name.lowercase()}"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = Color.Black,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedButton(
                        onClick = onOpenWallpapers,
                        shape = CircleShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_open_wallpapers_button")
                    ) {
                        Icon(Icons.Rounded.Wallpaper, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.wallpaperStudioTitle)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 7. Privacy & Hidden Apps
                SectionHeader(strings.privacySection)
                SettingsCard {
                    Text(strings.hiddenAppsLabel, style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    if (uiState.hiddenApps.isEmpty()) {
                        Text(
                            text = strings.noHiddenApps,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        uiState.hiddenApps.forEach { hidden ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = hidden.label,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                TextButton(onClick = { onUnhideApp(hidden) }) {
                                    Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(strings.unhideApp)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onResetLayout)
                            .padding(vertical = 6.dp)
                            .testTag("reset_layout_button"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RestartAlt,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = strings.resetLayoutLabel,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = strings.resetLayoutSubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))
            }
        }
    }
}

@Composable
private fun PreviewStyledBadge(
    icon: ImageVector,
    bgColor: Color,
    shape: IconShapeStyle,
    style: IconStylePreset,
    size: IconSizeOption
) {
    StyledIconContainer(
        iconShape = shape,
        iconStyle = style,
        size = iconDpFor(size)
    ) { colorFilter ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(if (colorFilter != null) MaterialTheme.colorScheme.primary.copy(alpha = 0.25f) else bgColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (colorFilter != null) MaterialTheme.colorScheme.primary else Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
private fun SectionHeader(title: String, icon: ImageVector? = null) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(start = 6.dp, bottom = 8.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(22.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            content()
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 50.dp)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(tag)
        )
    }
}
