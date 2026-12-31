package com.example

import android.app.AlarmManager
import android.app.Application
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import com.example.data.RewardBalanceState
import com.example.model.ChecklistItem
import com.example.model.FavContact
import com.example.model.WidgetCatalog
import com.example.model.WidgetConfig
import com.example.model.WidgetFontChoice
import com.example.model.WidgetSizePreset
import com.example.model.WidgetType
import com.example.util.CalculatorEvaluator
import com.example.util.ClockCalendarHelper
import com.example.util.DeviceControlsHelper
import com.example.util.DeviceTelemetryHelper
import com.example.util.PhaseDShortcutsHelper
import com.example.util.TapActionHelper
import com.example.util.TapActionTarget
import com.example.widget.GlassWidgetRenderer
import com.example.widget.GlazoraBootReceiver
import com.example.widget.GlazoraMediaListenerService
import com.example.widget.PhaseAWidgetRenderer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class GlazoraWidgetsTest {

    private val context: Application
        get() = ApplicationProvider.getApplicationContext()

    @Test
    fun catalog_hasUniqueIdsAndAtLeastTwoDesignsPerType() {
        val designs = WidgetCatalog.allDesigns
        assertTrue("Catalog should not be empty", designs.isNotEmpty())
        val uniqueIds = designs.map { it.id }.toSet()
        assertEquals("All design IDs must be unique", designs.size, uniqueIds.size)

        for (type in WidgetType.entries) {
            val count = designs.count { it.type == type }
            assertTrue("WidgetType $type must have at least 2 designs (found $count)", count >= 2)
        }
    }

    @Test
    fun widgetConfig_jsonRoundTripPreservesAllFields() {
        val targetMillis = WidgetConfig.defaultFutureDateMillis(45)
        val original = WidgetConfig(
            id = "cfg_roundtrip_1",
            appWidgetId = 42,
            designId = "note_tasks_glass",
            label = "Daily Focus",
            sizePreset = WidgetSizePreset.SIZE_4X2,
            primaryColorHex = 0xFF34D399,
            secondaryColorHex = 0xFF0EA5E9,
            useGradient = false,
            transparency = 0.42f,
            cornerRadiusDp = 28f,
            borderGlow = 0.8f,
            fontChoice = WidgetFontChoice.JETBRAINS_MONO,
            textScale = 1.15f,
            iconScale = 0.9f,
            use24HourClock = false,
            photoUri = "content://media/external/images/media/1",
            dockApps = listOf("com.app.one", "com.app.two", "com.app.three"),
            noteTitle = "Groceries",
            noteBody = "Milk and coffee",
            checklistItems = listOf(
                ChecklistItem(id = "t1", text = "Buy milk", done = true),
                ChecklistItem(id = "t2", text = "Send invoice", done = false)
            ),
            counterTitle = "Launch Day",
            counterTargetMillis = targetMillis,
            calcExpression = "12+8*2",
            calcDisplay = "28",
            favContacts = listOf(
                FavContact(name = "Alex Rivera", phone = "+15550101"),
                FavContact(name = "Jordan Lee", phone = "+15550102")
            ),
            worldClockZones = listOf("America/New_York", "Europe/London", "Asia/Kolkata"),
            weekStartsOnMonday = false,
            updatedAtMillis = 1735000000000L
        )

        val restored = WidgetConfig.fromJsonString(original.toJsonString())
        assertNotNull("Restored config should not be null", restored)
        requireNotNull(restored)

        assertEquals(original.id, restored.id)
        assertEquals(original.appWidgetId, restored.appWidgetId)
        assertEquals(original.designId, restored.designId)
        assertEquals(original.label, restored.label)
        assertEquals(original.sizePreset, restored.sizePreset)
        assertEquals(original.primaryColorHex, restored.primaryColorHex)
        assertEquals(original.secondaryColorHex, restored.secondaryColorHex)
        assertEquals(original.useGradient, restored.useGradient)
        assertEquals(original.transparency, restored.transparency, 0.001f)
        assertEquals(original.cornerRadiusDp, restored.cornerRadiusDp, 0.001f)
        assertEquals(original.borderGlow, restored.borderGlow, 0.001f)
        assertEquals(original.fontChoice, restored.fontChoice)
        assertEquals(original.textScale, restored.textScale, 0.001f)
        assertEquals(original.iconScale, restored.iconScale, 0.001f)
        assertEquals(original.use24HourClock, restored.use24HourClock)
        assertEquals(original.photoUri, restored.photoUri)
        assertEquals(original.dockApps, restored.dockApps)
        assertEquals(original.noteTitle, restored.noteTitle)
        assertEquals(original.noteBody, restored.noteBody)
        assertEquals(original.checklistItems, restored.checklistItems)
        assertEquals(original.counterTitle, restored.counterTitle)
        assertEquals(original.counterTargetMillis, restored.counterTargetMillis)
        assertEquals(original.calcExpression, restored.calcExpression)
        assertEquals(original.calcDisplay, restored.calcDisplay)
        assertEquals(original.favContacts, restored.favContacts)
        assertEquals(original.worldClockZones, restored.worldClockZones)
        assertEquals(original.weekStartsOnMonday, restored.weekStartsOnMonday)
        assertEquals(original.updatedAtMillis, restored.updatedAtMillis)
    }

    @Test
    fun calculatorEvaluator_handlesOperationsPrecedenceAndErrors() {
        assertEquals("0", CalculatorEvaluator.evaluate(""))
        assertEquals("0", CalculatorEvaluator.evaluate("   "))
        assertEquals("7", CalculatorEvaluator.evaluate("3+4"))
        assertEquals("6", CalculatorEvaluator.evaluate("10−4"))
        assertEquals("14", CalculatorEvaluator.evaluate("2+3×4"))
        assertEquals("2.5", CalculatorEvaluator.evaluate("5÷2"))
        assertEquals("Error", CalculatorEvaluator.evaluate("8÷0"))
        assertEquals("Error", CalculatorEvaluator.evaluate("2+abc"))
    }

    @Test
    fun glassRenderer_rendersAllSizesWithoutCrashing() {
        val sizes = listOf(
            WidgetSizePreset.SIZE_1X1 to (140 to 110),
            WidgetSizePreset.SIZE_2X1 to (260 to 120),
            WidgetSizePreset.SIZE_2X2 to (280 to 260),
            WidgetSizePreset.SIZE_4X1 to (520 to 120),
            WidgetSizePreset.SIZE_4X2 to (520 to 260),
            WidgetSizePreset.SIZE_4X4 to (640 to 520)
        )
        val renderedTypes = listOf(
            WidgetType.ANALOG_CLOCK,
            WidgetType.BATTERY,
            WidgetType.BATTERY_CELLS,
            WidgetType.CALENDAR,
            WidgetType.YEAR_PROGRESS,
            WidgetType.DEVICE_INFO,
            WidgetType.DAY_COUNTER,
            WidgetType.NET_SPEED,
            WidgetType.DATA_USAGE,
            WidgetType.MONTH_GRID,
            WidgetType.DATE_CARDS,
            WidgetType.BATTERY_DOTS,
            WidgetType.MEMORY_RAM,
            WidgetType.STORAGE,
            WidgetType.UPTIME,
            WidgetType.SCREEN_TIME,
            WidgetType.STEP_COUNTER,
            WidgetType.VOLUME_CONTROL,
            WidgetType.SOUND_MODE,
            WidgetType.TORCH_CONTROL,
            WidgetType.WIFI_CONTROL,
            WidgetType.BLUETOOTH_CONTROL,
            WidgetType.MOBILE_DATA,
            WidgetType.DARK_MODE
        )

        for ((preset, dims) in sizes) {
            val (w, h) = dims
            for (type in renderedTypes) {
                val design = WidgetCatalog.allDesigns.first { it.type == type }
                val config = WidgetConfig.fromDesign(design).copy(sizePreset = preset)
                val panel = GlassWidgetRenderer.renderGlassPanelBitmap(config, w, h)
                assertTrue("Panel width must be > 0 for $type at $preset", panel.width > 0)
                assertTrue("Panel height must be > 0 for $type at $preset", panel.height > 0)

                val content = GlassWidgetRenderer.renderWidgetContentBitmap(context, type, config, w, h)
                assertNotNull("Content bitmap should not be null for $type at $preset", content)
                requireNotNull(content)
                assertTrue("Content width must be > 0 for $type at $preset", content.width > 0)
                assertTrue("Content height must be > 0 for $type at $preset", content.height > 0)
                panel.recycle()
                content.recycle()
            }
        }
    }

    @Test
    fun tapActionHelper_fallsBackWhenCustomPackageUninstalled() {
        val missingPackage = "com.example.does.not.exist"
        for (target in TapActionTarget.entries) {
            val intent = TapActionHelper.buildWidgetTapIntent(context, target, missingPackage)
            assertNotNull("Fallback intent must not be null for $target", intent)
            assertTrue(
                "Fallback intent should include FLAG_ACTIVITY_NEW_TASK for $target",
                (intent.flags and Intent.FLAG_ACTIVITY_NEW_TASK) != 0
            )
            assertTrue(
                "Fallback intent must not keep uninstalled package for $target",
                intent.`package` != missingPackage
            )
        }
    }

    @Test
    fun bootReceiver_handlesRebootUpdateAndTimeChangesSafely() {
        val receiver = GlazoraBootReceiver()
        val actions = listOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_DATE_CHANGED,
            AlarmManager.ACTION_NEXT_ALARM_CLOCK_CHANGED
        )
        for (action in actions) {
            receiver.onReceive(context, Intent(action))
        }
    }

    @Test
    fun phaseA_clockCalendarHelpersAndDialBackdropWork() {
        assertEquals("New York", ClockCalendarHelper.cityLabelForZone("America/New_York"))
        assertEquals("UTC+0", ClockCalendarHelper.utcOffsetLabel("UTC", 0L))

        val alarm = ClockCalendarHelper.readNextAlarm(context)
        assertNotNull(alarm.timeLabel)
        assertFalse(alarm.hasAlarm)

        val gridMon = ClockCalendarHelper.buildMonthGrid(weekStartsOnMonday = true)
        assertEquals(0, gridMon.cells.size % 7)
        assertEquals(1, gridMon.cells.count { it.isToday })
        assertEquals("M", gridMon.weekdayHeaders.first())

        val gridSun = ClockCalendarHelper.buildMonthGrid(weekStartsOnMonday = false)
        assertEquals(0, gridSun.cells.size % 7)
        assertEquals(1, gridSun.cells.count { it.isToday })
        assertEquals("S", gridSun.weekdayHeaders.first())

        val strip = ClockCalendarHelper.buildWeekStrip(weekStartsOnMonday = true)
        assertEquals(7, strip.size)
        assertEquals(1, strip.count { it.isToday })

        val analogDesign = WidgetCatalog.allDesigns.first { it.type == WidgetType.ANALOG_CLOCK }
        val dial = PhaseAWidgetRenderer.renderAnalogDialBackdrop(WidgetConfig.fromDesign(analogDesign), 240)
        assertEquals(240, dial.width)
        assertEquals(240, dial.height)
        dial.recycle()
    }

    @Test
    fun phaseB_telemetryHelpersReturnRealStateAndNeverFakePermissions() {
        val up = DeviceTelemetryHelper.readUptime(
            elapsedMs = (2L * 24L * 60L + 3L * 60L + 45L) * 60_000L,
            awakeMs = (1L * 24L * 60L + 15L * 60L) * 60_000L
        )
        assertEquals(2L, up.days)
        assertEquals(3L, up.hours)
        assertEquals(45L, up.minutes)
        assertEquals("2h 15m", DeviceTelemetryHelper.formatDuration(135L * 60_000L))
        assertEquals("42m", DeviceTelemetryHelper.formatDuration(42L * 60_000L))

        val disk = DeviceTelemetryHelper.readStorage()
        assertTrue(disk.totalGb > 0.0)
        assertTrue(disk.usedFraction in 0f..1f)

        val mem = DeviceTelemetryHelper.readMemory(context)
        assertTrue(mem.usedFraction in 0f..1f)

        val appOps = context.getSystemService(android.content.Context.APP_OPS_SERVICE) as android.app.AppOpsManager
        org.robolectric.Shadows.shadowOf(appOps).setMode(
            android.app.AppOpsManager.OPSTR_GET_USAGE_STATS,
            android.os.Process.myUid(),
            context.packageName,
            android.app.AppOpsManager.MODE_IGNORED
        )
        val stDenied = DeviceTelemetryHelper.readScreenTime(context)
        assertFalse(stDenied.hasPermission)
        assertEquals(0L, stDenied.totalMillis)

        org.robolectric.Shadows.shadowOf(appOps).setMode(
            android.app.AppOpsManager.OPSTR_GET_USAGE_STATS,
            android.os.Process.myUid(),
            context.packageName,
            android.app.AppOpsManager.MODE_ALLOWED
        )
        val stAllowed = DeviceTelemetryHelper.readScreenTime(context)
        assertTrue(stAllowed.hasPermission)

        val steps = DeviceTelemetryHelper.readStepsToday(context)
        assertFalse(steps.hasPermission)
        assertEquals(0, steps.todaySteps)
    }

    @Test
    fun phaseC_controlHelpersReturnRealStateSafely() {
        val vol = DeviceControlsHelper.readVolume(context)
        assertTrue(vol.mediaPercent in 0..100)
        assertTrue(vol.ringPercent in 0..100)
        assertTrue(vol.alarmPercent in 0..100)

        val sound = DeviceControlsHelper.readSoundMode(context)
        assertTrue(sound.label in setOf("Sound", "Vibrate", "Silent"))

        val torch = DeviceControlsHelper.readTorch(context)
        assertNotNull(torch)

        val wifi = DeviceControlsHelper.readWifi(context)
        assertTrue(wifi.label in setOf("Connected", "On", "Off"))

        val bt = DeviceControlsHelper.readBluetooth(context)
        assertNotNull(bt.label)

        val data = DeviceControlsHelper.readMobileData(context)
        assertTrue(data.carrierLabel.isNotBlank())

        val dm = DeviceControlsHelper.readDarkMode(context)
        assertTrue(dm.label in setOf("Dark", "Light"))
    }

    @Test
    fun phaseD_shortcutsHideUninstalledAndMediaHandlesMissingPermission() {
        val aiApps = PhaseDShortcutsHelper.installedAiApps(context)
        assertTrue("AI shortcuts must not invent uninstalled apps", aiApps.isEmpty())

        val missingPkg = "com.example.uninstalled.shortcut"
        val folderApps = PhaseDShortcutsHelper.installedFolderApps(context, listOf(missingPkg))
        assertTrue(
            "Folder shortcuts must hide uninstalled packages",
            folderApps.none { it.packageName == missingPkg }
        )

        val webIntent = PhaseDShortcutsHelper.resolveWebSearchIntent(context)
        assertTrue(
            "Web search fallback intent must include FLAG_ACTIVITY_NEW_TASK",
            (webIntent.flags and Intent.FLAG_ACTIVITY_NEW_TASK) != 0
        )

        val media = GlazoraMediaListenerService.getActiveMediaInfo(context)
        assertNotNull("Missing Notification Access should return prompt state", media)
        requireNotNull(media)
        assertFalse(media.hasPermission)
        assertEquals("Tap to allow", media.title)
        assertEquals("Notification Access", media.artist)
    }

    @Test
    fun rewardBalanceState_enforcesCumulativeProDaysAndExpiries() {
        val now = 1_000_000L
        val oneDayMs = 24L * 60L * 60L * 1000L
        val freeDesign = WidgetCatalog.allDesigns.first { it.isFree }
        val proDesignA = WidgetCatalog.allDesigns.first { !it.isFree }
        val proDesignB = WidgetCatalog.allDesigns.first { !it.isFree && it.id != proDesignA.id }

        val lockedState = RewardBalanceState(storedProDays = 2, totalAdsWatched = 5)
        assertTrue(lockedState.isDesignUnlocked(freeDesign, now))
        assertFalse(lockedState.isDesignUnlocked(proDesignA, now))
        assertFalse(lockedState.hasActiveAllPro(now))

        val singleUnlockState = lockedState.copy(
            unlockedDesignExpiries = mapOf(proDesignA.id to now + oneDayMs)
        )
        assertTrue(singleUnlockState.isDesignUnlocked(proDesignA, now))
        assertFalse(singleUnlockState.isDesignUnlocked(proDesignB, now))
        assertFalse(singleUnlockState.isDesignUnlocked(proDesignA, now + oneDayMs + 1L))

        val allProState = lockedState.copy(allProUnlockExpiryMillis = now + 3 * oneDayMs)
        assertTrue(allProState.hasActiveAllPro(now))
        assertTrue(allProState.isDesignUnlocked(proDesignA, now))
        assertTrue(allProState.isDesignUnlocked(proDesignB, now))
        assertFalse(allProState.hasActiveAllPro(now + 3 * oneDayMs + 1L))
        assertFalse(allProState.isDesignUnlocked(proDesignB, now + 3 * oneDayMs + 1L))
    }
}
