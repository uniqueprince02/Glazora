package com.example.model

import androidx.compose.runtime.Immutable
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.TimeZone
import java.util.UUID

enum class WidgetFontChoice(val key: String, val label: String) {
    PLUS_JAKARTA("jakarta", "Jakarta"),
    CINZEL("cinzel", "Cinzel"),
    JETBRAINS_MONO("mono", "Mono");

    companion object {
        fun fromKey(key: String?): WidgetFontChoice =
            entries.firstOrNull { it.key == key } ?: PLUS_JAKARTA
    }
}

@Immutable
data class ChecklistItem(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val done: Boolean = false
)

@Immutable
data class FavContact(
    val name: String,
    val phone: String
)

@Immutable
data class WidgetConfig(
    val id: String = UUID.randomUUID().toString(),
    val appWidgetId: Int = -1,
    val designId: String,
    val label: String = "",
    val sizePreset: WidgetSizePreset = WidgetSizePreset.SIZE_2X2,
    val primaryColorHex: Long = 0xFF67E8F9,
    val secondaryColorHex: Long = 0xFFA5B4FC,
    val useGradient: Boolean = true,
    val transparency: Float = 0.24f,
    val cornerRadiusDp: Float = 24f,
    val borderGlow: Float = 0.65f,
    val fontChoice: WidgetFontChoice = WidgetFontChoice.PLUS_JAKARTA,
    val textScale: Float = 1.0f,
    val iconScale: Float = 1.0f,
    val use24HourClock: Boolean = true,
    val photoUri: String? = null,
    // Phase 3 widget payloads (serialized safely in JSON)
    val dockApps: List<String> = emptyList(),
    val noteTitle: String = "Quick Note",
    val noteBody: String = "Tap to edit your note",
    val checklistItems: List<ChecklistItem> = listOf(
        ChecklistItem(id = "default_1", text = "Tap edit to add tasks", done = false)
    ),
    val counterTitle: String = "Next Milestone",
    val counterTargetMillis: Long = defaultFutureDateMillis(30),
    val calcExpression: String = "",
    val calcDisplay: String = "0",
    val favContacts: List<FavContact> = emptyList(),
    // Phase A reactive clock & calendar fields
    val worldClockZones: List<String> = listOf(
        TimeZone.getDefault().id,
        "Europe/London",
        "Asia/Tokyo"
    ),
    val weekStartsOnMonday: Boolean = true,
    val updatedAtMillis: Long = System.currentTimeMillis()
) {
    fun toJsonString(): String = JSONObject().apply {
        put("id", id)
        put("appWidgetId", appWidgetId)
        put("designId", designId)
        put("label", label)
        put("sizePreset", sizePreset.name)
        put("primaryColorHex", primaryColorHex)
        put("secondaryColorHex", secondaryColorHex)
        put("useGradient", useGradient)
        put("transparency", transparency.toDouble())
        put("cornerRadiusDp", cornerRadiusDp.toDouble())
        put("borderGlow", borderGlow.toDouble())
        put("fontChoice", fontChoice.key)
        put("textScale", textScale.toDouble())
        put("iconScale", iconScale.toDouble())
        put("use24HourClock", use24HourClock)
        if (photoUri != null) put("photoUri", photoUri)
        put("dockApps", JSONArray().apply { dockApps.forEach { put(it) } })
        put("noteTitle", noteTitle)
        put("noteBody", noteBody)
        put("checklistItems", JSONArray().apply {
            checklistItems.forEach { item ->
                put(JSONObject().apply {
                    put("id", item.id)
                    put("text", item.text)
                    put("done", item.done)
                })
            }
        })
        put("counterTitle", counterTitle)
        put("counterTargetMillis", counterTargetMillis)
        put("calcExpression", calcExpression)
        put("calcDisplay", calcDisplay)
        put("favContacts", JSONArray().apply {
            favContacts.forEach { c ->
                put(JSONObject().apply {
                    put("name", c.name)
                    put("phone", c.phone)
                })
            }
        })
        put("worldClockZones", JSONArray().apply { worldClockZones.take(3).forEach { put(it) } })
        put("weekStartsOnMonday", weekStartsOnMonday)
        put("updatedAtMillis", updatedAtMillis)
    }.toString()

    companion object {
        fun defaultFutureDateMillis(daysAhead: Int): Long {
            val cal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                add(Calendar.DAY_OF_YEAR, daysAhead)
            }
            return cal.timeInMillis
        }

        fun fromDesign(design: WidgetDesign): WidgetConfig = WidgetConfig(
            designId = design.id,
            label = design.title,
            sizePreset = design.defaultSize,
            primaryColorHex = design.accentHex,
            secondaryColorHex = 0xFFA5B4FC
        )

        fun fromJsonString(raw: String): WidgetConfig? = runCatching {
            val o = JSONObject(raw)
            val sizeName = o.optString("sizePreset", WidgetSizePreset.SIZE_2X2.name)
            val size = WidgetSizePreset.entries.firstOrNull { it.name == sizeName }
                ?: WidgetSizePreset.SIZE_2X2

            val dock = buildList {
                val arr = o.optJSONArray("dockApps")
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        arr.optString(i).takeIf { it.isNotBlank() }?.let(::add)
                    }
                }
            }

            val tasks = buildList {
                val arr = o.optJSONArray("checklistItems")
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val t = arr.optJSONObject(i) ?: continue
                        val text = t.optString("text")
                        if (text.isNotBlank()) {
                            add(
                                ChecklistItem(
                                    id = t.optString("id").ifBlank { UUID.randomUUID().toString() },
                                    text = text,
                                    done = t.optBoolean("done", false)
                                )
                            )
                        }
                    }
                }
            }.ifEmpty {
                listOf(ChecklistItem(id = "default_1", text = "Tap edit to add tasks", done = false))
            }

            val contacts = buildList {
                val arr = o.optJSONArray("favContacts")
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val c = arr.optJSONObject(i) ?: continue
                        val name = c.optString("name").trim()
                        val phone = c.optString("phone").trim()
                        if (phone.isNotBlank()) {
                            add(FavContact(name = name.ifEmpty { phone }, phone = phone))
                        }
                    }
                }
            }

            val zones = buildList {
                val arr = o.optJSONArray("worldClockZones")
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        arr.optString(i).takeIf { it.isNotBlank() }?.let(::add)
                    }
                }
            }.ifEmpty {
                listOf(TimeZone.getDefault().id, "Europe/London", "Asia/Tokyo")
            }

            WidgetConfig(
                id = o.getString("id"),
                appWidgetId = o.optInt("appWidgetId", -1),
                designId = o.getString("designId"),
                label = o.optString("label", ""),
                sizePreset = size,
                primaryColorHex = o.optLong("primaryColorHex", 0xFF67E8F9),
                secondaryColorHex = o.optLong("secondaryColorHex", 0xFFA5B4FC),
                useGradient = o.optBoolean("useGradient", true),
                transparency = o.optDouble("transparency", 0.24).toFloat().coerceIn(0.06f, 0.95f),
                cornerRadiusDp = o.optDouble("cornerRadiusDp", 24.0).toFloat().coerceIn(6f, 38f),
                borderGlow = o.optDouble("borderGlow", 0.65).toFloat().coerceIn(0f, 1f),
                fontChoice = WidgetFontChoice.fromKey(o.optString("fontChoice")),
                textScale = o.optDouble("textScale", 1.0).toFloat().coerceIn(0.75f, 1.4f),
                iconScale = o.optDouble("iconScale", 1.0).toFloat().coerceIn(0.75f, 1.4f),
                use24HourClock = o.optBoolean("use24HourClock", true),
                photoUri = if (o.has("photoUri")) o.optString("photoUri") else null,
                dockApps = dock.take(6),
                noteTitle = o.optString("noteTitle", "Quick Note"),
                noteBody = o.optString("noteBody", "Tap to edit your note"),
                checklistItems = tasks,
                counterTitle = o.optString("counterTitle", "Next Milestone"),
                counterTargetMillis = o.optLong("counterTargetMillis", defaultFutureDateMillis(30)),
                calcExpression = o.optString("calcExpression", ""),
                calcDisplay = o.optString("calcDisplay", "0"),
                favContacts = contacts.take(4),
                worldClockZones = zones.take(3),
                weekStartsOnMonday = o.optBoolean("weekStartsOnMonday", true),
                updatedAtMillis = o.optLong("updatedAtMillis", System.currentTimeMillis())
            )
        }.getOrNull()
    }
}

object GlassColorPresets {
    data class ColorSwatch(val name: String, val primary: Long, val secondary: Long)

    val swatches = listOf(
        ColorSwatch("Ice", 0xFF67E8F9, 0xFF818CF8),
        ColorSwatch("Aurora", 0xFF5EEAD4, 0xFFA855F7),
        ColorSwatch("Royal", 0xFFA5B4FC, 0xFF6A24D9),
        ColorSwatch("Rose", 0xFFF9A8D4, 0xFFFB7185),
        ColorSwatch("Gold", 0xFFE9C96F, 0xFFF59E0B),
        ColorSwatch("Emerald", 0xFF34D399, 0xFF0EA5E9),
        ColorSwatch("Cobalt", 0xFF60A5FA, 0xFF3B82F6),
        ColorSwatch("Frost", 0xFFFFFFFF, 0xFF94A3B8)
    )
}
