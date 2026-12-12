package com.example.data

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import com.example.data.model.AppInfo
import com.example.ui.components.Pin3DStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

class AppLockRepository(private val context: Context) {

  private val prefs: SharedPreferences =
    context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  private val _selectedPackages = MutableStateFlow(readStoredPackages())
  val selectedPackages: StateFlow<Set<String>> = _selectedPackages.asStateFlow()

  private val _globalPin3DStyle = MutableStateFlow(readGlobalPin3DStyle())
  val globalPin3DStyle: StateFlow<Pin3DStyle> = _globalPin3DStyle.asStateFlow()

  private val _perAppPin3DStyles = MutableStateFlow(readPerAppPin3DStyles())
  val perAppPin3DStyles: StateFlow<Map<String, Pin3DStyle>> = _perAppPin3DStyles.asStateFlow()

  private val prefListener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
    when (key) {
      KEY_SELECTED_PACKAGES -> _selectedPackages.value = readStoredPackages()
      KEY_GLOBAL_PIN_3D_STYLE -> _globalPin3DStyle.value = readGlobalPin3DStyle()
      KEY_PER_APP_PIN_3D_STYLES -> _perAppPin3DStyles.value = readPerAppPin3DStyles()
    }
  }

  init {
    prefs.registerOnSharedPreferenceChangeListener(prefListener)
  }

  private fun readStoredPackages(): Set<String> {
    return prefs.getStringSet(KEY_SELECTED_PACKAGES, emptySet())?.toSet() ?: emptySet()
  }

  private fun readGlobalPin3DStyle(): Pin3DStyle {
    val raw = prefs.getString(KEY_GLOBAL_PIN_3D_STYLE, Pin3DStyle.NEON_GLASS_3D.storageKey)
    return Pin3DStyle.fromStorageKey(raw)
  }

  private fun readPerAppPin3DStyles(): Map<String, Pin3DStyle> {
    val rawSet = prefs.getStringSet(KEY_PER_APP_PIN_3D_STYLES, emptySet()) ?: emptySet()
    val map = mutableMapOf<String, Pin3DStyle>()
    for (entry in rawSet) {
      val parts = entry.split("=", limit = 2)
      if (parts.size == 2 && parts[0].isNotBlank() && parts[1].isNotBlank()) {
        map[parts[0].trim()] = Pin3DStyle.fromStorageKey(parts[1].trim())
      }
    }
    return map
  }

  fun setGlobalPin3DStyle(style: Pin3DStyle) {
    prefs.edit().putString(KEY_GLOBAL_PIN_3D_STYLE, style.storageKey).commit()
    _globalPin3DStyle.value = style
    instance?._globalPin3DStyle?.value = style
  }

  fun setAppPin3DStyle(packageName: String, style: Pin3DStyle?) {
    if (packageName.isBlank()) return
    val updated = readPerAppPin3DStyles().toMutableMap()
    if (style == null) {
      updated.remove(packageName)
    } else {
      updated[packageName] = style
    }
    val encoded = updated.entries.map { "${it.key}=${it.value.storageKey}" }.toSet()
    prefs.edit().putStringSet(KEY_PER_APP_PIN_3D_STYLES, encoded).commit()
    _perAppPin3DStyles.value = updated
    instance?._perAppPin3DStyles?.value = updated
  }

  fun getEffectivePin3DStyle(packageName: String?): Pin3DStyle {
    if (!packageName.isNullOrBlank()) {
      val overrideStyle = _perAppPin3DStyles.value[packageName] ?: readPerAppPin3DStyles()[packageName]
      if (overrideStyle != null) return overrideStyle
    }
    return _globalPin3DStyle.value
  }

  suspend fun discoverInstalledApps(): List<AppInfo> = withContext(Dispatchers.IO) {
    val pm = context.packageManager
    val ownPackage = context.packageName

    val launcherIntent = Intent(Intent.ACTION_MAIN).apply {
      addCategory(Intent.CATEGORY_LAUNCHER)
    }

    val flags = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
      PackageManager.MATCH_ALL
    } else {
      0
    }

    val resolveInfos: List<ResolveInfo> = try {
      pm.queryIntentActivities(launcherIntent, flags)
    } catch (_: Exception) {
      emptyList()
    }

    // Deduplicate by packageName and exclude own package
    val seenPackages = mutableSetOf<String>()
    val result = mutableListOf<AppInfo>()

    for (info in resolveInfos) {
      val pkg = info.activityInfo?.packageName ?: continue
      if (pkg == ownPackage || seenPackages.contains(pkg)) {
        continue
      }
      seenPackages.add(pkg)

      val label = try {
        info.loadLabel(pm)?.toString()?.trim()
      } catch (_: Exception) {
        null
      } ?: pkg

      val icon = try {
        info.loadIcon(pm)
      } catch (_: Exception) {
        null
      }

      result.add(
        AppInfo(
          packageName = pkg,
          name = if (label.isNotEmpty()) label else pkg,
          icon = icon
        )
      )
    }

    // Stable alphabetical sort
    result.sortBy { it.name.lowercase() }

    // Revalidate stored packages only when launcher discovery returned packages
    if (seenPackages.isNotEmpty()) {
      revalidateStoredPackages(seenPackages)
    }

    result
  }

  fun saveSelectedPackages(packages: Set<String>) {
    val sanitized = packages.filter { it.isNotBlank() && it != context.packageName }.toSet()
    val previousCount = _selectedPackages.value.size
    prefs.edit().putStringSet(KEY_SELECTED_PACKAGES, sanitized).commit()
    _selectedPackages.value = sanitized
    instance?._selectedPackages?.value = sanitized

    if (previousCount != sanitized.size) {
      SecurityEventRepository.getInstance(context).logEvent(
        title = "Protected Apps Updated",
        description = "Guarded application list updated: ${sanitized.size} app(s) selected",
        type = com.example.data.model.SecurityEventType.SYSTEM
      )
    }
  }

  private fun revalidateStoredPackages(availablePackages: Set<String>) {
    val current = readStoredPackages()
    val valid = current.filter { availablePackages.contains(it) }.toSet()
    if (valid.size != current.size) {
      saveSelectedPackages(valid)
    }
  }

  fun revalidateAgainstAvailable(availablePackages: Set<String>) {
    revalidateStoredPackages(availablePackages)
  }

  companion object {
    private const val PREFS_NAME = "advanced_app_lock_selections"
    private const val KEY_SELECTED_PACKAGES = "selected_package_names"
    private const val KEY_GLOBAL_PIN_3D_STYLE = "global_pin_3d_style"
    private const val KEY_PER_APP_PIN_3D_STYLES = "per_app_pin_3d_styles"

    @Volatile
    private var instance: AppLockRepository? = null

    fun getInstance(context: Context): AppLockRepository {
      return instance ?: synchronized(this) {
        instance ?: AppLockRepository(context.applicationContext).also { instance = it }
      }
    }
  }
}
