package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.LauncherStrings
import com.example.model.ShutterBarColor
import com.example.ui.theme.ShutterColorPalette
import com.example.ui.theme.shutterPaletteFor

@Composable
fun QuickControlsBar(
    isTorchOn: Boolean,
    shutterBarColor: ShutterBarColor,
    shutterBarOpacity: Float,
    applyBarColor: Boolean,
    strings: LauncherStrings,
    onToggleTorch: () -> Unit,
    onOpenWifi: () -> Unit,
    onOpenBluetooth: () -> Unit,
    onOpenSound: () -> Unit,
    onOpenShutter: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = if (applyBarColor) {
        shutterPaletteFor(shutterBarColor)
    } else {
        shutterPaletteFor(ShutterBarColor.MIDNIGHT)
    }
    val barAlpha = (shutterBarOpacity * 0.78f).coerceIn(0.42f, 0.90f)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(palette.container.copy(alpha = barAlpha))
            .border(1.dp, palette.border, RoundedCornerShape(22.dp))
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        QuickTileButton(
            icon = if (isTorchOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
            label = strings.torchLabel,
            contentDescription = stringResource(R.string.cd_toggle_flashlight),
            active = isTorchOn,
            palette = palette,
            onClick = onToggleTorch,
            tag = "quick_torch_button"
        )
        QuickTileButton(
            icon = Icons.Rounded.Wifi,
            label = strings.wifiLabel,
            contentDescription = stringResource(R.string.cd_open_wifi),
            active = false,
            palette = palette,
            onClick = onOpenWifi,
            tag = "quick_wifi_button"
        )
        QuickTileButton(
            icon = Icons.Rounded.Bluetooth,
            label = strings.bluetoothLabel,
            contentDescription = stringResource(R.string.cd_open_bluetooth),
            active = false,
            palette = palette,
            onClick = onOpenBluetooth,
            tag = "quick_bluetooth_button"
        )
        QuickTileButton(
            icon = Icons.Rounded.VolumeUp,
            label = strings.soundLabel,
            contentDescription = stringResource(R.string.cd_open_sound),
            active = false,
            palette = palette,
            onClick = onOpenSound,
            tag = "quick_sound_button"
        )
        QuickTileButton(
            icon = Icons.Rounded.KeyboardArrowDown,
            label = strings.shutterPillLabel,
            contentDescription = strings.shutterTitle,
            active = false,
            palette = palette,
            onClick = onOpenShutter,
            tag = "quick_shutter_button"
        )
    }
}

@Composable
private fun QuickTileButton(
    icon: ImageVector,
    label: String,
    contentDescription: String,
    active: Boolean,
    palette: ShutterColorPalette,
    onClick: () -> Unit,
    tag: String
) {
    val bgColor = if (active) palette.accent else palette.tileSurface.copy(alpha = 0.72f)
    val fgColor = if (active) Color.Black else palette.content

    Column(
        modifier = Modifier
            .defaultMinSize(minWidth = 54.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = fgColor,
            modifier = Modifier.size(19.dp)
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = fgColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
