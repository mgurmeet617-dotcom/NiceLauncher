package com.example.model

enum class AppCategory {
    ALL,
    RECENT,
    SOCIAL,
    MEDIA,
    PRODUCTIVITY,
    GAMES,
    TOOLS
}

enum class WallpaperPreset {
    AURORA,
    DUNES,
    PRISM,
    CUSTOM
}

enum class AccentTheme {
    CYAN,
    AMBER,
    EMERALD,
    CORAL
}

enum class IconShapeStyle {
    SQUIRCLE,
    CIRCLE,
    ROUNDED,
    TEARDROP,
    CUT_CORNER
}

enum class IconStylePreset {
    ORIGINAL,
    NEON_GLOW,
    GLASS_FROST,
    MONOCHROME_TINT,
    LUXURY_GOLD
}

enum class ShutterBarColor {
    MIDNIGHT,
    OCEAN_CYAN,
    ROYAL_INDIGO,
    EMERALD_TEAL,
    SUNSET_AMBER,
    CRIMSON_ROSE,
    CARBON_DARK,
    FROST_LIGHT
}

enum class IconSizeOption {
    COMPACT,
    STANDARD,
    LARGE
}

enum class GlassThemeMode {
    DARK,
    LIGHT,
    SYSTEM
}

enum class LauncherLanguage {
    ENGLISH,
    HINDI
}

data class AppEntry(
    val packageName: String,
    val activityName: String,
    val label: String,
    val category: AppCategory,
    val isSystemApp: Boolean
) {
    val componentKey: String get() = "$packageName/$activityName"
}

data class AppFolder(
    val id: String,
    val name: String,
    val appKeys: List<String>
)

data class LauncherSettings(
    val gridColumns: Int = 4,
    val iconShape: IconShapeStyle = IconShapeStyle.SQUIRCLE,
    val iconStyle: IconStylePreset = IconStylePreset.GLASS_FROST,
    val iconSize: IconSizeOption = IconSizeOption.STANDARD,
    val showAppLabels: Boolean = true,
    val use24HourClock: Boolean = false,
    val showQuickControls: Boolean = true,
    val drawerGridMode: Boolean = true,
    val wallpaperPreset: WallpaperPreset = WallpaperPreset.AURORA,
    val customWallpaperPath: String = "",
    val wallpaperDimming: Float = 0.28f,
    val accentTheme: AccentTheme = AccentTheme.CYAN,
    val glassThemeMode: GlassThemeMode = GlassThemeMode.DARK,
    val shutterBarColor: ShutterBarColor = ShutterBarColor.MIDNIGHT,
    val shutterBarOpacity: Float = 0.88f,
    val applyColorToDock: Boolean = true,
    val language: LauncherLanguage = LauncherLanguage.ENGLISH,
    val pinnedHomeKeys: List<String> = emptyList(),
    val dockKeys: List<String> = emptyList(),
    val hiddenKeys: Set<String> = emptySet(),
    val recentKeys: List<String> = emptyList(),
    val folders: List<AppFolder> = emptyList(),
    val hasSeededDefaults: Boolean = false
)

enum class ActiveOverlay {
    NONE,
    DRAWER,
    WALLPAPERS,
    SETTINGS
}

data class LauncherStrings(
    val searchPlaceholder: String,
    val drawerSearchHint: String,
    val allApps: String,
    val swipeUpHint: String,
    val appsCountLabel: (Int) -> String,
    val goodMorning: String,
    val goodAfternoon: String,
    val goodEvening: String,
    val goodNight: String,
    val quickCustomize: String,
    val wallpapers: String,
    val launcherSettings: String,
    val createFolder: String,
    val defaultLauncherTitle: String,
    val defaultLauncherActive: String,
    val defaultLauncherInactive: String,
    val setDefaultButton: String,
    val changeDefaultButton: String,
    val playStoreDownload: String,
    val searchOnPlayStore: (String) -> String,
    val searchOnWeb: (String) -> String,
    val noAppsFound: String,
    val pinToHome: String,
    val unpinFromHome: String,
    val pinToDock: String,
    val removeFromDock: String,
    val addToFolder: String,
    val hideApp: String,
    val unhideApp: String,
    val appInfo: String,
    val viewInPlayStore: String,
    val uninstallApp: String,
    val folderNameHint: String,
    val create: String,
    val cancel: String,
    val save: String,
    val deleteFolder: String,
    val renameFolder: String,
    val addApps: String,
    val emptyFolderHint: String,
    val languageTitle: String,
    val layoutSection: String,
    val iconStyleSection: String,
    val iconStyleLabel: String,
    val shutterSection: String,
    val shutterTitle: String,
    val shutterColorLabel: String,
    val shutterOpacityLabel: String,
    val matchDockColorLabel: String,
    val openShutterPreview: String,
    val shutterPillLabel: String,
    val appearanceSection: String,
    val privacySection: String,
    val gridColumnsLabel: String,
    val iconShapeLabel: String,
    val iconSizeLabel: String,
    val showLabelsLabel: String,
    val clock24hLabel: String,
    val quickControlsLabel: String,
    val themeModeLabel: String,
    val accentColorLabel: String,
    val hiddenAppsLabel: String,
    val noHiddenApps: String,
    val resetLayoutLabel: String,
    val resetLayoutSubtitle: String,
    val wallpaperStudioTitle: String,
    val curatedWallpapers: String,
    val pickFromGallery: String,
    val pickFromGallerySub: String,
    val applySystemWallpaper: String,
    val systemWallpaperApplied: String,
    val dimmingLabel: String,
    val torchLabel: String,
    val wifiLabel: String,
    val bluetoothLabel: String,
    val soundLabel: String,
    val displayLabel: String,
    val batteryLabel: String,
    val cameraLabel: String,
    val systemSettingsLabel: String,
    val storeLabel: String,
    val dockFullMessage: String,
    val categoryName: (AppCategory) -> String,
    val wallpaperName: (WallpaperPreset) -> String,
    val shapeName: (IconShapeStyle) -> String,
    val iconStyleName: (IconStylePreset) -> String,
    val shutterColorName: (ShutterBarColor) -> String,
    val sizeName: (IconSizeOption) -> String,
    val themeModeName: (GlassThemeMode) -> String
) {
    companion object {
        fun forLanguage(language: LauncherLanguage): LauncherStrings = when (language) {
            LauncherLanguage.ENGLISH -> English
            LauncherLanguage.HINDI -> Hindi
        }

        private val English = LauncherStrings(
            searchPlaceholder = "Search apps or Play Store...",
            drawerSearchHint = "Search installed or new apps...",
            allApps = "All Apps",
            swipeUpHint = "Swipe up for all apps",
            appsCountLabel = { "$it apps" },
            goodMorning = "Good Morning",
            goodAfternoon = "Good Afternoon",
            goodEvening = "Good Evening",
            goodNight = "Good Night",
            quickCustomize = "Customize Home",
            wallpapers = "Wallpapers",
            launcherSettings = "Launcher Settings",
            createFolder = "New Folder",
            defaultLauncherTitle = "Home Launcher Setup",
            defaultLauncherActive = "Vayu Launcher is active as your default Home screen",
            defaultLauncherInactive = "Tap below to make Vayu Launcher your phone's default Home screen",
            setDefaultButton = "Set Home Launcher",
            changeDefaultButton = "Home App Settings",
            playStoreDownload = "Download Apps",
            searchOnPlayStore = { "Search \"$it\" on Play Store" },
            searchOnWeb = { "Search \"$it\" on Web" },
            noAppsFound = "No installed app matches your search",
            pinToHome = "Pin to Home Screen",
            unpinFromHome = "Remove from Home",
            pinToDock = "Pin to Bottom Dock",
            removeFromDock = "Remove from Dock",
            addToFolder = "Add to Folder",
            hideApp = "Hide App",
            unhideApp = "Unhide App",
            appInfo = "App Info",
            viewInPlayStore = "Open in Play Store",
            uninstallApp = "Uninstall",
            folderNameHint = "Folder name (e.g. Social, Work)",
            create = "Create",
            cancel = "Cancel",
            save = "Save",
            deleteFolder = "Delete Folder",
            renameFolder = "Rename",
            addApps = "Manage Apps",
            emptyFolderHint = "Tap Manage Apps to add shortcuts",
            languageTitle = "App Language",
            layoutSection = "Home & Grid Layout",
            iconStyleSection = "Stylish Icons Studio",
            iconStyleLabel = "Icon Look & Effect",
            shutterSection = "Shutter Bar & Dock Colors",
            shutterTitle = "Control Shutter",
            shutterColorLabel = "Shutter Bar Color",
            shutterOpacityLabel = "Shutter Opacity",
            matchDockColorLabel = "Match Dock & Quick Bar Color",
            openShutterPreview = "Open Shutter Bar",
            shutterPillLabel = "Shutter",
            appearanceSection = "Theme & Appearance",
            privacySection = "Privacy & Management",
            gridColumnsLabel = "Grid Columns",
            iconShapeLabel = "Icon Shape",
            iconSizeLabel = "Icon Size",
            showLabelsLabel = "Show App Labels",
            clock24hLabel = "24-Hour Clock",
            quickControlsLabel = "Quick Control Strip",
            themeModeLabel = "Glass Mode",
            accentColorLabel = "Accent Color",
            hiddenAppsLabel = "Hidden Apps",
            noHiddenApps = "No hidden apps right now",
            resetLayoutLabel = "Reset Home Layout",
            resetLayoutSubtitle = "Restore default pinned apps and dock",
            wallpaperStudioTitle = "Wallpaper Studio",
            curatedWallpapers = "Curated Wallpapers",
            pickFromGallery = "Choose Photo from Gallery",
            pickFromGallerySub = "Uses secure Android Photo Picker",
            applySystemWallpaper = "Also Apply to Phone Wallpaper",
            systemWallpaperApplied = "Phone system wallpaper updated",
            dimmingLabel = "Wallpaper Dimming",
            torchLabel = "Torch",
            wifiLabel = "Wi-Fi",
            bluetoothLabel = "Bluetooth",
            soundLabel = "Sound",
            displayLabel = "Display",
            batteryLabel = "Battery",
            cameraLabel = "Camera",
            systemSettingsLabel = "Phone Settings",
            storeLabel = "Store",
            dockFullMessage = "Dock supports up to 5 apps. Remove one first.",
            categoryName = {
                when (it) {
                    AppCategory.ALL -> "All"
                    AppCategory.RECENT -> "Recent"
                    AppCategory.SOCIAL -> "Social"
                    AppCategory.MEDIA -> "Media"
                    AppCategory.PRODUCTIVITY -> "Work"
                    AppCategory.GAMES -> "Games"
                    AppCategory.TOOLS -> "Tools"
                }
            },
            wallpaperName = {
                when (it) {
                    WallpaperPreset.AURORA -> "Aurora Peaks"
                    WallpaperPreset.DUNES -> "Golden Dunes"
                    WallpaperPreset.PRISM -> "Obsidian Prism"
                    WallpaperPreset.CUSTOM -> "Gallery Photo"
                }
            },
            shapeName = {
                when (it) {
                    IconShapeStyle.SQUIRCLE -> "Squircle"
                    IconShapeStyle.CIRCLE -> "Circle"
                    IconShapeStyle.ROUNDED -> "Rounded"
                    IconShapeStyle.TEARDROP -> "Teardrop"
                    IconShapeStyle.CUT_CORNER -> "Gem Cut"
                }
            },
            iconStyleName = {
                when (it) {
                    IconStylePreset.ORIGINAL -> "Original"
                    IconStylePreset.NEON_GLOW -> "Neon Glow"
                    IconStylePreset.GLASS_FROST -> "Glass Frame"
                    IconStylePreset.MONOCHROME_TINT -> "Themed Tint"
                    IconStylePreset.LUXURY_GOLD -> "Luxury Gold"
                }
            },
            shutterColorName = {
                when (it) {
                    ShutterBarColor.MIDNIGHT -> "Midnight"
                    ShutterBarColor.OCEAN_CYAN -> "Ocean Cyan"
                    ShutterBarColor.ROYAL_INDIGO -> "Royal Indigo"
                    ShutterBarColor.EMERALD_TEAL -> "Emerald"
                    ShutterBarColor.SUNSET_AMBER -> "Sunset Gold"
                    ShutterBarColor.CRIMSON_ROSE -> "Crimson"
                    ShutterBarColor.CARBON_DARK -> "Carbon"
                    ShutterBarColor.FROST_LIGHT -> "Pearl Frost"
                }
            },
            sizeName = {
                when (it) {
                    IconSizeOption.COMPACT -> "Compact"
                    IconSizeOption.STANDARD -> "Standard"
                    IconSizeOption.LARGE -> "Large"
                }
            },
            themeModeName = {
                when (it) {
                    GlassThemeMode.DARK -> "Dark"
                    GlassThemeMode.LIGHT -> "Light"
                    GlassThemeMode.SYSTEM -> "Auto"
                }
            }
        )

        private val Hindi = LauncherStrings(
            searchPlaceholder = "ऐप्स या Play Store खोजें...",
            drawerSearchHint = "इंस्टॉल या नए ऐप्स खोजें...",
            allApps = "सभी ऐप्स",
            swipeUpHint = "सभी ऐप्स के लिए ऊपर स्वाइप करें",
            appsCountLabel = { "$it ऐप्स" },
            goodMorning = "सुप्रभात",
            goodAfternoon = "नमस्कार",
            goodEvening = "शुभ संध्या",
            goodNight = "शुभ रात्रि",
            quickCustomize = "होम स्क्रीन सजाएँ",
            wallpapers = "वॉलपेपर",
            launcherSettings = "लॉन्चर सेटिंग्स",
            createFolder = "नया फ़ोल्डर",
            defaultLauncherTitle = "होम लॉन्चर सेटअप",
            defaultLauncherActive = "Vayu Launcher आपके फ़ोन का मुख्य होम स्क्रीन है",
            defaultLauncherInactive = "नीचे टैप करके इसे अपने फ़ोन का डिफ़ॉल्ट होम लॉन्चर चुनें",
            setDefaultButton = "होम लॉन्चर सेट करें",
            changeDefaultButton = "होम ऐप सेटिंग्स",
            playStoreDownload = "ऐप्स डाउनलोड करें",
            searchOnPlayStore = { "Play Store पर \"$it\" खोजें" },
            searchOnWeb = { "वेब पर \"$it\" खोजें" },
            noAppsFound = "कोई इंस्टॉल ऐप नहीं मिला",
            pinToHome = "होम स्क्रीन पर पिन करें",
            unpinFromHome = "होम स्क्रीन से हटाएँ",
            pinToDock = "नीचे डॉक में जोड़ें",
            removeFromDock = "डॉक से हटाएँ",
            addToFolder = "फ़ोल्डर में जोड़ें",
            hideApp = "ऐप छुपाएँ",
            unhideApp = "ऐप वापस दिखाएँ",
            appInfo = "ऐप की जानकारी",
            viewInPlayStore = "Play Store में खोलें",
            uninstallApp = "अनइंस्टॉल करें",
            folderNameHint = "फ़ोल्डर का नाम (जैसे सोशल, काम)",
            create = "बनाएँ",
            cancel = "रद्द करें",
            save = "सेव करें",
            deleteFolder = "फ़ोल्डर हटाएँ",
            renameFolder = "नाम बदलें",
            addApps = "ऐप्स चुनें",
            emptyFolderHint = "ऐप्स जोड़ने के लिए 'ऐप्स चुनें' दबाएँ",
            languageTitle = "ऐप की भाषा",
            layoutSection = "होम और ग्रिड लेआउट",
            iconStyleSection = "स्टाइलिश आइकन स्टूडियो",
            iconStyleLabel = "आइकन स्टाइल और इफ़ेक्ट",
            shutterSection = "शटर बार और डॉक का रंग",
            shutterTitle = "कंट्रोल शटर बार",
            shutterColorLabel = "शटर बार का रंग चुनें",
            shutterOpacityLabel = "शटर पारदर्शिता",
            matchDockColorLabel = "डॉक और क्विक बार का रंग भी बदलें",
            openShutterPreview = "शटर बार खोलकर देखें",
            shutterPillLabel = "शटर",
            appearanceSection = "थीम और लुक",
            privacySection = "प्राइवेसी और प्रबंधन",
            gridColumnsLabel = "ग्रिड कॉलम",
            iconShapeLabel = "आइकन आकार",
            iconSizeLabel = "आइकन साइज़",
            showLabelsLabel = "ऐप के नाम दिखाएँ",
            clock24hLabel = "24-घंटे की घड़ी",
            quickControlsLabel = "क्विक कंट्रोल बार",
            themeModeLabel = "ग्लास मोड",
            accentColorLabel = "एक्सेंट रंग",
            hiddenAppsLabel = "छुपाए गए ऐप्स",
            noHiddenApps = "अभी कोई ऐप छुपाया नहीं गया है",
            resetLayoutLabel = "लेआउट रीसेट करें",
            resetLayoutSubtitle = "डिफ़ॉल्ट होम ऐप्स और डॉक वापस लाएँ",
            wallpaperStudioTitle = "वॉलपेपर स्टूडियो",
            curatedWallpapers = "चुनिंदा वॉलपेपर",
            pickFromGallery = "गैलरी से फ़ोटो चुनें",
            pickFromGallerySub = "सुरक्षित Android Photo Picker द्वारा",
            applySystemWallpaper = "फ़ोन के वॉलपेपर पर भी लगाएँ",
            systemWallpaperApplied = "फ़ोन का वॉलपेपर बदल गया है",
            dimmingLabel = "वॉलपेपर डिमिंग",
            torchLabel = "टॉर्च",
            wifiLabel = "वाई-फ़ाई",
            bluetoothLabel = "ब्लूटूथ",
            soundLabel = "साउंड",
            displayLabel = "डिस्प्ले",
            batteryLabel = "बैटरी",
            cameraLabel = "कैमरा",
            systemSettingsLabel = "फ़ोन सेटिंग्स",
            storeLabel = "स्टोर",
            dockFullMessage = "डॉक में अधिकतम 5 ऐप्स रख सकते हैं। पहले एक हटाएँ।",
            categoryName = {
                when (it) {
                    AppCategory.ALL -> "सभी"
                    AppCategory.RECENT -> "हालिया"
                    AppCategory.SOCIAL -> "सोशल"
                    AppCategory.MEDIA -> "मीडिया"
                    AppCategory.PRODUCTIVITY -> "काम"
                    AppCategory.GAMES -> "गेम्स"
                    AppCategory.TOOLS -> "टूल्स"
                }
            },
            wallpaperName = {
                when (it) {
                    WallpaperPreset.AURORA -> "ऑरोरा शिखर"
                    WallpaperPreset.DUNES -> "सुनहरे टीले"
                    WallpaperPreset.PRISM -> "ऑब्सीडियन प्रिज्म"
                    WallpaperPreset.CUSTOM -> "गैलरी फ़ोटो"
                }
            },
            shapeName = {
                when (it) {
                    IconShapeStyle.SQUIRCLE -> "स्क्वरकल"
                    IconShapeStyle.CIRCLE -> "गोल"
                    IconShapeStyle.ROUNDED -> "गोलाकार"
                    IconShapeStyle.TEARDROP -> "बूँद"
                    IconShapeStyle.CUT_CORNER -> "हीरा कट"
                }
            },
            iconStyleName = {
                when (it) {
                    IconStylePreset.ORIGINAL -> "सामान्य"
                    IconStylePreset.NEON_GLOW -> "निऑन ग्लो"
                    IconStylePreset.GLASS_FROST -> "ग्लास फ्रेम"
                    IconStylePreset.MONOCHROME_TINT -> "थीम टिंट"
                    IconStylePreset.LUXURY_GOLD -> "रॉयल गोल्ड"
                }
            },
            shutterColorName = {
                when (it) {
                    ShutterBarColor.MIDNIGHT -> "मिडनाइट"
                    ShutterBarColor.OCEAN_CYAN -> "नीला सियान"
                    ShutterBarColor.ROYAL_INDIGO -> "रॉयल इंडिगो"
                    ShutterBarColor.EMERALD_TEAL -> "हरा एमराल्ड"
                    ShutterBarColor.SUNSET_AMBER -> "सुनहरा"
                    ShutterBarColor.CRIMSON_ROSE -> "रूबी लाल"
                    ShutterBarColor.CARBON_DARK -> "कार्बन ब्लैक"
                    ShutterBarColor.FROST_LIGHT -> "मोती सफ़ेद"
                }
            },
            sizeName = {
                when (it) {
                    IconSizeOption.COMPACT -> "छोटा"
                    IconSizeOption.STANDARD -> "सामान्य"
                    IconSizeOption.LARGE -> "बड़ा"
                }
            },
            themeModeName = {
                when (it) {
                    GlassThemeMode.DARK -> "डार्क"
                    GlassThemeMode.LIGHT -> "लाइट"
                    GlassThemeMode.SYSTEM -> "ऑटो"
                }
            }
        )
    }
}
