package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SettingsApplications
import androidx.compose.material.icons.rounded.Shop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ShutterBarColor
import com.example.ui.theme.ShutterColorPalette
import com.example.ui.theme.shutterPaletteFor
import com.example.viewmodel.LauncherUiState

@Composable
fun ShutterBarOverlay(
    uiState: LauncherUiState,
    onSelectShutterColor: (ShutterBarColor) -> Unit,
    onToggleTorch: () -> Unit,
    onOpenWifi: () -> Unit,
    onOpenBluetooth: () -> Unit,
    onOpenSound: () -> Unit,
    onOpenDisplay: () -> Unit,
    onOpenBattery: () -> Unit,
    onOpenCamera: () -> Unit,
    onOpenDeviceSettings: () -> Unit,
    onOpenPlayStore: () -> Unit,
    onOpenDefaultHome: () -> Unit,
    onOpenLauncherSettings: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)

    val strings = uiState.strings
    val settings = uiState.settings
    val palette = shutterPaletteFor(settings.shutterBarColor)
    var dragAccumulated by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClose
            )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .pointerInput(Unit) {
                    detectVerticalDragGestures(
                        onDragStart = { dragAccumulated = 0f },
                        onVerticalDrag = { _, dragAmount -> dragAccumulated += dragAmount },
                        onDragEnd = {
                            if (dragAccumulated < -70f) onClose()
                            dragAccumulated = 0f
                        }
                    )
                }
                .border(
                    width = 1.dp,
                    color = palette.border,
                    shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)
                )
                .testTag("shutter_bar_overlay"),
            shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp),
            color = palette.container.copy(alpha = settings.shutterBarOpacity)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                // Header: Time, Date, Battery & Close
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "${uiState.clock.timeText} ${uiState.clock.amPmText}".trim(),
                            style = MaterialTheme.typography.headlineMedium,
                            color = palette.content
                        )
                        Text(
                            text = "${uiState.clock.dateText}  •  ${strings.shutterTitle}",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.content.copy(alpha = 0.78f)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(palette.tileSurface)
                                .clickable(onClick = onOpenBattery)
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (uiState.battery.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                                contentDescription = stringResource(R.string.cd_battery_status),
                                tint = palette.accent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${uiState.battery.percent}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.content
                            )
                        }
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(palette.tileSurface)
                                .testTag("shutter_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.cd_close),
                                tint = palette.content,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 2x4 Interactive Control Tiles
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ShutterControlTile(
                        icon = if (uiState.isTorchOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                        label = strings.torchLabel,
                        active = uiState.isTorchOn,
                        palette = palette,
                        onClick = onToggleTorch,
                        modifier = Modifier.weight(1f).testTag("shutter_torch_tile")
                    )
                    ShutterControlTile(
                        icon = Icons.Rounded.Wifi,
                        label = strings.wifiLabel,
                        active = false,
                        palette = palette,
                        onClick = onOpenWifi,
                        modifier = Modifier.weight(1f).testTag("shutter_wifi_tile")
                    )
                    ShutterControlTile(
                        icon = Icons.Rounded.Bluetooth,
                        label = strings.bluetoothLabel,
                        active = false,
                        palette = palette,
                        onClick = onOpenBluetooth,
                        modifier = Modifier.weight(1f).testTag("shutter_bluetooth_tile")
                    )
                    ShutterControlTile(
                        icon = Icons.Rounded.VolumeUp,
                        label = strings.soundLabel,
                        active = false,
                        palette = palette,
                        onClick = onOpenSound,
                        modifier = Modifier.weight(1f).testTag("shutter_sound_tile")
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ShutterControlTile(
                        icon = Icons.Rounded.BrightnessHigh,
                        label = strings.displayLabel,
                        active = false,
                        palette = palette,
                        onClick = onOpenDisplay,
                        modifier = Modifier.weight(1f).testTag("shutter_display_tile")
                    )
                    ShutterControlTile(
                        icon = Icons.Rounded.CameraAlt,
                        label = strings.cameraLabel,
                        active = false,
                        palette = palette,
                        onClick = {
                            onClose()
                            onOpenCamera()
                        },
                        modifier = Modifier.weight(1f).testTag("shutter_camera_tile")
                    )
                    ShutterControlTile(
                        icon = Icons.Rounded.Shop,
                        label = strings.storeLabel,
                        active = false,
                        palette = palette,
                        onClick = {
                            onClose()
                            onOpenPlayStore()
                        },
                        modifier = Modifier.weight(1f).testTag("shutter_store_tile")
                    )
                    ShutterControlTile(
                        icon = Icons.Rounded.SettingsApplications,
                        label = strings.systemSettingsLabel,
                        active = false,
                        palette = palette,
                        onClick = {
                            onClose()
                            onOpenDeviceSettings()
                        },
                        modifier = Modifier.weight(1f).testTag("shutter_phone_settings_tile")
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Instant Shutter Bar Color Picker Strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Palette,
                        contentDescription = null,
                        tint = palette.accent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.shutterColorLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.content.copy(alpha = 0.88f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(ShutterBarColor.entries) { colorOption ->
                        val itemPalette = shutterPaletteFor(colorOption)
                        val selected = settings.shutterBarColor == colorOption
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(itemPalette.swatch)
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) palette.accent else palette.border,
                                    shape = CircleShape
                                )
                                .clickable { onSelectShutterColor(colorOption) }
                                .testTag("shutter_quick_color_${colorOption.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = strings.shutterColorName(colorOption),
                                    tint = itemPalette.content,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Quick Links: Default Home Launcher + Launcher Settings
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 46.dp)
                            .clip(CircleShape)
                            .background(palette.accent)
                            .clickable {
                                onClose()
                                onOpenDefaultHome()
                            }
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                            .testTag("shutter_home_launcher_btn"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Home,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.setDefaultButton,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 46.dp)
                            .clip(CircleShape)
                            .background(palette.tileSurface)
                            .border(1.dp, palette.border, CircleShape)
                            .clickable(onClick = onOpenLauncherSettings)
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                            .testTag("shutter_launcher_settings_btn"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = null,
                            tint = palette.content,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.launcherSettings,
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.content,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Drag pill indicator at bottom
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(42.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(palette.content.copy(alpha = 0.35f))
                )
            }
        }
    }
}

@Composable
private fun ShutterControlTile(
    icon: ImageVector,
    label: String,
    active: Boolean,
    palette: ShutterColorPalette,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = if (active) palette.accent else palette.tileSurface
    val fg = if (active) Color.Black else palette.content

    Column(
        modifier = modifier
            .defaultMinSize(minHeight = 68.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(bg)
            .border(0.75.dp, palette.border, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = fg,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
