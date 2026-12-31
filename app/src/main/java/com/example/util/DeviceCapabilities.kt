package com.example.util

import android.Manifest
import android.app.AppOpsManager
import android.app.NotificationManager
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorManager
import android.os.BatteryManager
import android.os.Build
import android.os.Process
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

data class DeviceCapabilitiesState(
    val hasFlash: Boolean,
    val notificationAccessGranted: Boolean,
    val usageAccessGranted: Boolean,
    val activityRecognitionGranted: Boolean = false,
    val hasStepCounterSensor: Boolean = false,
    val dndAccessGranted: Boolean = false,
    val hasBluetoothAdapter: Boolean = false,
    val bluetoothConnectGranted: Boolean = false,
    val batteryPercent: Int,
    val isCharging: Boolean,
    val supportsRealBlur: Boolean
)

object DeviceCapabilities {
    fun read(context: Context): DeviceCapabilitiesState {
        val hasFlash = context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_FLASH)
        val notificationAccess = NotificationManagerCompat
            .getEnabledListenerPackages(context)
            .contains(context.packageName)
        val usageAccess = checkUsageStatsPermission(context)
        val activityGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACTIVITY_RECOGNITION
        ) == PackageManager.PERMISSION_GRANTED
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val hasStepSensor = sm?.getDefaultSensor(Sensor.TYPE_STEP_COUNTER) != null

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        val dndAccess = runCatching { nm?.isNotificationPolicyAccessGranted == true }.getOrDefault(false)

        val btManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val hasBt = runCatching { btManager?.adapter != null }.getOrDefault(false)
        val btGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH_CONNECT
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val batteryPercent = if (level >= 0 && scale > 0) (level * 100) / scale else 0
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        return DeviceCapabilitiesState(
            hasFlash = hasFlash,
            notificationAccessGranted = notificationAccess,
            usageAccessGranted = usageAccess,
            activityRecognitionGranted = activityGranted,
            hasStepCounterSensor = hasStepSensor,
            dndAccessGranted = dndAccess,
            hasBluetoothAdapter = hasBt,
            bluetoothConnectGranted = btGranted,
            batteryPercent = batteryPercent.coerceIn(0, 100),
            isCharging = isCharging,
            supportsRealBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
        )
    }

    fun checkUsageStatsPermission(context: Context): Boolean {
        return try {
            val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
            val mode = appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName
            )
            mode == AppOpsManager.MODE_ALLOWED
        } catch (_: Exception) {
            false
        }
    }

    fun openNotificationListenerSettings(context: Context) {
        safeStartSettings(context, Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
    }

    fun openUsageAccessSettings(context: Context) {
        safeStartSettings(context, Settings.ACTION_USAGE_ACCESS_SETTINGS)
    }

    fun openDndAccessSettings(context: Context) {
        safeStartSettings(context, Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
    }

    fun openBluetoothSettings(context: Context) {
        safeStartSettings(context, Settings.ACTION_BLUETOOTH_SETTINGS)
    }

    fun openDisplaySettings(context: Context) {
        safeStartSettings(context, Settings.ACTION_DISPLAY_SETTINGS)
    }

    private fun safeStartSettings(context: Context, action: String) {
        val flags = Intent.FLAG_ACTIVITY_NEW_TASK
        runCatching {
            context.startActivity(Intent(action).addFlags(flags))
        }.onFailure {
            runCatching {
                context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(flags))
            }
        }
    }
}
