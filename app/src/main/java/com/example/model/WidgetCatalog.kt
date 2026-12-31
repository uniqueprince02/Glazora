package com.example.model

import androidx.compose.runtime.Immutable

enum class WidgetCategory(val label: String) {
    ALL("All"),
    CLOCKS("Clocks"),
    TOOLS("Tools"),
    MEDIA("Media"),
    SYSTEM("System"),
    PHOTOS("Photos"),
    FAVORITES("Favorites")
}

enum class WidgetType(val displayName: String, val category: WidgetCategory) {
    DIGITAL_CLOCK("Digital Clock", WidgetCategory.CLOCKS),
    ANALOG_CLOCK("Analog Clock", WidgetCategory.CLOCKS),
    QUICK_TOOLS("Quick Tools", WidgetCategory.TOOLS),
    SEARCH_BAR("Search Bar", WidgetCategory.TOOLS),
    MUSIC_PLAYER("Music Player", WidgetCategory.MEDIA),
    PHOTO("Photo", WidgetCategory.PHOTOS),
    NET_SPEED("Net Speed", WidgetCategory.SYSTEM),
    DATA_USAGE("Data Usage", WidgetCategory.SYSTEM),
    BATTERY("Battery", WidgetCategory.SYSTEM),
    CALENDAR("Calendar", WidgetCategory.CLOCKS),
    YEAR_PROGRESS("Year Progress", WidgetCategory.CLOCKS),
    DEVICE_INFO("Device Info", WidgetCategory.SYSTEM),
    APP_DOCK("App Dock", WidgetCategory.TOOLS),
    NOTE_CHECKLIST("Note & Tasks", WidgetCategory.TOOLS),
    DAY_COUNTER("Day Counter", WidgetCategory.CLOCKS),
    CALCULATOR("Calculator", WidgetCategory.TOOLS),
    FAV_CONTACTS("Fav Contacts", WidgetCategory.TOOLS),
    BATTERY_CELLS("Battery Style", WidgetCategory.SYSTEM),
    WORLD_CLOCK("World Clock", WidgetCategory.CLOCKS),
    NEXT_ALARM("Next Alarm", WidgetCategory.CLOCKS),
    MONTH_GRID("Month Grid", WidgetCategory.CLOCKS),
    DATE_CARDS("Date Cards", WidgetCategory.CLOCKS),
    BATTERY_DOTS("Battery Dots", WidgetCategory.SYSTEM),
    MEMORY_RAM("Memory", WidgetCategory.SYSTEM),
    STORAGE("Storage", WidgetCategory.SYSTEM),
    UPTIME("Uptime", WidgetCategory.SYSTEM),
    SCREEN_TIME("Screen Time", WidgetCategory.SYSTEM),
    STEP_COUNTER("Step Counter", WidgetCategory.SYSTEM),
    VOLUME_CONTROL("Volume", WidgetCategory.TOOLS),
    SOUND_MODE("Sound Mode", WidgetCategory.TOOLS),
    TORCH_CONTROL("Torch", WidgetCategory.TOOLS),
    WIFI_CONTROL("Wi-Fi", WidgetCategory.TOOLS),
    BLUETOOTH_CONTROL("Bluetooth", WidgetCategory.TOOLS),
    MOBILE_DATA("Mobile Data", WidgetCategory.TOOLS),
    DARK_MODE("Dark Mode", WidgetCategory.TOOLS),
    MUSIC_STUDIO("Now Playing", WidgetCategory.MEDIA),
    APP_FOLDER("App Folder", WidgetCategory.TOOLS),
    AI_SHORTCUTS("AI Shortcuts", WidgetCategory.TOOLS),
    SEARCH_LENS("Smart Search", WidgetCategory.TOOLS)
}

enum class WidgetSizePreset(val label: String, val spanX: Int, val spanY: Int) {
    SIZE_1X1("1×1", 1, 1),
    SIZE_2X1("2×1", 2, 1),
    SIZE_2X2("2×2", 2, 2),
    SIZE_4X1("4×1", 4, 1),
    SIZE_4X2("4×2", 4, 2),
    SIZE_4X4("4×4", 4, 4)
}

@Immutable
data class WidgetDesign(
    val id: String,
    val title: String,
    val subtitle: String,
    val type: WidgetType,
    val variantIndex: Int, // 0, 1, 2
    val isFree: Boolean,
    val defaultSize: WidgetSizePreset,
    val permissionNote: String? = null,
    val accentHex: Long,
    val isNewlyAdded: Boolean = false
)

object WidgetCatalog {
    val allDesigns: List<WidgetDesign> = listOf(
        // Digital Clock (3)
        WidgetDesign(
            id = "digital_clock_horizon",
            title = "Horizon Split",
            subtitle = "Bold 12/24h frosted readout with live date pill",
            type = WidgetType.DIGITAL_CLOCK,
            variantIndex = 0,
            isFree = true,
            defaultSize = WidgetSizePreset.SIZE_4X2,
            accentHex = 0xFF67E8F9
        ),
        WidgetDesign(
            id = "digital_clock_aura",
            title = "Aura Stack",
            subtitle = "Stacked editorial hours & glowing minute bar",
            type = WidgetType.DIGITAL_CLOCK,
            variantIndex = 1,
            isFree = false,
            defaultSize = WidgetSizePreset.SIZE_2X2,
            accentHex = 0xFFA5B4FC
        ),
        WidgetDesign(
            id = "digital_clock_capsule",
            title = "Chrono Capsule",
            subtitle = "Compact monospace bar with day indicator",
            type = WidgetType.DIGITAL_CLOCK,
            variantIndex = 2,
            isFree = false,
            defaultSize = WidgetSizePreset.SIZE_4X1,
            accentHex = 0xFF5EEAD4
        ),

        // Analog Clock (3)
        WidgetDesign(
            id = "analog_clock_frost",
            title = "Minimal Frost",
            subtitle = "Clean translucent dial with sweeping luminous hand",
            type = WidgetType.ANALOG_CLOCK,
            variantIndex = 0,
            isFree = true,
            defaultSize = WidgetSizePreset.SIZE_2X2,
            accentHex = 0xFFBAE6FD
        ),
        WidgetDesign(
            id = "analog_clock_obsidian",
            title = "Obsidian Chrono",
            subtitle = "Gold bezel indices on smoked liquid glass",
            type = WidgetType.ANALOG_CLOCK,
            variantIndex = 1,
            isFree = false,
            defaultSize = WidgetSizePreset.SIZE_2X2,
            accentHex = 0xFFE9C96F
        ),
        WidgetDesign(
            id = "analog_clock_prism",
            title = "Prism Ticks",
            subtitle = "Rounded glass square dial with neon batons",
            type = WidgetType.ANALOG_CLOCK,
            variantIndex = 2,
            isFree = false,
            defaultSize = WidgetSizePreset.SIZE_2X2,
            accentHex = 0xFFC4B5FD
        ),

        // Quick Tools (3)
        WidgetDesign(
            id = "quick_tools_bar",
            title = "Control Bar",
            subtitle = "Torch toggle + Wi-Fi, Bluetooth, Data & Aeroplane",
            type = WidgetType.QUICK_TOOLS,
            variantIndex = 0,
            isFree = true,
            defaultSize = WidgetSizePreset.SIZE_4X1,
            permissionNote = "Torch toggles directly; system panels open for radio switches",
            accentHex = 0xFF38BDF8
        ),
        WidgetDesign(
            id = "quick_tools_bento",
            title = "Bento Glass Grid",
            subtitle = "2×2 glossy status tiles with live labels",
            type = WidgetType.QUICK_TOOLS,
            variantIndex = 1,
            isFree = false,
            defaultSize = WidgetSizePreset.SIZE_2X2,
            permissionNote = "Torch toggles directly; system panels open for radio switches",
            accentHex = 0xFF34D399
        ),
        WidgetDesign(
            id = "quick_tools_solo",
            title = "Solo Action Pill",
            subtitle = "Focused single-tap glass button for torch or Wi-Fi",
            type = WidgetType.QUICK_TOOLS,
            variantIndex = 2,
            isFree = false,
            defaultSize = WidgetSizePreset.SIZE_1X1,
            permissionNote = "Torch auto-hides on devices without flash hardware",
            accentHex = 0xFFFBBF24
        ),

        // Search Bar (3)
        WidgetDesign(
            id = "search_bar_liquid",
            title = "Liquid Pill",
            subtitle = "Sleek frosted web search with voice shortcut",
            type = WidgetType.SEARCH_BAR,
            variantIndex = 0,
            isFree = true,
            defaultSize = WidgetSizePreset.SIZE_4X1,
            accentHex = 0xFF7DD3FC
        ),
        WidgetDesign(
            id = "search_bar_dock",
            title = "Aura Dock",
            subtitle = "Split glass search bar with glowing mic orb",
            type = WidgetType.SEARCH_BAR,
            variantIndex = 1,
            isFree = false,
            defaultSize = WidgetSizePreset.SIZE_4X1,
            accentHex = 0xFFC4B5FD
        ),
        WidgetDesign(
            id = "search_bar_minimal",
            title = "Hairline Frame",
            subtitle = "Ultra-thin crystal border with crisp typography",
            type = WidgetType.SEARCH_BAR,
            variantIndex = 2,
            isFree = false,
            defaultSize = WidgetSizePreset.SIZE_4X1,
            accentHex = 0xFF5EEAD4
        ),

        // Music Player (3)
        WidgetDesign(
            id = "music_album_frost",
            title = "Album Frost",
            subtitle = "Artwork panel with play, pause, next & previous",
            type = WidgetType.MUSIC_PLAYER,
            variantIndex = 0,
            isFree = true,
            defaultSize = WidgetSizePreset.SIZE_4X2,
            permissionNote = "Requires Notification Access when added",
            accentHex = 0xFFF472B6
        ),
        WidgetDesign(
            id = "music_vinyl_glass",
            title = "Vinyl Disc Glass",
            subtitle = "Circular record artwork framed in translucent glass",
            type = WidgetType.MUSIC_PLAYER,
            variantIndex = 1,
            isFree = false,
            defaultSize = WidgetSizePreset.SIZE_2X2,
            permissionNote = "Requires Notification Access when added",
            accentHex = 0xFFA5B4FC
        ),
        WidgetDesign(
            id = "music_compact_wave",
            title = "Mini Wave Bar",
            subtitle = "Slim playback strip with equalizer visual",
            type = WidgetType.MUSIC_PLAYER,
            variantIndex = 2,
            isFree = false,
            defaultSize = WidgetSizePreset.SIZE_4X1,
            permissionNote = "Requires Notification Access when added",
            accentHex = 0xFF38BDF8
        ),

        // Photo (3)
        WidgetDesign(
            id = "photo_polaroid",
            title = "Crystal Frame",
            subtitle = "Single photo inside a luminous frosted bezel",
            type = WidgetType.PHOTO,
            variantIndex = 0,
            isFree = true,
            defaultSize = WidgetSizePreset.SIZE_2X2,
            permissionNote = "Uses Android Photo Picker — zero storage permission",
            accentHex = 0xFFF9A8D4
        ),
        WidgetDesign(
            id = "photo_bleed",
            title = "Edge-to-Edge Lens",
            subtitle = "Full glass card with delicate top specular sheen",
            type = WidgetType.PHOTO,
            variantIndex = 1,
            isFree = false,
            defaultSize = WidgetSizePreset.SIZE_4X2,
            permissionNote = "Uses Android Photo Picker — zero storage permission",
            accentHex = 0xFF7DD3FC
        ),
        WidgetDesign(
            id = "photo_slideshow",
            title = "Memory Stack",
            subtitle = "Layered glass photo deck for slideshow rotation",
            type = WidgetType.PHOTO,
            variantIndex = 2,
            isFree = false,
            defaultSize = WidgetSizePreset.SIZE_2X2,
            permissionNote = "Uses Android Photo Picker — zero storage permission",
            accentHex = 0xFFE9C96F
        ),

        // Net Speed (3)
        WidgetDesign(
            id = "net_speed_dual",
            title = "Dual Velocity",
            subtitle = "Live download & upload telemetry in monospace",
            type = WidgetType.NET_SPEED,
            variantIndex = 0,
            isFree = true,
            defaultSize = WidgetSizePreset.SIZE_2X1,
            permissionNote = "Optional low-power foreground monitor service",
            accentHex = 0xFF34D399
        ),
        WidgetDesign(
            id = "net_speed_badge",
            title = "Pulse Badge",
            subtitle = "Stacked 1×1 speed capsule with live status dot",
            type = WidgetType.NET_SPEED,
            variantIndex = 1,
            isFree = false,
            defaultSize = WidgetSizePreset.SIZE_1X1,
            permissionNote = "Optional low-power foreground monitor service",
            accentHex = 0xFF67E8F9
        ),
        WidgetDesign(
            id = "net_speed_sparkline",
            title = "Wave Telemetry",
            subtitle = "Throughput chart styled on smoked glass",
            type = WidgetType.NET_SPEED,
            variantIndex = 2,
            isFree = false,
            defaultSize = WidgetSizePreset.SIZE_4X1,
            permissionNote = "Optional low-power foreground monitor service",
            accentHex = 0xFFA5B4FC
        ),

        // Data Usage (3)
        WidgetDesign(
            id = "data_usage_ring",
            title = "Quota Rings",
            subtitle = "Today & monthly consumption with circular rings",
            type = WidgetType.DATA_USAGE,
            variantIndex = 0,
            isFree = true,
            defaultSize = WidgetSizePreset.SIZE_2X2,
            permissionNote = "Requires Usage Access when added",
            accentHex = 0xFF38BDF8
        ),
        WidgetDesign(
            id = "data_usage_bars",
            title = "Split Meter",
            subtitle = "Horizontal daily vs. monthly frosted progress bars",
            type = WidgetType.DATA_USAGE,
            variantIndex = 1,
            isFree = false,
            defaultSize = WidgetSizePreset.SIZE_4X1,
            permissionNote = "Requires Usage Access when added",
            accentHex = 0xFF5EEAD4
        ),
        WidgetDesign(
            id = "data_usage_card",
            title = "Ledger Tile",
            subtitle = "Crisp editorial breakdown with mobile/Wi-Fi split",
            type = WidgetType.DATA_USAGE,
            variantIndex = 2,
            isFree = false,
            defaultSize = WidgetSizePreset.SIZE_2X2,
            permissionNote = "Requires Usage Access when added",
            accentHex = 0xFFC4B5FD
        ),

        // Battery (3)
        WidgetDesign(
            id = "battery_liquid",
            title = "Liquid Gauge",
            subtitle = "Real device level with animated glass sheen bar",
            type = WidgetType.BATTERY,
            variantIndex = 0,
            isFree = true,
            defaultSize = WidgetSizePreset.SIZE_2X1,
            accentHex = 0xFF34D399
        ),
        WidgetDesign(
            id = "battery_ring",
            title = "Orbital Ring",
            subtitle = "Circular percentage dial with charging indicator",
            type = WidgetType.BATTERY,
            variantIndex = 1,
            isFree = false,
            defaultSize = WidgetSizePreset.SIZE_2X2,
            accentHex = 0xFF67E8F9
        ),
        WidgetDesign(
            id = "battery_minimal",
            title = "Core Percent",
            subtitle = "Compact 1×1 power readout for tight grids",
            type = WidgetType.BATTERY,
            variantIndex = 2,
            isFree = false,
            defaultSize = WidgetSizePreset.SIZE_1X1,
            accentHex = 0xFFFBBF24
        ),

        // Calendar / Date (3)
        WidgetDesign(
            id = "calendar_day_card",
            title = "Day Glass",
            subtitle = "Bold day numeral, weekday badge & month header",
            type = WidgetType.CALENDAR,
            variantIndex = 0,
            isFree = true,
            defaultSize = WidgetSizePreset.SIZE_2X2,
            accentHex = 0xFFFB7185
        ),
        WidgetDesign(
            id = "calendar_month_grid",
            title = "Mini Month",
            subtitle = "Compact frosted calendar grid with today highlight",
            type = WidgetType.CALENDAR,
            variantIndex = 1,
            isFree = false,
            defaultSize = WidgetSizePreset.SIZE_4X2,
            accentHex = 0xFF93C5FD
        ),
        WidgetDesign(
            id = "calendar_strip",
            title = "Week Strip",
            subtitle = "Horizontal 7-day pill ribbon on crystal glass",
            type = WidgetType.CALENDAR,
            variantIndex = 2,
            isFree = false,
            defaultSize = WidgetSizePreset.SIZE_4X1,
            accentHex = 0xFFE9C96F
        ),

        // Year Progress (3 - Newly Added)
        WidgetDesign(
            id = "year_progress_horizon",
            title = "Year Horizon",
            subtitle = "Live year percentage, days elapsed & remaining bar",
            type = WidgetType.YEAR_PROGRESS,
            variantIndex = 0,
            isFree = true,
            defaultSize = WidgetSizePreset.SIZE_4X2,
            accentHex = 0xFF67E8F9,
            isNewlyAdded = true
        ),
        WidgetDesign(
            id = "year_progress_matrix",
            title = "Day Matrix",
            subtitle = "Luminous dot grid tracking every week of the year",
            type = WidgetType.YEAR_PROGRESS,
            variantIndex = 1,
            isFree = false,
            defaultSize = WidgetSizePreset.SIZE_2X2,
            accentHex = 0xFFA5B4FC,
            isNewlyAdded = true
        ),
        WidgetDesign(
            id = "year_progress_ring",
            title = "Annual Ring",
            subtitle = "Orbital progress ring with exact days remaining",
            type = WidgetType.YEAR_PROGRESS,
            variantIndex = 2,
            isFree = false,
            defaultSize = WidgetSizePreset.SIZE_2X2,
            accentHex = 0xFF5EEAD4,
            isNewlyAdded = true
        ),

        // Device Info (3 - Newly Added)
        WidgetDesign(
            id = "device_info_pulse",
            title = "System Pulse",
            subtitle = "Live RAM, storage meters, model & Android version",
            type = WidgetType.DEVICE_INFO,
            variantIndex = 0,
            isFree = true,
            defaultSize = WidgetSizePreset.SIZE_4X2,
            accentHex = 0xFF34D399,
            isNewlyAdded = true
        ),
        WidgetDesign(
            id = "device_info_meters",
            title = "Memory & Storage",
            subtitle = "Compact dual RAM and internal storage gauges",
            type = WidgetType.DEVICE_INFO,
            variantIndex = 1,
            isFree = false,
            defaultSize = WidgetSizePreset.SIZE_2X2,
            accentHex = 0xFF38BDF8,
            isNewlyAdded = true
        ),
        WidgetDesign(
            id = "device_info_badge",
            title = "Device Badge",
            subtitle = "Sleek model nameplate with free RAM readout",
            type = WidgetType.DEVICE_INFO,
            variantIndex = 2,
            isFree = false,
            defaultSize = WidgetSizePreset.SIZE_2X1,
            accentHex = 0xFFC4B5FD,
            isNewlyAdded = true
        ),

        // Phase 3: App Shortcut Dock (2 designs, up to 6 apps)
        WidgetDesign(
            id = "app_dock_glass_bar",
            title = "Dock Strip",
            subtitle = "Pick up to 6 favourite apps in a translucent launcher bar",
            type = WidgetType.APP_DOCK,
            variantIndex = 0,
            isFree = true,
            defaultSize = WidgetSizePreset.SIZE_4X1,
            accentHex = 0xFF67E8F9,
            isNewlyAdded = true
        ),
        WidgetDesign(
            id = "app_dock_grid",
            title = "App Matrix",
            subtitle = "2×3 rounded glass app grid with quick-launch labels",
            type = WidgetType.APP_DOCK,
            variantIndex = 1,
            isFree = false,
            defaultSize = WidgetSizePreset.SIZE_4X2,
            accentHex = 0xFFA5B4FC,
            isNewlyAdded = true
        ),

        // Phase 3: Note & Checklist (2 designs, popup edit + tick from widget)
        WidgetDesign(
            id = "note_glass_pad",
            title = "Glass Note",
            subtitle = "Quick frosted note card — tap anytime to edit in a popup",
            type = WidgetType.NOTE_CHECKLIST,
            variantIndex = 0,
            isFree = true,
            defaultSize = WidgetSizePreset.SIZE_2X2,
            accentHex = 0xFFE9C96F,
            isNewlyAdded = true
        ),
        WidgetDesign(
            id = "note_checklist_card",
            title = "Task Check",
            subtitle = "Interactive checklist — tick tasks right from your home screen",
            type = WidgetType.NOTE_CHECKLIST,
            variantIndex = 1,
            isFree = false,
            defaultSize = WidgetSizePreset.SIZE_4X2,
            accentHex = 0xFF34D399,
            isNewlyAdded = true
        ),

        // Phase 3: Day Counter (2 designs, days since or until date)
        WidgetDesign(
            id = "day_counter_milestone",
            title = "Milestone Card",
            subtitle = "Count days until or since any important date",
            type = WidgetType.DAY_COUNTER,
            variantIndex = 0,
            isFree = true,
            defaultSize = WidgetSizePreset.SIZE_2X2,
            accentHex = 0xFFFB7185,
            isNewlyAdded = true
        ),
        WidgetDesign(
            id = "day_counter_ribbon",
            title = "Date Horizon",
            subtitle = "Sleek horizontal countdown strip with target date badge",
            type = WidgetType.DAY_COUNTER,
            variantIndex = 1,
            isFree = false,
            defaultSize = WidgetSizePreset.SIZE_4X1,
            accentHex = 0xFF93C5FD,
            isNewlyAdded = true
        ),

        // Phase 3: Calculator (2 designs, interactive keypad)
        WidgetDesign(
            id = "calc_glass_pad",
            title = "Glass Calc",
            subtitle = "Working calculator keypad directly on your home screen",
            type = WidgetType.CALCULATOR,
            variantIndex = 0,
            isFree = true,
            defaultSize = WidgetSizePreset.SIZE_4X4,
            accentHex = 0xFF38BDF8,
            isNewlyAdded = true
        ),
        WidgetDesign(
            id = "calc_compact_mini",
            title = "Pocket Calc",
            subtitle = "Compact smoked-glass keypad for quick daily math",
            type = WidgetType.CALCULATOR,
            variantIndex = 1,
            isFree = false,
            defaultSize = WidgetSizePreset.SIZE_2X2,
            accentHex = 0xFFC4B5FD,
            isNewlyAdded = true
        ),

        // Phase 3: Favourite Contacts (2 designs, system picker, dialer only)
        WidgetDesign(
            id = "contacts_row",
            title = "Dial Strip",
            subtitle = "Quick-dial favourites via system picker — opens dialer only",
            type = WidgetType.FAV_CONTACTS,
            variantIndex = 0,
            isFree = true,
            defaultSize = WidgetSizePreset.SIZE_4X1,
            permissionNote = "Uses Android Contact Picker — zero contacts permission needed",
            accentHex = 0xFF5EEAD4,
            isNewlyAdded = true
        ),
        WidgetDesign(
            id = "contacts_grid",
            title = "Quick Dial Grid",
            subtitle = "2×2 glass avatar cards that open the phone dialer",
            type = WidgetType.FAV_CONTACTS,
            variantIndex = 1,
            isFree = false,
            defaultSize = WidgetSizePreset.SIZE_2X2,
            permissionNote = "Uses Android Contact Picker — zero contacts permission needed",
            accentHex = 0xFFF9A8D4,
            isNewlyAdded = true
        ),

        // Phase 3: Battery Ring & Battery Cells (2 designs, real battery state)
        WidgetDesign(
            id = "battery_style_ring",
            title = "Aura Ring",
            subtitle = "Glowing circular charge gauge with live charging state",
            type = WidgetType.BATTERY_CELLS,
            variantIndex = 0,
            isFree = true,
            defaultSize = WidgetSizePreset.SIZE_2X2,
            accentHex = 0xFF34D399,
            isNewlyAdded = true
        ),
        WidgetDesign(
            id = "battery_style_cells",
            title = "Power Cells",
            subtitle = "Segmented glass power cells reflecting real battery level",
            type = WidgetType.BATTERY_CELLS,
            variantIndex = 1,
            isFree = false,
            defaultSize = WidgetSizePreset.SIZE_4X1,
            accentHex = 0xFF67E8F9,
            isNewlyAdded = true
        ),

        // Phase A: World Clock (2 designs, live TextClock with real timeZone)
        WidgetDesign(
            id = "world_clock_duo",
            title = "Dual Horizons",
            subtitle = "Live two-city clock using native TextClock and real time zones",
            type = WidgetType.WORLD_CLOCK,
            variantIndex = 0,
            isFree = true,
            defaultSize = WidgetSizePreset.SIZE_4X2,
            accentHex = 0xFF67E8F9,
            isNewlyAdded = true
        ),
        WidgetDesign(
            id = "world_clock_atlas",
            title = "Atlas Strip",
            subtitle = "Three-city live world time board with UTC offset tags",
            type = WidgetType.WORLD_CLOCK,
            variantIndex = 1,
            isFree = false,
            defaultSize = WidgetSizePreset.SIZE_4X2,
            accentHex = 0xFFA5B4FC,
            isNewlyAdded = true
        ),

        // Phase A: Next Alarm (2 designs, real AlarmManager.nextAlarmClock)
        WidgetDesign(
            id = "next_alarm_pulse",
            title = "Alarm Pulse",
            subtitle = "Shows your real next alarm and live countdown; tap to edit",
            type = WidgetType.NEXT_ALARM,
            variantIndex = 0,
            isFree = true,
            defaultSize = WidgetSizePreset.SIZE_2X1,
            accentHex = 0xFF34D399,
            isNewlyAdded = true
        ),
        WidgetDesign(
            id = "next_alarm_beacon",
            title = "Wake Beacon",
            subtitle = "Next alarm readout paired with a live TextClock dial",
            type = WidgetType.NEXT_ALARM,
            variantIndex = 1,
            isFree = false,
            defaultSize = WidgetSizePreset.SIZE_2X2,
            accentHex = 0xFFE9C96F,
            isNewlyAdded = true
        ),

        // Phase A: Month Grid (2 designs, real current month matrix)
        WidgetDesign(
            id = "month_grid_glass",
            title = "Month Matrix",
            subtitle = "Full current-month grid with today highlighted in your accent",
            type = WidgetType.MONTH_GRID,
            variantIndex = 0,
            isFree = true,
            defaultSize = WidgetSizePreset.SIZE_4X2,
            accentHex = 0xFF67E8F9,
            isNewlyAdded = true
        ),
        WidgetDesign(
            id = "month_grid_agenda",
            title = "Focus Month",
            subtitle = "Spacious month board with day-of-year badge and weekend tint",
            type = WidgetType.MONTH_GRID,
            variantIndex = 1,
            isFree = false,
            defaultSize = WidgetSizePreset.SIZE_4X4,
            accentHex = 0xFFA855F7,
            isNewlyAdded = true
        ),

        // Phase A: Date Cards (2 designs, live weekday/day/month decks)
        WidgetDesign(
            id = "date_cards_split",
            title = "Split Folio",
            subtitle = "Layered flip-style day, month, and weekday glass card",
            type = WidgetType.DATE_CARDS,
            variantIndex = 0,
            isFree = true,
            defaultSize = WidgetSizePreset.SIZE_2X2,
            accentHex = 0xFFF9A8D4,
            isNewlyAdded = true
        ),
        WidgetDesign(
            id = "date_cards_ribbon",
            title = "Week Strip",
            subtitle = "Live 7-day horizontal ribbon highlighting today's date",
            type = WidgetType.DATE_CARDS,
            variantIndex = 1,
            isFree = false,
            defaultSize = WidgetSizePreset.SIZE_4X1,
            accentHex = 0xFF60A5FA,
            isNewlyAdded = true
        ),

        // Phase B: Battery Dots & Bars (2 designs, real charge state/temp/source)
        WidgetDesign(
            id = "battery_dots_matrix",
            title = "Dot Matrix",
            subtitle = "12 glowing battery LED dots with live charging state",
            type = WidgetType.BATTERY_DOTS,
            variantIndex = 0,
            isFree = true,
            defaultSize = WidgetSizePreset.SIZE_4X1,
            accentHex = 0xFF34D399,
            isNewlyAdded = true
        ),
        WidgetDesign(
            id = "battery_dots_bars",
            title = "Volt Bars",
            subtitle = "Vertical power bars with live battery temperature and source",
            type = WidgetType.BATTERY_DOTS,
            variantIndex = 1,
            isFree = false,
            defaultSize = WidgetSizePreset.SIZE_4X2,
            accentHex = 0xFF67E8F9,
            isNewlyAdded = true
        ),

        // Phase B: Memory (RAM) (2 designs, real ActivityManager.MemoryInfo)
        WidgetDesign(
            id = "memory_ram_gauge",
            title = "RAM Gauge",
            subtitle = "Circular memory load arc showing live used and total GB",
            type = WidgetType.MEMORY_RAM,
            variantIndex = 0,
            isFree = true,
            defaultSize = WidgetSizePreset.SIZE_2X2,
            accentHex = 0xFFA5B4FC,
            isNewlyAdded = true
        ),
        WidgetDesign(
            id = "memory_ram_strip",
            title = "Memory Strip",
            subtitle = "Sleek horizontal RAM bar with real available memory readout",
            type = WidgetType.MEMORY_RAM,
            variantIndex = 1,
            isFree = false,
            defaultSize = WidgetSizePreset.SIZE_4X1,
            accentHex = 0xFF67E8F9,
            isNewlyAdded = true
        ),

        // Phase B: Storage (2 designs, real StatFs internal storage)
        WidgetDesign(
            id = "storage_disk_arc",
            title = "Disk Arc",
            subtitle = "Real internal storage ring with used and free space in GB",
            type = WidgetType.STORAGE,
            variantIndex = 0,
            isFree = true,
            defaultSize = WidgetSizePreset.SIZE_2X2,
            accentHex = 0xFF34D399,
            isNewlyAdded = true
        ),
        WidgetDesign(
            id = "storage_vault_bar",
            title = "Vault Strip",
            subtitle = "Segmented storage bar tracking free capacity at a glance",
            type = WidgetType.STORAGE,
            variantIndex = 1,
            isFree = false,
            defaultSize = WidgetSizePreset.SIZE_4X1,
            accentHex = 0xFFE9C96F,
            isNewlyAdded = true
        ),

        // Phase B: Uptime (2 designs, real SystemClock elapsedRealtime)
        WidgetDesign(
            id = "uptime_session",
            title = "Session Clock",
            subtitle = "Live days, hours, and minutes running since last reboot",
            type = WidgetType.UPTIME,
            variantIndex = 0,
            isFree = true,
            defaultSize = WidgetSizePreset.SIZE_2X1,
            accentHex = 0xFF60A5FA,
            isNewlyAdded = true
        ),
        WidgetDesign(
            id = "uptime_pulse",
            title = "Active Pulse",
            subtitle = "Total uptime paired with real screen-awake ratio ring",
            type = WidgetType.UPTIME,
            variantIndex = 1,
            isFree = false,
            defaultSize = WidgetSizePreset.SIZE_2X2,
            accentHex = 0xFFA855F7,
            isNewlyAdded = true
        ),

        // Phase B: Screen Time (2 designs, real UsageStatsManager or "Tap to allow")
        WidgetDesign(
            id = "screen_time_focus",
            title = "Today Focus",
            subtitle = "Real screen time total today; shows Tap to allow until granted",
            type = WidgetType.SCREEN_TIME,
            variantIndex = 0,
            isFree = true,
            defaultSize = WidgetSizePreset.SIZE_2X2,
            permissionNote = "Requires Usage Access — shows Tap to allow if missing",
            accentHex = 0xFFF9A8D4,
            isNewlyAdded = true
        ),
        WidgetDesign(
            id = "screen_time_apps",
            title = "Top Apps",
            subtitle = "Top 3 apps used today with live foreground duration bars",
            type = WidgetType.SCREEN_TIME,
            variantIndex = 1,
            isFree = false,
            defaultSize = WidgetSizePreset.SIZE_4X2,
            permissionNote = "Requires Usage Access — shows Tap to allow if missing",
            accentHex = 0xFF67E8F9,
            isNewlyAdded = true
        ),

        // Phase B: Step Counter (2 designs, real TYPE_STEP_COUNTER or "Tap to allow")
        WidgetDesign(
            id = "step_counter_ring",
            title = "Pace Ring",
            subtitle = "Real hardware step count with an 8,000-step daily ring",
            type = WidgetType.STEP_COUNTER,
            variantIndex = 0,
            isFree = true,
            defaultSize = WidgetSizePreset.SIZE_2X2,
            permissionNote = "Requires Physical Activity — shows Tap to allow if missing",
            accentHex = 0xFF34D399,
            isNewlyAdded = true
        ),
        WidgetDesign(
            id = "step_counter_strip",
            title = "Stride Strip",
            subtitle = "Compact step progress strip with live remaining count",
            type = WidgetType.STEP_COUNTER,
            variantIndex = 1,
            isFree = false,
            defaultSize = WidgetSizePreset.SIZE_4X1,
            permissionNote = "Requires Physical Activity — shows Tap to allow if missing",
            accentHex = 0xFFE9C96F,
            isNewlyAdded = true
        ),

        // Phase C: Volume (2 designs, real AudioManager levels + tap to adjust)
        WidgetDesign(
            id = "volume_bars_card",
            title = "Volume Bars",
            subtitle = "Live Media, Ring, Alarm & Notification meters; tap to step volume",
            type = WidgetType.VOLUME_CONTROL,
            variantIndex = 0,
            isFree = true,
            defaultSize = WidgetSizePreset.SIZE_4X2,
            accentHex = 0xFF38BDF8,
            isNewlyAdded = true
        ),
        WidgetDesign(
            id = "volume_media_strip",
            title = "Media Slider",
            subtitle = "Compact media volume meter with real level percentage",
            type = WidgetType.VOLUME_CONTROL,
            variantIndex = 1,
            isFree = false,
            defaultSize = WidgetSizePreset.SIZE_4X1,
            accentHex = 0xFFA5B4FC,
            isNewlyAdded = true
        ),

        // Phase C: Sound Mode (2 designs, real ringer mode + DND access check)
        WidgetDesign(
            id = "sound_mode_pill",
            title = "Ringer Pill",
            subtitle = "Tap to cycle Sound, Vibrate & Silent (DND access needed for Silent)",
            type = WidgetType.SOUND_MODE,
            variantIndex = 0,
            isFree = true,
            defaultSize = WidgetSizePreset.SIZE_2X1,
            permissionNote = "DND access required for Silent mode — opens Settings if missing",
            accentHex = 0xFFC4B5FD,
            isNewlyAdded = true
        ),
        WidgetDesign(
            id = "sound_mode_tiles",
            title = "Mode Tiles",
            subtitle = "Three-state glass strip highlighting your live ringer mode",
            type = WidgetType.SOUND_MODE,
            variantIndex = 1,
            isFree = false,
            defaultSize = WidgetSizePreset.SIZE_4X1,
            permissionNote = "DND access required for Silent mode — opens Settings if missing",
            accentHex = 0xFFF9A8D4,
            isNewlyAdded = true
        ),

        // Phase C: Torch (2 designs, real CameraManager flashlight toggle)
        WidgetDesign(
            id = "torch_beam_switch",
            title = "Beam Switch",
            subtitle = "Single-tap flashlight toggle with real hardware flash detection",
            type = WidgetType.TORCH_CONTROL,
            variantIndex = 0,
            isFree = true,
            defaultSize = WidgetSizePreset.SIZE_1X1,
            accentHex = 0xFFFBBF24,
            isNewlyAdded = true
        ),
        WidgetDesign(
            id = "torch_lantern_bar",
            title = "Lantern Bar",
            subtitle = "Wide frosted torch button with glowing ON/OFF status badge",
            type = WidgetType.TORCH_CONTROL,
            variantIndex = 1,
            isFree = false,
            defaultSize = WidgetSizePreset.SIZE_2X1,
            accentHex = 0xFFE9C96F,
            isNewlyAdded = true
        ),

        // Phase C: Wi-Fi (2 designs, real state + Android Internet panel)
        WidgetDesign(
            id = "wifi_tile",
            title = "Wi-Fi Tile",
            subtitle = "Live Wi-Fi status; tap to open Android's Internet panel",
            type = WidgetType.WIFI_CONTROL,
            variantIndex = 0,
            isFree = true,
            defaultSize = WidgetSizePreset.SIZE_2X1,
            accentHex = 0xFF67E8F9,
            isNewlyAdded = true
        ),
        WidgetDesign(
            id = "wifi_signal_card",
            title = "Signal Pill",
            subtitle = "Translucent Wi-Fi card showing Connected, On, or Off state",
            type = WidgetType.WIFI_CONTROL,
            variantIndex = 1,
            isFree = false,
            defaultSize = WidgetSizePreset.SIZE_2X2,
            accentHex = 0xFF38BDF8,
            isNewlyAdded = true
        ),

        // Phase C: Bluetooth (2 designs, real state + permission/Settings fallback)
        WidgetDesign(
            id = "bt_tile",
            title = "BT Tile",
            subtitle = "Live Bluetooth state; shows Tap to allow if permission missing",
            type = WidgetType.BLUETOOTH_CONTROL,
            variantIndex = 0,
            isFree = true,
            defaultSize = WidgetSizePreset.SIZE_2X1,
            permissionNote = "Bluetooth permission optional on Android 12+ — opens Settings on tap",
            accentHex = 0xFF60A5FA,
            isNewlyAdded = true
        ),
        WidgetDesign(
            id = "bt_radio_ring",
            title = "Radio Ring",
            subtitle = "Glowing Bluetooth dial that jumps straight to paired devices",
            type = WidgetType.BLUETOOTH_CONTROL,
            variantIndex = 1,
            isFree = false,
            defaultSize = WidgetSizePreset.SIZE_2X2,
            permissionNote = "Bluetooth permission optional on Android 12+ — opens Settings on tap",
            accentHex = 0xFFA5B4FC,
            isNewlyAdded = true
        ),

        // Phase C: Mobile Data (2 designs, real cellular state + carrier name)
        WidgetDesign(
            id = "mobile_data_tile",
            title = "Data Tile",
            subtitle = "Live cellular connection & carrier name; tap for Data settings",
            type = WidgetType.MOBILE_DATA,
            variantIndex = 0,
            isFree = true,
            defaultSize = WidgetSizePreset.SIZE_2X1,
            accentHex = 0xFF34D399,
            isNewlyAdded = true
        ),
        WidgetDesign(
            id = "mobile_data_strip",
            title = "Signal Strip",
            subtitle = "Wide cellular status strip opening Android's Internet panel",
            type = WidgetType.MOBILE_DATA,
            variantIndex = 1,
            isFree = false,
            defaultSize = WidgetSizePreset.SIZE_4X1,
            accentHex = 0xFF5EEAD4,
            isNewlyAdded = true
        ),

        // Phase C: Dark Mode (2 designs, real system uiMode + Display settings)
        WidgetDesign(
            id = "dark_mode_toggle",
            title = "Theme Toggle",
            subtitle = "Shows live Dark or Light theme; tap to open Display settings",
            type = WidgetType.DARK_MODE,
            variantIndex = 0,
            isFree = true,
            defaultSize = WidgetSizePreset.SIZE_2X1,
            accentHex = 0xFFA855F7,
            isNewlyAdded = true
        ),
        WidgetDesign(
            id = "dark_mode_card",
            title = "Day/Night Card",
            subtitle = "Editorial moon/sun glass card reflecting real system theme",
            type = WidgetType.DARK_MODE,
            variantIndex = 1,
            isFree = false,
            defaultSize = WidgetSizePreset.SIZE_2X2,
            accentHex = 0xFFE9C96F,
            isNewlyAdded = true
        ),

        // Phase D: Music Studio (2 designs, real album art & play state)
        WidgetDesign(
            id = "music_studio_art",
            title = "Art Card",
            subtitle = "Real album art & live play state; shows Tap to allow if missing",
            type = WidgetType.MUSIC_STUDIO,
            variantIndex = 0,
            isFree = true,
            defaultSize = WidgetSizePreset.SIZE_4X2,
            permissionNote = "Requires Notification Access — shows Tap to allow if missing",
            accentHex = 0xFFF472B6,
            isNewlyAdded = true
        ),
        WidgetDesign(
            id = "music_studio_vinyl",
            title = "Vinyl Strip",
            subtitle = "Circular real album art synced with active media controls",
            type = WidgetType.MUSIC_STUDIO,
            variantIndex = 1,
            isFree = false,
            defaultSize = WidgetSizePreset.SIZE_4X1,
            permissionNote = "Requires Notification Access — shows Tap to allow if missing",
            accentHex = 0xFFA5B4FC,
            isNewlyAdded = true
        ),

        // Phase D: App Folder (2 designs, strictly hides uninstalled apps)
        WidgetDesign(
            id = "app_folder_glass",
            title = "Glass Folder",
            subtitle = "Grouped launcher folder showing installed apps only",
            type = WidgetType.APP_FOLDER,
            variantIndex = 0,
            isFree = true,
            defaultSize = WidgetSizePreset.SIZE_2X2,
            accentHex = 0xFF67E8F9,
            isNewlyAdded = true
        ),
        WidgetDesign(
            id = "app_folder_drawer",
            title = "Pocket Drawer",
            subtitle = "Compact horizontal app strip hiding uninstalled shortcuts",
            type = WidgetType.APP_FOLDER,
            variantIndex = 1,
            isFree = false,
            defaultSize = WidgetSizePreset.SIZE_4X1,
            accentHex = 0xFF34D399,
            isNewlyAdded = true
        ),

        // Phase D: AI Shortcuts (2 designs, strictly hides uninstalled AI apps)
        WidgetDesign(
            id = "ai_shortcuts_bar",
            title = "AI Bar",
            subtitle = "Quick-launch installed AI assistants — uninstalled apps stay hidden",
            type = WidgetType.AI_SHORTCUTS,
            variantIndex = 0,
            isFree = true,
            defaultSize = WidgetSizePreset.SIZE_4X1,
            accentHex = 0xFFA855F7,
            isNewlyAdded = true
        ),
        WidgetDesign(
            id = "ai_shortcuts_grid",
            title = "AI Launcher",
            subtitle = "Translucent shortcut strip for Gemini, ChatGPT, Claude & more",
            type = WidgetType.AI_SHORTCUTS,
            variantIndex = 1,
            isFree = false,
            defaultSize = WidgetSizePreset.SIZE_2X2,
            accentHex = 0xFF60A5FA,
            isNewlyAdded = true
        ),

        // Phase D: Smart Search (2 designs, web + voice + Lens auto-hidden if absent)
        WidgetDesign(
            id = "search_lens_bar",
            title = "Voice & Lens",
            subtitle = "Web search with voice mic & Lens — hides missing shortcuts",
            type = WidgetType.SEARCH_LENS,
            variantIndex = 0,
            isFree = true,
            defaultSize = WidgetSizePreset.SIZE_4X1,
            accentHex = 0xFF38BDF8,
            isNewlyAdded = true
        ),
        WidgetDesign(
            id = "search_lens_pill",
            title = "Finder Pill",
            subtitle = "Rounded glass finder bar launching web, voice, or visual search",
            type = WidgetType.SEARCH_LENS,
            variantIndex = 1,
            isFree = false,
            defaultSize = WidgetSizePreset.SIZE_4X1,
            accentHex = 0xFF5EEAD4,
            isNewlyAdded = true
        )
    )

    val newlyAddedDesigns: List<WidgetDesign> = allDesigns.filter { it.isNewlyAdded }

    val featuredDesigns: List<WidgetDesign> = listOf(
        allDesigns.first { it.id == "music_studio_art" },
        allDesigns.first { it.id == "app_folder_glass" },
        allDesigns.first { it.id == "ai_shortcuts_bar" },
        allDesigns.first { it.id == "search_lens_bar" }
    )

    val browsableCategories: List<WidgetCategory> = listOf(
        WidgetCategory.CLOCKS,
        WidgetCategory.TOOLS,
        WidgetCategory.MEDIA,
        WidgetCategory.SYSTEM,
        WidgetCategory.PHOTOS,
        WidgetCategory.FAVORITES
    )

    fun designsForCategory(category: WidgetCategory, favoriteIds: Set<String> = emptySet()): List<WidgetDesign> =
        when (category) {
            WidgetCategory.ALL -> allDesigns
            WidgetCategory.FAVORITES -> allDesigns.filter { favoriteIds.contains(it.id) }
            else -> allDesigns.filter { it.type.category == category }
        }

    fun previewDesignForCategory(category: WidgetCategory, favoriteIds: Set<String> = emptySet()): WidgetDesign? =
        when (category) {
            WidgetCategory.CLOCKS -> allDesigns.firstOrNull { it.id == "digital_clock_horizon" }
            WidgetCategory.TOOLS -> allDesigns.firstOrNull { it.id == "app_dock_glass_bar" }
            WidgetCategory.MEDIA -> allDesigns.firstOrNull { it.id == "music_album_frost" }
            WidgetCategory.SYSTEM -> allDesigns.firstOrNull { it.id == "battery_style_cells" }
            WidgetCategory.PHOTOS -> allDesigns.firstOrNull { it.id == "photo_polaroid" }
            WidgetCategory.FAVORITES -> allDesigns.firstOrNull { favoriteIds.contains(it.id) }
            WidgetCategory.ALL -> allDesigns.firstOrNull()
        }

    fun subtitleForCategory(category: WidgetCategory): String = when (category) {
        WidgetCategory.CLOCKS -> "World clock, alarm, month grid, date cards & year"
        WidgetCategory.TOOLS -> "Volume, sound, torch, Wi-Fi, BT, data, dark mode & tools"
        WidgetCategory.MEDIA -> "Live album art & playback controls"
        WidgetCategory.SYSTEM -> "Battery, memory, storage, uptime, screen time & steps"
        WidgetCategory.PHOTOS -> "Crystal frames & memory decks"
        WidgetCategory.FAVORITES -> "Your hearted glass widget designs"
        WidgetCategory.ALL -> "Every liquid glass widget design"
    }
}
