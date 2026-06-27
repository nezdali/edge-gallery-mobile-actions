/*
 * Copyright 2026 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.google.ai.edge.gallery.customtasks.agentchat

import android.app.UiModeManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.util.Log
import androidx.core.net.toUri
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import java.lang.Exception
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@JsonClass(generateAdapter = true)
data class SendEmailParams(
  val extra_email: String,
  val extra_subject: String,
  val extra_text: String,
)

@JsonClass(generateAdapter = true)
data class SendSmsParams(val phone_number: String, val sms_body: String)

@JsonClass(generateAdapter = true)
data class CreateCalendarEventParams(
  val title: String,
  val description: String,
  val begin_time: String,
  val end_time: String,
)

@JsonClass(generateAdapter = true)
data class SetBrightnessParams(val level: Int)

@JsonClass(generateAdapter = true)
data class SetScreenTimeoutParams(val milliseconds: Int)

@JsonClass(generateAdapter = true)
data class SetDarkModeParams(val enabled: Boolean)

@JsonClass(generateAdapter = true)
data class SetFontSizeParams(val scale: Float)

@JsonClass(generateAdapter = true)
data class SetAppNotificationsEnabledParams(
  val enabled: Boolean,
  val package_name: String? = null,
)

@JsonClass(generateAdapter = true)
data class SetWifiEnabledParams(val enabled: Boolean)

@JsonClass(generateAdapter = true)
data class SetBluetoothEnabledParams(val enabled: Boolean)

@JsonClass(generateAdapter = true)
data class SetMobileDataEnabledParams(val enabled: Boolean)

enum class IntentAction(val action: String) {
  SEND_EMAIL("send_email"),
  SEND_SMS("send_sms"),
  CREATE_CALENDAR_EVENT("create_calendar_event"),
  GET_CURRENT_DATE_AND_TIME("get_current_date_and_time"),
  SET_BRIGHTNESS("set_brightness"),
  SET_SCREEN_TIMEOUT("set_screen_timeout"),
  SET_DARK_MODE("set_dark_mode"),
  SET_FONT_SIZE("set_font_size"),
  SET_APP_NOTIFICATIONS_ENABLED("set_app_notifications_enabled"),
  SET_WIFI_ENABLED("set_wifi_enabled"),
  SET_BLUETOOTH_ENABLED("set_bluetooth_enabled"), 
  SET_MOBILE_DATA_ENABLED("set_mobile_data_enabled");

  companion object {
    fun from(action: String): IntentAction? = entries.find { it.action == action }
  }
}

object IntentHandler {
  private const val TAG = "IntentHandler"

  fun handleAction(context: Context, action: String, parameters: String): String {
    return when (IntentAction.from(action)) {
      IntentAction.SEND_EMAIL -> {
        try {
          val moshi = Moshi.Builder().build()
          val jsonAdapter = moshi.adapter(SendEmailParams::class.java)
          val params = jsonAdapter.fromJson(parameters)
          if (params != null) {
            val intent =
              Intent(Intent.ACTION_SEND).apply {
                data = "mailto:".toUri()
                type = "text/plain"
                putExtra(Intent.EXTRA_EMAIL, arrayOf(params.extra_email))
                putExtra(Intent.EXTRA_SUBJECT, params.extra_subject)
                putExtra(Intent.EXTRA_TEXT, params.extra_text)
              }
            context.startActivity(intent)
            "succeeded"
          } else {
            Log.e(TAG, "Failed to parse send_email parameters: $parameters")
            "failed"
          }
        } catch (e: Exception) {
          Log.e(TAG, "Failed to parse send_email parameters: $parameters", e)
          "failed"
        }
      }
      IntentAction.SEND_SMS -> {
        try {
          val moshi = Moshi.Builder().build()
          val jsonAdapter = moshi.adapter(SendSmsParams::class.java)
          val params = jsonAdapter.fromJson(parameters)
          if (params != null) {
            val uri = "smsto:${params.phone_number}".toUri()
            val intent = Intent(Intent.ACTION_SENDTO, uri)
            intent.putExtra("sms_body", params.sms_body)
            context.startActivity(intent)
            "succeeded"
          } else {
            Log.e(TAG, "Failed to parse send_sms parameters: $parameters")
            "failed"
          }
        } catch (e: Exception) {
          Log.e(TAG, "Failed to parse send_sms parameters: $parameters", e)
          "failed"
        }
      }
      IntentAction.CREATE_CALENDAR_EVENT -> {
        try {
          val moshi = Moshi.Builder().build()
          val jsonAdapter = moshi.adapter(CreateCalendarEventParams::class.java)
          val params = jsonAdapter.fromJson(parameters)
          if (params != null) {
            val format = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
            val beginTimeMillis = format.parse(params.begin_time)?.time ?: 0L
            val endTimeMillis = format.parse(params.end_time)?.time ?: 0L
            val intent =
              Intent(Intent.ACTION_INSERT).apply {
                data = android.provider.CalendarContract.Events.CONTENT_URI
                putExtra(android.provider.CalendarContract.Events.TITLE, params.title)
                putExtra(android.provider.CalendarContract.Events.DESCRIPTION, params.description)
                putExtra(android.provider.CalendarContract.EXTRA_EVENT_BEGIN_TIME, beginTimeMillis)
                putExtra(android.provider.CalendarContract.EXTRA_EVENT_END_TIME, endTimeMillis)
              }
            context.startActivity(intent)
            "succeeded"
          } else {
            Log.e(TAG, "Failed to parse create_calendar_event parameters: $parameters")
            "failed"
          }
        } catch (e: Exception) {
          Log.e(TAG, "Failed to parse create_calendar_event parameters: $parameters", e)
          "failed"
        }
      }
      IntentAction.GET_CURRENT_DATE_AND_TIME -> {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss EEEE", Locale.getDefault())
        val currentDateAndTime = sdf.format(Date())
        Log.d(
          TAG,
          "get_current_date_and_time via handleAction. Current date and time: $currentDateAndTime",
        )
        currentDateAndTime
      }
      IntentAction.SET_BRIGHTNESS -> {
        try {
          if (!ensureWriteSettings(context)) return "failed: WRITE_SETTINGS not granted"
          val moshi = Moshi.Builder().build()
          val params = moshi.adapter(SetBrightnessParams::class.java).fromJson(parameters)
            ?: return "failed: invalid parameters"
          val clamped = params.level.coerceIn(0, 255)
          // Disable adaptive brightness so the manual value sticks.
          Settings.System.putInt(
            context.contentResolver,
            Settings.System.SCREEN_BRIGHTNESS_MODE,
            Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL,
          )
          Settings.System.putInt(
            context.contentResolver,
            Settings.System.SCREEN_BRIGHTNESS,
            clamped,
          )
          "succeeded: brightness set to $clamped"
        } catch (e: Exception) {
          Log.e(TAG, "set_brightness failed", e)
          "failed: ${e.message}"
        }
      }
      IntentAction.SET_SCREEN_TIMEOUT -> {
        try {
          if (!ensureWriteSettings(context)) return "failed: WRITE_SETTINGS not granted"
          val moshi = Moshi.Builder().build()
          val params = moshi.adapter(SetScreenTimeoutParams::class.java).fromJson(parameters)
            ?: return "failed: invalid parameters"
          Settings.System.putInt(
            context.contentResolver,
            Settings.System.SCREEN_OFF_TIMEOUT,
            params.milliseconds,
          )
          "succeeded: screen timeout set to ${params.milliseconds} ms"
        } catch (e: Exception) {
          Log.e(TAG, "set_screen_timeout failed", e)
          "failed: ${e.message}"
        }
      }
      IntentAction.SET_DARK_MODE -> {
        try {
          val moshi = Moshi.Builder().build()
          val params = moshi.adapter(SetDarkModeParams::class.java).fromJson(parameters)
            ?: return "failed: invalid parameters"
          val uiModeManager =
            context.getSystemService(Context.UI_MODE_SERVICE) as UiModeManager
          val mode =
            if (params.enabled) UiModeManager.MODE_NIGHT_YES
            else UiModeManager.MODE_NIGHT_NO
          // Affects this app only; system-wide change requires
          // MODIFY_DAY_NIGHT_MODE (signature-level permission).
          uiModeManager.setApplicationNightMode(mode)
          "succeeded (app-only): dark mode = ${params.enabled}. " +
            "System-wide dark mode requires a privileged permission and is not available."
        } catch (e: Exception) {
          Log.e(TAG, "set_dark_mode failed", e)
          "failed: ${e.message}"
        }
      }
      IntentAction.SET_FONT_SIZE -> {
        try {
          if (!ensureWriteSettings(context)) return "failed: WRITE_SETTINGS not granted"
          val moshi = Moshi.Builder().build()
          val params = moshi.adapter(SetFontSizeParams::class.java).fromJson(parameters)
            ?: return "failed: invalid parameters"
          // Clamp to the range exposed by the system Settings UI.
          val clamped = params.scale.coerceIn(0.85f, 1.30f)
          Settings.System.putFloat(
            context.contentResolver,
            Settings.System.FONT_SCALE,
            clamped,
          )
          "succeeded: font scale set to $clamped"
        } catch (e: Exception) {
          Log.e(TAG, "set_font_size failed", e)
          "failed: ${e.message}"
        }
      }
      IntentAction.SET_APP_NOTIFICATIONS_ENABLED -> {
        // Android does not let a normal app toggle another app's notifications
        // (or even its own programmatically). Open the system app-notification
        // settings page for the requested package so the user can flip the switch.
        try {
          val moshi = Moshi.Builder().build()
          val params =
            moshi.adapter(SetAppNotificationsEnabledParams::class.java).fromJson(parameters)
              ?: return "failed: invalid parameters"
          val pkg = params.package_name?.takeIf { it.isNotBlank() } ?: context.packageName
          val intent =
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
              .putExtra(Settings.EXTRA_APP_PACKAGE, pkg)
              .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
          context.startActivity(intent)
          val verb = if (params.enabled) "enable" else "disable"
          "succeeded: opened notification settings for $pkg. " +
            "Toggle the master switch to $verb notifications."
        } catch (e: Exception) {
          Log.e(TAG, "set_app_notifications_enabled failed", e)
          "failed: ${e.message}"
        }
      }
      IntentAction.SET_WIFI_ENABLED -> {
        try {
          val moshi = Moshi.Builder().build()
          val params = moshi.adapter(SetWifiEnabledParams::class.java).fromJson(parameters)
            ?: return "failed: invalid parameters"
          val verb = if (params.enabled) "on" else "off"
          // Preferred path: silent toggle via Shizuku.
          if (ShizukuShell.isAvailable() && ShizukuShell.hasPermission()) {
            val (code, out) = ShizukuShell.exec("svc", "wifi", if (params.enabled) "enable" else "disable")
            return if (code == 0) "succeeded: Wi-Fi turned $verb"
            else "failed: shizuku svc wifi exited $code: $out"
          }
          if (ShizukuShell.isAvailable()) ShizukuShell.requestPermission()
          // Fallback: open the system Wi-Fi panel for a user tap.
          val intent =
            Intent(Settings.Panel.ACTION_WIFI).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
          context.startActivity(intent)
          "succeeded: opened Wi-Fi panel. Tap the switch to turn Wi-Fi $verb. " +
            "(Install Shizuku and grant permission to toggle silently next time.)"
        } catch (e: Exception) {
          Log.e(TAG, "set_wifi_enabled failed", e)
          "failed: ${e.message}"
        }
      }
      IntentAction.SET_BLUETOOTH_ENABLED -> {
        try {
          val moshi = Moshi.Builder().build()
          val params = moshi.adapter(SetBluetoothEnabledParams::class.java).fromJson(parameters)
            ?: return "failed: invalid parameters"
          val verb = if (params.enabled) "on" else "off"
          if (ShizukuShell.isAvailable() && ShizukuShell.hasPermission()) {
            val (code, out) = ShizukuShell.exec("svc", "bluetooth", if (params.enabled) "enable" else "disable")
            return if (code == 0) "succeeded: Bluetooth turned $verb"
            else "failed: shizuku svc bluetooth exited $code: $out"
          }
          if (ShizukuShell.isAvailable()) ShizukuShell.requestPermission()
          val intent =
            Intent(Settings.ACTION_BLUETOOTH_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
          context.startActivity(intent)
          "succeeded: opened Bluetooth settings. Tap the switch to turn Bluetooth $verb. " +
            "(Install Shizuku and grant permission to toggle silently next time.)"
        } catch (e: Exception) {
          Log.e(TAG, "set_bluetooth_enabled failed", e)
          "failed: ${e.message}"
        }
      }
      IntentAction.SET_MOBILE_DATA_ENABLED -> {
        try {
          val moshi = Moshi.Builder().build()
          val params = moshi.adapter(SetMobileDataEnabledParams::class.java).fromJson(parameters)
            ?: return "failed: invalid parameters"
          val verb = if (params.enabled) "on" else "off"
          if (ShizukuShell.isAvailable() && ShizukuShell.hasPermission()) {
            val (code, out) = ShizukuShell.exec("svc", "data", if (params.enabled) "enable" else "disable")
            return if (code == 0) "succeeded: mobile data turned $verb"
            else "failed: shizuku svc data exited $code: $out"
          }
          if (ShizukuShell.isAvailable()) ShizukuShell.requestPermission()
          // Fallback: open the Internet panel for a user tap.
          val intent =
            Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY)
              .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
          context.startActivity(intent)
          "succeeded: opened Internet panel. Tap the mobile-data switch to turn it $verb. " +
            "(Install Shizuku and grant permission to toggle silently next time.)"
        } catch (e: Exception) {
          Log.e(TAG, "set_mobile_data_enabled failed", e)
          "failed: ${e.message}"
        }
      }
      null -> "failed"
    }
  }

  /**
   * Checks the WRITE_SETTINGS permission. If not granted, opens the system
   * grant screen and returns false so the caller can report the situation.
   */
  private fun ensureWriteSettings(context: Context): Boolean {
    if (Settings.System.canWrite(context)) return true
    val intent =
      Intent(
          Settings.ACTION_MANAGE_WRITE_SETTINGS,
          Uri.parse("package:${context.packageName}"),
        )
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(intent)
    return false
  }
}
