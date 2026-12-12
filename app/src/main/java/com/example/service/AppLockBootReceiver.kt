package com.example.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.AppLockEnforcementEngine
import com.example.data.SecurityEventRepository
import com.example.data.model.SecurityEventType

/**
 * Handles device restart (`ACTION_BOOT_COMPLETED`) and package updates (`ACTION_MY_PACKAGE_REPLACED`)
 * by resetting any stale unlocked sessions and verifying current enforcement permission state.
 */
class AppLockBootReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context?, intent: Intent?) {
    val appContext = context?.applicationContext ?: return
    val action = intent?.action ?: return

    if (
      action == Intent.ACTION_BOOT_COMPLETED ||
      action == Intent.ACTION_MY_PACKAGE_REPLACED
    ) {
      val engine = AppLockEnforcementEngine.getInstance(appContext)
      engine.clearAllSessions()
      val permState = engine.refreshPermissionStatus()
      val statusDesc = if (permState.isPrimaryEnforcementActive) {
        "Device restarted; App-Lock Accessibility Service is enabled."
      } else {
        "Device restarted; App-Lock Accessibility Service requires user activation in Android Settings."
      }
      SecurityEventRepository.getInstance(appContext).logEvent(
        title = "System Restart Synchronized",
        description = statusDesc,
        type = SecurityEventType.SYSTEM,
        authMethod = "Enforcement Engine"
      )
    }
  }
}
