package com.example.service

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent
import com.example.data.SecurityEventRepository
import com.example.data.model.SecurityEventType

/**
 * Android Device Administrator Receiver for Anti-Uninstall Protection.
 *
 * When enabled by the user in Android Settings, the Android OS blocks any attempt
 * to uninstall Advanced App Lock from the launcher, Play Store, or Package Installer
 * until Device Admin is deactivated (which itself is guarded by our Package Installer
 * & System Settings App-Lock interception).
 */
class AppLockDeviceAdminReceiver : DeviceAdminReceiver() {

  override fun onEnabled(context: Context, intent: Intent) {
    super.onEnabled(context, intent)
    SecurityEventRepository.getInstance(context).logEvent(
      title = "Anti-Uninstall Device Admin Enabled",
      description = "OS-level Device Administrator shield activated. App cannot be uninstalled without deactivation.",
      type = SecurityEventType.SYSTEM,
      authMethod = "Uninstall Protection"
    )
  }

  override fun onDisableRequested(context: Context, intent: Intent): CharSequence {
    SecurityEventRepository.getInstance(context).logEvent(
      title = "Device Admin Disable Requested",
      description = "Someone requested to deactivate Anti-Uninstall Device Administrator protection.",
      type = SecurityEventType.ALERT,
      authMethod = "Uninstall Protection"
    )
    return "Warning: Deactivating Anti-Uninstall Protection will allow Lockora to be uninstalled."
  }

  override fun onDisabled(context: Context, intent: Intent) {
    super.onDisabled(context, intent)
    SecurityEventRepository.getInstance(context).logEvent(
      title = "Anti-Uninstall Device Admin Disabled",
      description = "OS-level Device Administrator shield was deactivated.",
      type = SecurityEventType.ALERT,
      authMethod = "Uninstall Protection"
    )
  }
}
