package com.example.util

import android.Manifest
import android.app.NotificationManager
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import android.os.Build
import android.telephony.TelephonyManager
import androidx.core.content.ContextCompat

data class VolumeSnapshot(
    val mediaPercent: Int,
    val ringPercent: Int,
    val alarmPercent: Int,
    val notifPercent: Int,
    val isMediaMuted: Boolean
)

data class SoundModeSnapshot(
    val ringerMode: Int, // AudioManager.RINGER_MODE_*
    val label: String,
    val hasDndAccess: Boolean
)

data class TorchSnapshot(
    val hasFlash: Boolean,
    val isEnabled: Boolean
)

data class WifiSnapshot(
    val isEnabled: Boolean,
    val isConnected: Boolean,
    val label: String
)

data class BluetoothSnapshot(
    val hasAdapter: Boolean,
    val hasPermission: Boolean,
    val isEnabled: Boolean,
    val label: String
)

data class MobileDataSnapshot(
    val isConnected: Boolean,
    val carrierLabel: String,
    val statusLabel: String
)

data class DarkModeSnapshot(
    val isDarkMode: Boolean,
    val label: String
)

/**
 * Real-state readers and safe actions for Phase C Control widgets.
 * Never returns fake state; reports missing hardware or permissions honestly.
 */
object DeviceControlsHelper {

    @Volatile
    private var lastKnownTorchOn: Boolean = false

    fun readVolume(context: Context): VolumeSnapshot {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            ?: return VolumeSnapshot(0, 0, 0, 0, isMediaMuted = true)

        fun streamPct(stream: Int): Int {
            val max = runCatching { am.getStreamMaxVolume(stream) }.getOrDefault(0)
            if (max <= 0) return 0
            val cur = runCatching { am.getStreamVolume(stream) }.getOrDefault(0)
            return ((cur * 100f) / max).toInt().coerceIn(0, 100)
        }

        val mediaPct = streamPct(AudioManager.STREAM_MUSIC)
        return VolumeSnapshot(
            mediaPercent = mediaPct,
            ringPercent = streamPct(AudioManager.STREAM_RING),
            alarmPercent = streamPct(AudioManager.STREAM_ALARM),
            notifPercent = streamPct(AudioManager.STREAM_NOTIFICATION),
            isMediaMuted = mediaPct == 0
        )
    }

    fun stepMediaVolume(context: Context, direction: Int): Boolean {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return false
        return runCatching {
            val flag = AudioManager.FLAG_SHOW_UI
            am.adjustStreamVolume(AudioManager.STREAM_MUSIC, direction, flag)
            true
        }.getOrDefault(false)
    }

    fun toggleMediaMute(context: Context): Boolean {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return false
        return runCatching {
            am.adjustStreamVolume(
                AudioManager.STREAM_MUSIC,
                AudioManager.ADJUST_TOGGLE_MUTE,
                AudioManager.FLAG_SHOW_UI
            )
            true
        }.getOrDefault(false)
    }

    fun readSoundMode(context: Context): SoundModeSnapshot {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        val hasDnd = runCatching { nm?.isNotificationPolicyAccessGranted == true }.getOrDefault(false)
        val mode = runCatching { am?.ringerMode ?: AudioManager.RINGER_MODE_NORMAL }
            .getOrDefault(AudioManager.RINGER_MODE_NORMAL)
        val label = when (mode) {
            AudioManager.RINGER_MODE_SILENT -> "Silent"
            AudioManager.RINGER_MODE_VIBRATE -> "Vibrate"
            else -> "Sound"
        }
        return SoundModeSnapshot(ringerMode = mode, label = label, hasDndAccess = hasDnd)
    }

    /**
     * Cycles Normal -> Vibrate -> Silent (requires DND policy access for Silent).
     * Returns false if DND access is needed so the caller can open Policy Access Settings.
     */
    fun cycleSoundMode(context: Context): Boolean {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return false
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        val hasDnd = runCatching { nm?.isNotificationPolicyAccessGranted == true }.getOrDefault(false)
        val current = runCatching { am.ringerMode }.getOrDefault(AudioManager.RINGER_MODE_NORMAL)
        val next = when (current) {
            AudioManager.RINGER_MODE_NORMAL -> AudioManager.RINGER_MODE_VIBRATE
            AudioManager.RINGER_MODE_VIBRATE -> {
                if (!hasDnd) return false
                AudioManager.RINGER_MODE_SILENT
            }
            else -> AudioManager.RINGER_MODE_NORMAL
        }
        return runCatching {
            am.ringerMode = next
            true
        }.getOrDefault(false)
    }

    fun readTorch(context: Context): TorchSnapshot {
        val hasFlash = context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_FLASH)
        return TorchSnapshot(
            hasFlash = hasFlash,
            isEnabled = hasFlash && lastKnownTorchOn
        )
    }

    fun setTorchState(on: Boolean) {
        lastKnownTorchOn = on
    }

    fun toggleTorch(context: Context): Boolean {
        if (!context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_FLASH)) {
            lastKnownTorchOn = false
            return false
        }
        return runCatching {
            val cm = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
            val camId = cm.cameraIdList.firstOrNull { id ->
                cm.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            } ?: return false
            val target = !lastKnownTorchOn
            cm.setTorchMode(camId, target)
            lastKnownTorchOn = target
            true
        }.getOrDefault(false)
    }

    fun readWifi(context: Context): WifiSnapshot {
        val wifiMgr = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
        val enabled = runCatching { wifiMgr?.isWifiEnabled == true }.getOrDefault(false)
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val connected = runCatching {
            val net = cm?.activeNetwork ?: return@runCatching false
            val caps = cm.getNetworkCapabilities(net) ?: return@runCatching false
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
        }.getOrDefault(false)
        val label = when {
            connected -> "Connected"
            enabled -> "On"
            else -> "Off"
        }
        return WifiSnapshot(isEnabled = enabled, isConnected = connected, label = label)
    }

    fun readBluetooth(context: Context): BluetoothSnapshot {
        val bm = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val adapter = runCatching { bm?.adapter }.getOrNull()
            ?: return BluetoothSnapshot(
                hasAdapter = false,
                hasPermission = true,
                isEnabled = false,
                label = "No Bluetooth"
            )

        val hasPerm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH_CONNECT
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

        if (!hasPerm) {
            return BluetoothSnapshot(
                hasAdapter = true,
                hasPermission = false,
                isEnabled = false,
                label = "Tap to allow"
            )
        }

        val enabled = runCatching { adapter.isEnabled }.getOrDefault(false)
        return BluetoothSnapshot(
            hasAdapter = true,
            hasPermission = true,
            isEnabled = enabled,
            label = if (enabled) "On" else "Off"
        )
    }

    fun readMobileData(context: Context): MobileDataSnapshot {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val connected = runCatching {
            val net = cm?.activeNetwork ?: return@runCatching false
            val caps = cm.getNetworkCapabilities(net) ?: return@runCatching false
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
        }.getOrDefault(false)
        val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
        val carrier = runCatching { tm?.networkOperatorName.orEmpty().trim() }.getOrDefault("")
            .ifEmpty { "Mobile Data" }
        val status = if (connected) "Active" else "Tap for settings"
        return MobileDataSnapshot(
            isConnected = connected,
            carrierLabel = carrier,
            statusLabel = status
        )
    }

    fun readDarkMode(context: Context): DarkModeSnapshot {
        val nightMask = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        val isDark = nightMask == Configuration.UI_MODE_NIGHT_YES
        return DarkModeSnapshot(
            isDarkMode = isDark,
            label = if (isDark) "Dark" else "Light"
        )
    }
}
