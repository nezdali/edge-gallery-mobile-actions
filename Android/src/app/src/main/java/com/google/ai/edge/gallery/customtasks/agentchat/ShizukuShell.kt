/*
 * Copyright 2026 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 */
package com.google.ai.edge.gallery.customtasks.agentchat

import android.content.pm.PackageManager
import android.util.Log
import rikka.shizuku.Shizuku

/**
 * Tiny wrapper around Shizuku that lets the display-settings skill silently
 * run shell commands (e.g. `svc bluetooth enable`) when the user has
 * Shizuku installed and running. Falls through gracefully when it is not.
 */
object ShizukuShell {
  private const val TAG = "ShizukuShell"
  private const val PERMISSION_REQUEST_CODE = 4242

  /** True if the Shizuku service is running and reachable. */
  fun isAvailable(): Boolean = try {
    Shizuku.pingBinder()
  } catch (t: Throwable) {
    Log.d(TAG, "pingBinder failed: ${t.message}")
    false
  }

  /** True if the user has granted this app the Shizuku permission. */
  fun hasPermission(): Boolean = try {
    !Shizuku.isPreV11() &&
      Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
  } catch (t: Throwable) {
    false
  }

  /** Fire and forget. Pops the Shizuku permission dialog (notification on newer versions). */
  fun requestPermission() {
    try {
      if (!Shizuku.isPreV11() && !Shizuku.shouldShowRequestPermissionRationale()) {
        Shizuku.requestPermission(PERMISSION_REQUEST_CODE)
      }
    } catch (t: Throwable) {
      Log.d(TAG, "requestPermission failed: ${t.message}")
    }
  }

  /**
   * Run a shell command via Shizuku. Returns (exitCode, combinedOutput).
   * Caller must check [isAvailable] and [hasPermission] first.
   *
   * `Shizuku.newProcess` is marked `@RestrictTo(LIBRARY_GROUP)` so we invoke it
   * via reflection — the runtime method itself is `public static`.
   */
  fun exec(vararg args: String): Pair<Int, String> {
    val method = Shizuku::class.java.getDeclaredMethod(
      "newProcess",
      Array<String>::class.java,
      Array<String>::class.java,
      String::class.java,
    )
    method.isAccessible = true
    val process = method.invoke(null, args, null, null) as Process
    val out = process.inputStream.bufferedReader().use { it.readText() }
    val err = process.errorStream.bufferedReader().use { it.readText() }
    val code = process.waitFor()
    return code to (out + err).trim()
  }
}
