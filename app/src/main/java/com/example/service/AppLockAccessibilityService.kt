package com.example.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.view.accessibility.AccessibilityEvent
import androidx.core.content.ContextCompat
import com.example.data.AppLockEnforcementEngine
import com.example.data.InterceptionDecision
import com.example.ui.AppLockInterceptActivity

/**
 * Event-driven AccessibilityService for detecting when a user-selected protected application
 * enters the foreground.
 *
 * Privacy & Minimization Guarantees:
 * - Processes ONLY [AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED].
 * - `canRetrieveWindowContent` is disabled (`false`); screen text, inputs, and view trees are never read.
 * - No continuous polling loops or background wake locks are used.
 */
class AppLockAccessibilityService : AccessibilityService() {

  private val engine by lazy { AppLockEnforcementEngine.getInstance(applicationContext) }
  private var isReceiverRegistered = false

  private val screenStateReceiver = object : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
      when (intent?.action) {
        Intent.ACTION_SCREEN_OFF -> {
          engine.onScreenOff()
        }
        Intent.ACTION_USER_PRESENT -> {
          // Immediately re-evaluate if a protected app was already open on screen when unlocked
          val topPkg = queryCurrentForegroundPackageSingleShot()
          when (val decision = engine.evaluateAfterUserPresent(topPkg)) {
            is InterceptionDecision.RequireLock -> {
              launchLockIntercept(decision.packageName)
            }
            else -> {}
          }
        }
      }
    }
  }

  override fun onServiceConnected() {
    super.onServiceConnected()
    try {
      serviceInfo = (serviceInfo ?: AccessibilityServiceInfo()).apply {
        eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
        feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
        notificationTimeout = 0L
        flags = AccessibilityServiceInfo.DEFAULT
      }
    } catch (_: Exception) {
    }

    registerScreenStateReceiver()
    engine.onServiceConnected()
  }

  private fun registerScreenStateReceiver() {
    if (isReceiverRegistered) return
    try {
      val filter = IntentFilter().apply {
        addAction(Intent.ACTION_SCREEN_OFF)
        addAction(Intent.ACTION_USER_PRESENT)
      }
      ContextCompat.registerReceiver(
        this,
        screenStateReceiver,
        filter,
        ContextCompat.RECEIVER_NOT_EXPORTED
      )
      isReceiverRegistered = true
    } catch (_: Exception) {
    }
  }

  private fun unregisterScreenStateReceiver() {
    if (!isReceiverRegistered) return
    try {
      unregisterReceiver(screenStateReceiver)
    } catch (_: Exception) {
    } finally {
      isReceiverRegistered = false
    }
  }

  override fun onAccessibilityEvent(event: AccessibilityEvent?) {
    if (event == null) return
    if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return

    // Ignore non-activity transient window classes like Toast popups or IME windows
    val cls = event.className?.toString().orEmpty()
    if (
      cls.contains("Toast", ignoreCase = true) ||
      cls.contains("inputmethod", ignoreCase = true) ||
      cls.contains("SoftInputWindow", ignoreCase = true)
    ) {
      return
    }

    val pkgName = event.packageName?.toString()
    when (val decision = engine.evaluateForegroundEvent(pkgName, event.eventType)) {
      is InterceptionDecision.RequireLock -> {
        launchLockIntercept(decision.packageName)
      }
      else -> {
        // Ignored, already unlocked, or duplicate suppressed
      }
    }
  }

  /**
   * Single-shot UsageStats check invoked ONLY on [Intent.ACTION_USER_PRESENT] (never polled)
   * when Usage Access is granted, ensuring an already-open protected app is re-locked immediately
   * after the device screen turns off and unlocks.
   */
  private fun queryCurrentForegroundPackageSingleShot(): String? {
    if (!AppLockEnforcementEngine.checkUsageStatsPermission(applicationContext)) {
      return null
    }
    return try {
      val usm = getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager ?: return null
      val endTime = System.currentTimeMillis()
      val startTime = endTime - 15_000L
      val usageEvents = usm.queryEvents(startTime, endTime) ?: return null
      val event = UsageEvents.Event()
      var latestPkg: String? = null
      while (usageEvents.hasNextEvent()) {
        usageEvents.getNextEvent(event)
        @Suppress("DEPRECATION")
        if (
          event.eventType == UsageEvents.Event.ACTIVITY_RESUMED ||
          event.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND
        ) {
          if (!event.packageName.isNullOrBlank()) {
            latestPkg = event.packageName
          }
        }
      }
      latestPkg
    } catch (_: Exception) {
      null
    }
  }

  private fun launchLockIntercept(lockedPackage: String) {
    try {
      val lockIntent = Intent(this, AppLockInterceptActivity::class.java).apply {
        putExtra(AppLockInterceptActivity.EXTRA_LOCKED_PACKAGE, lockedPackage)
        addFlags(
          Intent.FLAG_ACTIVITY_NEW_TASK or
            Intent.FLAG_ACTIVITY_CLEAR_TOP or
            Intent.FLAG_ACTIVITY_SINGLE_TOP or
            Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS or
            Intent.FLAG_ACTIVITY_NO_ANIMATION or
            Intent.FLAG_ACTIVITY_NO_USER_ACTION
        )
      }
      startActivity(lockIntent)
    } catch (_: Exception) {
      engine.onChallengeCancelled(lockedPackage)
    }
  }

  override fun onInterrupt() {
    // No-op: service does not produce continuous feedback
  }

  override fun onUnbind(intent: Intent?): Boolean {
    unregisterScreenStateReceiver()
    engine.onServiceDisconnected()
    return super.onUnbind(intent)
  }

  override fun onDestroy() {
    unregisterScreenStateReceiver()
    engine.onServiceDisconnected()
    super.onDestroy()
  }
}
