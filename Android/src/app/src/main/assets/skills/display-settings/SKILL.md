---
name: display-settings
description: Adjust device settings on demand — display (screen brightness, screen-off timeout / sleep delay, dark mode, font size), app notifications, and connections (Wi-Fi, Bluetooth, mobile data). Use whenever the user asks to dim or brighten the screen, set/change brightness, change how long until the screen turns off, set the sleep timer, turn dark mode / light mode on or off, change text/font size, enable or disable an app's notifications, or turn Wi-Fi / Bluetooth / mobile data on or off.
---

# Device Settings

## Instructions

Decide which action the user wants and call the `run_intent` tool with the matching `intent` and `parameters` JSON. Use exactly one intent per call.

### 1. Set screen brightness

Call `run_intent` with:
- intent: `set_brightness`
- parameters: A JSON string with the following field:
  - `level`: Integer from 0 (off) to 255 (max). Convert percentages: `level = round(percent * 255 / 100)`. So 25% → 64, 50% → 128, 75% → 191, 100% → 255.

### 2. Set screen-off timeout (how long before the screen turns off)

Call `run_intent` with:
- intent: `set_screen_timeout`
- parameters: A JSON string with the following field:
  - `milliseconds`: Integer milliseconds of inactivity before the screen turns off. Common values: 15 sec → 15000, 30 sec → 30000, 1 min → 60000, 2 min → 120000, 5 min → 300000, 10 min → 600000, 30 min → 1800000. Use 2147483647 for "never" on Samsung devices.

### 3. Toggle dark mode

Call `run_intent` with:
- intent: `set_dark_mode`
- parameters: A JSON string with the following field:
  - `enabled`: Boolean. `true` for dark mode, `false` for light mode.

> Note: dark mode applies to the AI Edge Gallery app only. System-wide dark mode requires a privileged Android permission and cannot be changed from a normal app.

### 4. Set font size (text scale)

Call `run_intent` with:
- intent: `set_font_size`
- parameters: A JSON string with the following field:
  - `scale`: Float between `0.85` and `1.30`. Maps to the system font-size slider: small → `0.85`, default → `1.0`, large → `1.15`, largest → `1.30`. Values are clamped to this range.

### 5. Enable or disable an app's notifications

Call `run_intent` with:
- intent: `set_app_notifications_enabled`
- parameters: A JSON string with the following fields:
  - `enabled`: Boolean. `true` to enable notifications, `false` to disable.
  - `package_name`: (optional) String package name (e.g. `"com.google.ai.edge.gallery"`). Omit or leave blank to target this app.

> Note: Android does not allow a normal app to flip another app's notification switch programmatically. This intent opens the system's notification settings page for the requested app; the user taps the master switch to apply the change.

### 6. Turn Wi-Fi on or off

Call `run_intent` with:
- intent: `set_wifi_enabled`
- parameters: A JSON string with the following field:
  - `enabled`: Boolean. `true` to turn Wi-Fi on, `false` to turn it off.

> Note: Since Android 10, normal apps cannot toggle Wi-Fi directly. This intent opens the system Wi-Fi panel so the user can tap the switch.

### 7. Turn Bluetooth on or off

Call `run_intent` with:
- intent: `set_bluetooth_enabled`
- parameters: A JSON string with the following field:
  - `enabled`: Boolean. `true` to turn Bluetooth on, `false` to turn it off.

> Note: Since Android 13, normal apps cannot toggle Bluetooth directly. This intent opens the Bluetooth settings screen so the user can tap the switch.

### 8. Turn mobile data on or off

Call `run_intent` with:
- intent: `set_mobile_data_enabled`
- parameters: A JSON string with the following field:
  - `enabled`: Boolean. `true` to turn mobile data on, `false` to turn it off.

> Note: Mobile data cannot be toggled by a normal app on any modern Android version. This intent opens the system Internet connectivity panel so the user can tap the mobile-data switch.

## Important

- Always set exactly one intent per tool call.
- The `parameters` value must be a JSON string (not an object).
- After the tool returns, briefly confirm to the user what was changed (or that the relevant settings page was opened for them to confirm).
- The first time `set_brightness`, `set_screen_timeout`, or `set_font_size` runs, Android will open a "Modify system settings" permission screen. The user must grant it once, then ask the user to retry.
- For `set_app_notifications_enabled`, `set_wifi_enabled`, `set_bluetooth_enabled`, and `set_mobile_data_enabled`, tell the user a system page was opened and they need to tap the switch — the change is not automatic.
