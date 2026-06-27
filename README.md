# Edge Gallery — Mobile Actions Fork

A fork of [Google AI Edge Gallery](https://github.com/google-ai-edge/gallery) that
adds **silent device-settings control** to the on-device LLM, via the
`display-settings` skill.

Ask the model in plain English to dim the screen, change the sleep timeout,
flip dark mode, resize text, toggle Wi-Fi / Bluetooth / mobile data, or open an
app's notification settings — and it actually does it. Inference stays 100 %
on the device.

---

## What this fork adds

Everything else (model picker, chat, Prompt Lab, Audio Scribe, benchmarks,
Tiny Garden, etc.) is exactly the upstream Gallery — see
[`README-upstream.md`](README-upstream.md).

### New intents in the `display-settings` skill

| Intent | What it does | Permission model |
|---|---|---|
| `set_brightness` | Sets screen brightness (0–255). | `WRITE_SETTINGS` (one-time grant). |
| `set_screen_timeout` | Sets screen-off timeout in ms. Supports Samsung "never" (`2147483647`). | `WRITE_SETTINGS`. |
| `set_dark_mode` | Toggles dark mode for the app. System-wide requires a signature permission. | None. |
| `set_font_size` | Sets the system font scale (0.85 – 1.30). | `WRITE_SETTINGS`. |
| `set_app_notifications_enabled` | Opens the notification settings page for any package so the user can flip the master switch. | None. Android forbids silent toggling. |
| `set_wifi_enabled` | Turns Wi-Fi on/off. | Silent via Shizuku; falls back to the Wi-Fi panel. |
| `set_bluetooth_enabled` | Turns Bluetooth on/off. | Silent via Shizuku; falls back to Bluetooth settings. |
| `set_mobile_data_enabled` | Turns mobile data on/off. | Silent via Shizuku; falls back to the Internet panel. |

The full prompt the model sees lives in
[`skills/built-in/display-settings/SKILL.md`](skills/built-in/display-settings/SKILL.md).
A copy is bundled into the APK at
[`Android/src/app/src/main/assets/skills/display-settings/SKILL.md`](Android/src/app/src/main/assets/skills/display-settings/SKILL.md).

### Shizuku integration (optional, for silent radio toggles)

Android does **not** let a normal app silently toggle Wi-Fi (since Android 10),
Bluetooth (since Android 13), or mobile data (ever). The workaround is
[Shizuku](https://shizuku.rikka.app) — an app that holds ADB-shell privileges
(same UID as `adb shell`) and lends them to apps that request them. **No root
required**, bootloader stays locked, Play Integrity / banking apps keep working.

If Shizuku is installed, running, and has granted this app permission, the
three radio toggles run `svc wifi|bluetooth|data enable|disable` silently. If
not, they fall back to opening the relevant system settings panel and tell the
user (and the model) how to enable the silent path.

Implementation:

- [`Android/src/app/src/main/java/com/google/ai/edge/gallery/customtasks/agentchat/ShizukuShell.kt`](Android/src/app/src/main/java/com/google/ai/edge/gallery/customtasks/agentchat/ShizukuShell.kt)
- [`Android/src/app/src/main/java/com/google/ai/edge/gallery/customtasks/agentchat/IntentHandler.kt`](Android/src/app/src/main/java/com/google/ai/edge/gallery/customtasks/agentchat/IntentHandler.kt)
- Manifest changes in [`Android/src/app/src/main/AndroidManifest.xml`](Android/src/app/src/main/AndroidManifest.xml)
  (`WRITE_SETTINGS` perm, `moe.shizuku.manager.permission.API_V23` perm, package
  visibility query, `ShizukuProvider` declaration).

---

## Build & install

Requirements:

- **Android Studio** (latest stable) — or just the bundled JBR + Android SDK
  (`compileSdk = 35`, `minSdk = 31`, arm64-only).
- A connected device or emulator with ADB.

### Command line

```powershell
# from the repo root
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
$env:Path      = "$env:JAVA_HOME\bin;$env:Path"
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"

cd Android\src
.\gradlew.bat :app:installDebug
```

The first run takes a few minutes (downloads Gradle + dependencies). Subsequent
builds are under a minute.

### Android Studio

Open `Android/src` as the project root. Sync, then **Run ▸ app**.

### Picking a model

On first launch, the **AI Chat** task lists Hugging Face models. Gemma 4 family
recommended. Models download to app-private storage and run entirely offline
after that.

---

## Using the device-settings skill

1. Open **AI Chat**.
2. Tap the skills icon, enable **display-settings**.
3. Ask the model things like:
   - "set brightness to 30 %"
   - "screen timeout 5 minutes"
   - "turn on dark mode"
   - "make the text larger"
   - "turn off Bluetooth" (silent if Shizuku is running, else opens settings)
   - "disable notifications for Instagram"

The first `set_brightness` / `set_screen_timeout` / `set_font_size` call pops
the Android **Modify system settings** screen — grant the permission once and
retry.

### Enabling silent toggles (Shizuku)

1. Install Shizuku from
   [Play Store](https://play.google.com/store/apps/details?id=moe.shizuku.privileged.api)
   or [GitHub releases](https://github.com/RikkaApps/Shizuku/releases).
2. Start the Shizuku service (Wireless Debugging method on Android 11+, no PC
   needed after the one-time pairing).
3. Ask "turn off Bluetooth" in Edge Gallery → grant the Shizuku permission
   dialog once. Done.

Shizuku stops on reboot (unless rooted); just re-start it from the Shizuku app
after each boot. On Android 13+ Shizuku ≥ v13.6.0 can auto-start when
connected to a trusted Wi-Fi network.

---

## Privacy

- All model inference is local. Prompts, responses, images and audio never
  leave the device.
- The app makes outbound network calls only for:
  - downloading the model file from Hugging Face when you tap a model,
  - fetching `model_allowlist.json` from the project repo on startup (metadata
    only),
  - OAuth handshakes when a gated Hugging Face model requires login.
- Firebase Analytics and Cloud Messaging code is present in the upstream
  source but is **disabled by default** in this build (`apply false` on the
  `google-services` Gradle plugin, no `google-services.json` shipped). Without
  that file, `Firebase.analytics` throws at runtime and the wrapper silently
  no-ops.

Verify by enabling airplane mode after a model is downloaded — chat keeps
working.

---

## Project layout

```
Android/src/                    Android app (Gradle root)
  app/src/main/
    java/.../customtasks/agentchat/
      IntentHandler.kt          ← skill intents dispatcher
      ShizukuShell.kt           ← Shizuku reflection helper
    assets/skills/              ← skill prompts bundled into APK
    AndroidManifest.xml
skills/                         ← canonical skill sources (sync to assets)
  built-in/display-settings/SKILL.md
model_allowlist.json            ← current model catalog
model_allowlists/               ← per-version snapshots
```

---

## Credits & license

This project is a fork of **Google AI Edge Gallery**
(<https://github.com/google-ai-edge/gallery>), Apache 2.0 licensed. The
upstream README is preserved at [`README-upstream.md`](README-upstream.md);
attribution and any third-party notices are in [`NOTICE`](NOTICE) and
[`LICENSE`](LICENSE).

Original work in this fork (the `display-settings` skill expansion and Shizuku
integration) is released under the same **Apache License 2.0**.
