package com.example.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.net.Uri
import android.os.Build
import android.os.Process
import android.provider.AlarmClock
import android.provider.CalendarContract
import android.provider.Settings
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.model.AppCategory
import com.example.model.AppEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

class AppDiscoveryRepository(private val context: Context) {

    private val iconCache = ConcurrentHashMap<String, ImageBitmap>()
    private var torchCameraId: String? = null

    suspend fun loadInstalledApps(): List<AppEntry> = withContext(Dispatchers.IO) {
        val ownPackage = context.packageName
        val results = LinkedHashMap<String, AppEntry>()

        try {
            val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as? LauncherApps
            val activityList = launcherApps?.getActivityList(null, Process.myUserHandle()).orEmpty()
            for (info in activityList) {
                val pkg = info.componentName.packageName
                if (pkg == ownPackage) continue
                val cls = info.componentName.className
                val key = "$pkg/$cls"
                val label = info.label?.toString()?.trim().takeUnless { it.isNullOrEmpty() } ?: pkg
                val appInfo = info.applicationInfo
                val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                val category = inferCategory(appInfo, pkg, label)
                results[key] = AppEntry(
                    packageName = pkg,
                    activityName = cls,
                    label = label,
                    category = category,
                    isSystemApp = isSystem
                )
            }
        } catch (_: Exception) {
            // Fall through to PackageManager query
        }

        if (results.isEmpty()) {
            val pm = context.packageManager
            val mainIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            val resolved = pm.queryIntentActivities(mainIntent, 0)
            for (ri in resolved) {
                val pkg = ri.activityInfo.packageName
                if (pkg == ownPackage) continue
                val cls = ri.activityInfo.name
                val key = "$pkg/$cls"
                val label = ri.loadLabel(pm)?.toString()?.trim().takeUnless { it.isNullOrEmpty() } ?: pkg
                val appInfo = ri.activityInfo.applicationInfo
                val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                results[key] = AppEntry(
                    packageName = pkg,
                    activityName = cls,
                    label = label,
                    category = inferCategory(appInfo, pkg, label),
                    isSystemApp = isSystem
                )
            }
        }

        results.values.sortedBy { it.label.lowercase() }
    }

    suspend fun loadAppIcon(app: AppEntry): ImageBitmap? {
        iconCache[app.componentKey]?.let { return it }
        return withContext(Dispatchers.IO) {
            try {
                val pm = context.packageManager
                val component = ComponentName(app.packageName, app.activityName)
                val drawable: Drawable = try {
                    pm.getActivityIcon(component)
                } catch (_: Exception) {
                    pm.getApplicationIcon(app.packageName)
                }
                val bitmap = drawableToBitmap(drawable, 144)
                val imageBitmap = bitmap.asImageBitmap()
                iconCache[app.componentKey] = imageBitmap
                imageBitmap
            } catch (_: Exception) {
                null
            }
        }
    }

    fun clearIconCache() {
        iconCache.clear()
    }

    fun launchApp(app: AppEntry): Boolean {
        return try {
            val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as? LauncherApps
            if (launcherApps != null) {
                val component = ComponentName(app.packageName, app.activityName)
                launcherApps.startMainActivity(component, Process.myUserHandle(), null, null)
                true
            } else {
                launchViaIntent(app)
            }
        } catch (_: Exception) {
            launchViaIntent(app)
        }
    }

    private fun launchViaIntent(app: AppEntry): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                component = ComponentName(app.packageName, app.activityName)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            try {
                val fallback = context.packageManager.getLaunchIntentForPackage(app.packageName)
                if (fallback != null) {
                    fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(fallback)
                    true
                } else {
                    false
                }
            } catch (_: Exception) {
                false
            }
        }
    }

    fun openAppInfo(packageName: String) {
        try {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
        }
    }

    fun uninstallApp(packageName: String) {
        try {
            val intent = Intent(Intent.ACTION_DELETE).apply {
                data = Uri.parse("package:$packageName")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            openAppInfo(packageName)
        }
    }

    fun openPlayStoreApp(packageName: String) {
        val marketIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(marketIntent)
        } catch (_: Exception) {
            openUrl("https://play.google.com/store/apps/details?id=$packageName")
        }
    }

    fun openPlayStoreSearch(query: String) {
        val encoded = Uri.encode(query.trim())
        val marketUri = if (encoded.isEmpty()) {
            Uri.parse("market://featured")
        } else {
            Uri.parse("market://search?q=$encoded&c=apps")
        }
        try {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, marketUri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        } catch (_: Exception) {
            val webUrl = if (encoded.isEmpty()) {
                "https://play.google.com/store/apps"
            } else {
                "https://play.google.com/store/search?q=$encoded&c=apps"
            }
            openUrl(webUrl)
        }
    }

    fun openWebSearch(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return
        try {
            val webSearch = Intent(Intent.ACTION_WEB_SEARCH).apply {
                putExtra("query", trimmed)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(webSearch)
        } catch (_: Exception) {
            openUrl("https://www.google.com/search?q=${Uri.encode(trimmed)}")
        }
    }

    private fun openUrl(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
        }
    }

    fun isDefaultHomeLauncher(): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
            val resolved = context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
            resolved?.activityInfo?.packageName == context.packageName
        } catch (_: Exception) {
            false
        }
    }

    fun openDefaultHomeSettings() {
        try {
            val intent = Intent(Settings.ACTION_HOME_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (_: Exception) {
            try {
                context.startActivity(
                    Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            } catch (_: Exception) {
            }
        }
    }

    fun openClockApp() {
        try {
            val intent = Intent(AlarmClock.ACTION_SHOW_ALARMS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (_: Exception) {
        }
    }

    fun openCalendarApp() {
        try {
            val builder = CalendarContract.CONTENT_URI.buildUpon().appendPath("time")
            val intent = Intent(Intent.ACTION_VIEW, builder.build()).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (_: Exception) {
        }
    }

    fun openWifiSettings() {
        try {
            val action = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                Settings.Panel.ACTION_INTERNET_CONNECTIVITY
            } else {
                Settings.ACTION_WIFI_SETTINGS
            }
            context.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) {
            try {
                context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            } catch (_: Exception) {
            }
        }
    }

    fun openBluetoothSettings() {
        try {
            context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) {
        }
    }

    fun openSoundSettings() {
        try {
            val action = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                Settings.Panel.ACTION_VOLUME
            } else {
                Settings.ACTION_SOUND_SETTINGS
            }
            context.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) {
            try {
                context.startActivity(Intent(Settings.ACTION_SOUND_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            } catch (_: Exception) {
            }
        }
    }

    fun openDisplaySettings() {
        try {
            context.startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) {
        }
    }

    fun openBatterySettings() {
        try {
            context.startActivity(Intent(Intent.ACTION_POWER_USAGE_SUMMARY).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) {
            openDeviceSettings()
        }
    }

    fun openDeviceSettings() {
        try {
            context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) {
        }
    }

    fun openCameraApp() {
        try {
            val intent = Intent(android.provider.MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
        }
    }

    fun toggleTorch(enable: Boolean): Boolean {
        return try {
            val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return false
            val camId = torchCameraId ?: cameraManager.cameraIdList.firstOrNull { id ->
                val chars = cameraManager.getCameraCharacteristics(id)
                val hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                val facing = chars.get(CameraCharacteristics.LENS_FACING)
                hasFlash && facing == CameraCharacteristics.LENS_FACING_BACK
            } ?: cameraManager.cameraIdList.firstOrNull { id ->
                cameraManager.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
            if (camId != null) {
                torchCameraId = camId
                cameraManager.setTorchMode(camId, enable)
                true
            } else {
                false
            }
        } catch (_: Exception) {
            false
        }
    }

    private fun inferCategory(appInfo: ApplicationInfo, pkg: String, label: String): AppCategory {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            when (appInfo.category) {
                ApplicationInfo.CATEGORY_GAME -> return AppCategory.GAMES
                ApplicationInfo.CATEGORY_SOCIAL -> return AppCategory.SOCIAL
                ApplicationInfo.CATEGORY_AUDIO,
                ApplicationInfo.CATEGORY_VIDEO,
                ApplicationInfo.CATEGORY_IMAGE -> return AppCategory.MEDIA
                ApplicationInfo.CATEGORY_PRODUCTIVITY,
                ApplicationInfo.CATEGORY_NEWS -> return AppCategory.PRODUCTIVITY
            }
        }
        val text = "${pkg.lowercase()} ${label.lowercase()}"
        return when {
            listOf("whatsapp", "instagram", "facebook", "snapchat", "telegram", "messenger", "twitter", "discord", "dialer", "phone", "contacts", "messaging", "sms", "chat").any { it in text } -> AppCategory.SOCIAL
            listOf("youtube", "spotify", "music", "video", "camera", "gallery", "photos", "netflix", "prime", "hotstar", "jio", "player", "podcast").any { it in text } -> AppCategory.MEDIA
            listOf("gmail", "mail", "docs", "sheets", "drive", "calendar", "notes", "keep", "office", "slack", "teams", "zoom", "meet", "pdf", "chrome", "browser").any { it in text } -> AppCategory.PRODUCTIVITY
            listOf("game", "play.games", "pubg", "bgmi", "chess", "ludo", "candy", "clash", "roblox", "minecraft").any { it in text } -> AppCategory.GAMES
            else -> AppCategory.TOOLS
        }
    }

    private fun drawableToBitmap(drawable: Drawable, targetSize: Int): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            val bmp = drawable.bitmap
            if (bmp.width <= targetSize && bmp.height <= targetSize) {
                return bmp
            }
            return Bitmap.createScaledBitmap(bmp, targetSize, targetSize, true)
        }
        val width = if (drawable.intrinsicWidth > 0) drawable.intrinsicWidth.coerceAtMost(targetSize) else targetSize
        val height = if (drawable.intrinsicHeight > 0) drawable.intrinsicHeight.coerceAtMost(targetSize) else targetSize
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }
}
