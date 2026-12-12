package com.example.data

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import android.provider.OpenableColumns
import com.example.data.model.SecurityEventType
import com.example.ui.animation.AnimationQualityPreset
import com.example.ui.animation.Catalog30Animations
import com.example.ui.animation.DayNightAmbienceMode
import com.example.ui.animation.VisualEffectType
import com.example.ui.theme.AppTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.nio.charset.StandardCharsets

data class BackupFileInfo(
  val fileName: String,
  val fileSizeBytes: Long,
  val schemaVersion: Int,
  val appVersionName: String,
  val exportedAtEpochMs: Long,
  val settingsCount: Int,
  val protectedAppsCount: Int
)

data class LastBackupStatus(
  val timestampEpochMs: Long,
  val isSuccess: Boolean,
  val summary: String,
  val fileName: String,
  val exportedSettingsCount: Int
)

data class LastRestoreStatus(
  val timestampEpochMs: Long,
  val isSuccess: Boolean,
  val summary: String,
  val fileName: String,
  val restoredSettings: List<String>,
  val skippedSettings: List<String>
)

data class ValidatedSettingsPayload(
  val protectedPackages: Set<String>?,
  val entryAnimationId: Int?,
  val unlockAnimationId: Int?,
  val animationSpeed: Float?,
  val reducedMotion: Boolean?,
  val soundEffectsEnabled: Boolean?,
  val hapticFeedback: Boolean?,
  val batterySaverEnabled: Boolean?,
  val theme: AppTheme?,
  val forceDarkTheme: Boolean?,
  val stealthMode: Boolean?,
  val autoLockOnExit: Boolean?,
  val inactivityTimeoutSeconds: Int?,
  val requireAuthForSettings: Boolean?,
  val lockOnScreenOff: Boolean?,
  val intruderThreshold: Int?,
  val dayNightAmbienceMode: DayNightAmbienceMode? = null,
  val animationQualityPreset: AnimationQualityPreset? = null,
  val enabledVisualEffects: Set<VisualEffectType>? = null
)

data class ValidatedBackupPreview(
  val fileName: String,
  val fileSizeBytes: Long,
  val schemaVersion: Int,
  val appVersionName: String,
  val exportedAtEpochMs: Long,
  val payload: ValidatedSettingsPayload,
  val restorableSettings: List<String>,
  val skippedSettings: List<String>
)

sealed class BackupExportResult {
  data class Success(
    val jsonContent: String,
    val fileInfo: BackupFileInfo,
    val status: LastBackupStatus
  ) : BackupExportResult()

  data class Cancelled(val message: String) : BackupExportResult()
  data class Failure(val errorMessage: String) : BackupExportResult()
}

sealed class BackupValidationResult {
  data class Valid(val preview: ValidatedBackupPreview) : BackupValidationResult()
  data class Cancelled(val message: String) : BackupValidationResult()
  data class Invalid(val errorMessage: String) : BackupValidationResult()
}

sealed class RestoreApplyResult {
  data class Success(val status: LastRestoreStatus) : RestoreApplyResult()
  data class AuthenticationRequired(val message: String) : RestoreApplyResult()
  data class Unauthorized(val message: String) : RestoreApplyResult()
  data class Failed(val errorMessage: String, val rolledBack: Boolean) : RestoreApplyResult()
}

private data class SettingsSnapshot(
  val protectedPackages: Set<String>,
  val entryAnimationId: Int,
  val unlockAnimationId: Int,
  val animationSpeed: Float,
  val reducedMotion: Boolean,
  val soundEffectsEnabled: Boolean,
  val hapticFeedback: Boolean,
  val batterySaverEnabled: Boolean,
  val theme: AppTheme,
  val forceDarkTheme: Boolean,
  val stealthMode: Boolean,
  val autoLockOnExit: Boolean,
  val inactivityTimeoutSeconds: Int,
  val requireAuthForSettings: Boolean,
  val lockOnScreenOff: Boolean,
  val intruderThreshold: Int,
  val dayNightAmbienceMode: DayNightAmbienceMode,
  val animationQualityPreset: AnimationQualityPreset,
  val enabledVisualEffects: Set<VisualEffectType>
)

class BackupRestoreRepository(context: Context) {
  private val appContext = context.applicationContext
  private val prefs: SharedPreferences =
    appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  private val appLockRepo by lazy { AppLockRepository.getInstance(appContext) }
  private val themeRepo by lazy { ThemeRepository.getInstance(appContext) }
  private val biometricRepo by lazy { BiometricRepository.getInstance(appContext) }
  private val autoLockRepo by lazy { AutoLockRepository.getInstance(appContext) }
  private val securityEventRepo by lazy { SecurityEventRepository.getInstance(appContext) }
  private val authRepo by lazy { AuthRepository.getInstance(appContext) }
  private val decoyRepo by lazy { DecoyRepository.getInstance(appContext) }
  private val settingsProtectionManager by lazy { SettingsProtectionManager.getInstance() }

  private val _lastBackupStatus = MutableStateFlow(loadLastBackupStatus())
  val lastBackupStatus: StateFlow<LastBackupStatus?> = _lastBackupStatus.asStateFlow()

  private val _lastRestoreStatus = MutableStateFlow(loadLastRestoreStatus())
  val lastRestoreStatus: StateFlow<LastRestoreStatus?> = _lastRestoreStatus.asStateFlow()

  private val _lastBackupFileInfo = MutableStateFlow(loadBackupFileInfo())
  val lastBackupFileInfo: StateFlow<BackupFileInfo?> = _lastBackupFileInfo.asStateFlow()

  private val _pendingRestorePreview = MutableStateFlow<ValidatedBackupPreview?>(null)
  val pendingRestorePreview: StateFlow<ValidatedBackupPreview?> = _pendingRestorePreview.asStateFlow()

  private val _uiBannerMessage = MutableStateFlow<Pair<String, Boolean>?>(null) // Pair(message, isError)
  val uiBannerMessage: StateFlow<Pair<String, Boolean>?> = _uiBannerMessage.asStateFlow()

  internal var simulateFailureDuringApplyForTest: Boolean = false

  private val prefListener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
    when (key) {
      KEY_LAST_BACKUP_JSON -> _lastBackupStatus.value = loadLastBackupStatus()
      KEY_LAST_RESTORE_JSON -> _lastRestoreStatus.value = loadLastRestoreStatus()
      KEY_FILE_INFO_JSON -> _lastBackupFileInfo.value = loadBackupFileInfo()
    }
  }

  init {
    prefs.registerOnSharedPreferenceChangeListener(prefListener)
  }

  fun clearBannerMessage() {
    _uiBannerMessage.value = null
  }

  fun cancelPendingRestore() {
    _pendingRestorePreview.value = null
    _uiBannerMessage.value = Pair("Restore cancelled. Current settings were not modified.", false)
  }

  fun onSafExportCancelled() {
    _uiBannerMessage.value = Pair("Backup export cancelled. No file was created.", false)
  }

  fun onSafImportCancelled() {
    _uiBannerMessage.value = Pair("Backup file selection cancelled. Current settings remain intact.", false)
  }

  /**
   * Checks whether master authentication is currently required before applying a restore.
   */
  fun isAuthenticationRequiredForRestore(): Boolean {
    if (decoyRepo.isDecoySessionActive.value) return true
    return autoLockRepo.requireAuthForSettings.value &&
      authRepo.isConfigured &&
      !settingsProtectionManager.isSessionActive()
  }

  /**
   * Checks whether the app is currently inside a Decoy Mode session.
   * Decoy Mode must never authorize privileged backup restoration.
   */
  fun isDecoyModeActive(): Boolean {
    return decoyRepo.isDecoySessionActive.value
  }

  /**
   * Creates a validated JSON backup string of all supported non-sensitive settings.
   * Strictly excludes PINs, passwords, patterns, hashes, salts, decoy credentials, and biometric data.
   */
  fun createBackupPayload(fileName: String = DEFAULT_BACKUP_FILENAME): BackupExportResult {
    return try {
      val now = System.currentTimeMillis()
      val snapshot = captureCurrentSnapshot()

      // Validate current settings before exporting
      val validPackages = snapshot.protectedPackages
        .filter { isValidPackageName(it) && it != appContext.packageName }
        .sorted()
      val validEntryAnim = snapshot.entryAnimationId.coerceIn(1, 30)
      val validUnlockAnim = snapshot.unlockAnimationId.coerceIn(1, 30)
      val validSpeed = snapshot.animationSpeed.coerceIn(0.5f, 2.0f)
      val validTimeout = if (snapshot.inactivityTimeoutSeconds in AutoLockRepository.VALID_TIMEOUTS) {
        snapshot.inactivityTimeoutSeconds
      } else {
        AutoLockRepository.DEFAULT_INACTIVITY_TIMEOUT
      }
      val validThreshold = snapshot.intruderThreshold.coerceIn(1, 20)

      val settingsObj = JSONObject().apply {
        put(FIELD_PROTECTED_PACKAGES, JSONArray(validPackages))
        put(FIELD_ENTRY_ANIMATION_ID, validEntryAnim)
        put(FIELD_UNLOCK_ANIMATION_ID, validUnlockAnim)
        put(FIELD_ANIMATION_SPEED, validSpeed.toDouble())
        put(FIELD_REDUCED_MOTION, snapshot.reducedMotion)
        put(FIELD_SOUND_EFFECTS, snapshot.soundEffectsEnabled)
        put(FIELD_HAPTIC_FEEDBACK, snapshot.hapticFeedback)
        put(FIELD_BATTERY_SAVER, snapshot.batterySaverEnabled)
        put(FIELD_THEME, snapshot.theme.name)
        put(FIELD_FORCE_DARK, snapshot.forceDarkTheme)
        put(FIELD_STEALTH_MODE, snapshot.stealthMode)
        put(FIELD_AUTO_LOCK_ON_EXIT, snapshot.autoLockOnExit)
        put(FIELD_INACTIVITY_TIMEOUT, validTimeout)
        put(FIELD_REQUIRE_AUTH_SETTINGS, snapshot.requireAuthForSettings)
        put(FIELD_LOCK_ON_SCREEN_OFF, snapshot.lockOnScreenOff)
        put(FIELD_INTRUDER_THRESHOLD, validThreshold)
        put(FIELD_DAY_NIGHT_AMBIENCE, snapshot.dayNightAmbienceMode.name)
        put(FIELD_ANIMATION_QUALITY_PRESET, snapshot.animationQualityPreset.name)
        put(
          FIELD_ENABLED_VISUAL_EFFECTS,
          JSONArray(snapshot.enabledVisualEffects.map { it.name }.sorted())
        )
      }

      val rootObj = JSONObject().apply {
        put(HEADER_BACKUP_FORMAT, BACKUP_FORMAT_IDENTIFIER)
        put(HEADER_SCHEMA_VERSION, CURRENT_SCHEMA_VERSION)
        put(HEADER_APP_VERSION_NAME, APP_VERSION_NAME)
        put(HEADER_APP_VERSION_CODE, APP_VERSION_CODE)
        put(HEADER_EXPORTED_AT, now)
        put(HEADER_CONTAINS_SECRETS, false)
        put(HEADER_SETTINGS, settingsObj)
      }

      val jsonString = rootObj.toString(2)

      // Defensive security audit: verify no forbidden keys exist in generated JSON
      for (forbidden in FORBIDDEN_SECRET_KEYS) {
        if (settingsObj.has(forbidden) || rootObj.has(forbidden)) {
          return BackupExportResult.Failure("Security violation prevented: forbidden key detected.")
        }
      }

      val bytesSize = jsonString.toByteArray(StandardCharsets.UTF_8).size.toLong()
      val fileInfo = BackupFileInfo(
        fileName = fileName,
        fileSizeBytes = bytesSize,
        schemaVersion = CURRENT_SCHEMA_VERSION,
        appVersionName = APP_VERSION_NAME,
        exportedAtEpochMs = now,
        settingsCount = TOTAL_EXPORTED_SETTING_KEYS,
        protectedAppsCount = validPackages.size
      )

      val status = LastBackupStatus(
        timestampEpochMs = now,
        isSuccess = true,
        summary = "Exported $TOTAL_EXPORTED_SETTING_KEYS non-sensitive preferences (${validPackages.size} protected apps) to $fileName.",
        fileName = fileName,
        exportedSettingsCount = TOTAL_EXPORTED_SETTING_KEYS
      )

      saveLastBackupStatus(status)
      saveBackupFileInfo(fileInfo)
      _uiBannerMessage.value = Pair(status.summary, false)

      securityEventRepo.logEvent(
        title = "Settings Backup Created",
        description = "Exported $TOTAL_EXPORTED_SETTING_KEYS non-sensitive settings to local backup archive.",
        type = SecurityEventType.SYSTEM,
        authMethod = "Backup Engine",
        details = "Schema v$CURRENT_SCHEMA_VERSION archive created. Credentials and biometric data excluded."
      )

      BackupExportResult.Success(
        jsonContent = jsonString,
        fileInfo = fileInfo,
        status = status
      )
    } catch (e: Exception) {
      val failStatus = LastBackupStatus(
        timestampEpochMs = System.currentTimeMillis(),
        isSuccess = false,
        summary = "Backup creation failed: ${e.message ?: "Unexpected error"}",
        fileName = fileName,
        exportedSettingsCount = 0
      )
      saveLastBackupStatus(failStatus)
      _uiBannerMessage.value = Pair(failStatus.summary, true)
      BackupExportResult.Failure(failStatus.summary)
    }
  }

  /**
   * Writes the backup JSON to a user-chosen Storage Access Framework (SAF) Uri.
   */
  fun exportBackupToUri(uri: Uri?): BackupExportResult {
    if (uri == null) {
      onSafExportCancelled()
      return BackupExportResult.Cancelled("Backup export cancelled by user.")
    }

    val resolvedName = resolveDisplayName(uri) ?: DEFAULT_BACKUP_FILENAME
    return try {
      val payloadResult = createBackupPayload(resolvedName)
      if (payloadResult !is BackupExportResult.Success) {
        return payloadResult
      }

      val outputStream = appContext.contentResolver.openOutputStream(uri, "wt")
        ?: appContext.contentResolver.openOutputStream(uri)
        ?: throw IllegalStateException("Unable to open destination file stream.")

      outputStream.use { stream ->
        val bytes = payloadResult.jsonContent.toByteArray(StandardCharsets.UTF_8)
        stream.write(bytes)
        stream.flush()
      }

      payloadResult
    } catch (e: Exception) {
      val errorMsg = "Failed to write backup file ($resolvedName): ${e.message ?: "I/O error"}"
      val failStatus = LastBackupStatus(
        timestampEpochMs = System.currentTimeMillis(),
        isSuccess = false,
        summary = errorMsg,
        fileName = resolvedName,
        exportedSettingsCount = 0
      )
      saveLastBackupStatus(failStatus)
      _uiBannerMessage.value = Pair(errorMsg, true)
      BackupExportResult.Failure(errorMsg)
    }
  }

  /**
   * Reads and validates a backup file from a Storage Access Framework (SAF) Uri.
   * Does not modify current settings; stages a ValidatedBackupPreview for user confirmation.
   */
  fun inspectAndStageBackupUri(uri: Uri?): BackupValidationResult {
    if (uri == null) {
      onSafImportCancelled()
      return BackupValidationResult.Cancelled("Backup selection cancelled.")
    }

    val resolvedName = resolveDisplayName(uri) ?: "selected_backup.json"
    return try {
      val declaredSize = resolveFileSize(uri)
      if (declaredSize > MAX_BACKUP_FILE_BYTES) {
        val msg = "Backup file rejected: file size ($declaredSize bytes) exceeds maximum safe limit (${MAX_BACKUP_FILE_BYTES / 1024} KB)."
        recordFailedRestoreValidation(resolvedName, msg)
        return BackupValidationResult.Invalid(msg)
      }

      val inputStream = appContext.contentResolver.openInputStream(uri)
        ?: throw IllegalStateException("Unable to open selected backup file.")

      val rawBytes = inputStream.use { stream ->
        val buffer = ByteArrayOutputStream()
        val chunk = ByteArray(4096)
        var totalRead = 0
        while (true) {
          val read = stream.read(chunk)
          if (read == -1) break
          totalRead += read
          if (totalRead > MAX_BACKUP_FILE_BYTES) {
            throw IllegalArgumentException("Backup file exceeds maximum safe limit (${MAX_BACKUP_FILE_BYTES / 1024} KB).")
          }
          buffer.write(chunk, 0, read)
        }
        buffer.toByteArray()
      }

      validateAndStageBackupBytes(rawBytes, resolvedName)
    } catch (e: Exception) {
      val msg = e.message ?: "Unable to read selected backup file."
      recordFailedRestoreValidation(resolvedName, msg)
      BackupValidationResult.Invalid(msg)
    }
  }

  /**
   * Validates raw backup bytes/JSON string and stages a preview if valid.
   */
  fun validateAndStageBackupBytes(
    rawBytes: ByteArray,
    fileName: String = DEFAULT_BACKUP_FILENAME
  ): BackupValidationResult {
    if (rawBytes.isEmpty()) {
      val msg = "Backup file is empty."
      recordFailedRestoreValidation(fileName, msg)
      return BackupValidationResult.Invalid(msg)
    }

    if (rawBytes.size > MAX_BACKUP_FILE_BYTES) {
      val msg = "Backup file rejected: size (${rawBytes.size} bytes) exceeds maximum limit (${MAX_BACKUP_FILE_BYTES / 1024} KB)."
      recordFailedRestoreValidation(fileName, msg)
      return BackupValidationResult.Invalid(msg)
    }

    val rawJson = try {
      String(rawBytes, StandardCharsets.UTF_8)
    } catch (_: Exception) {
      val msg = "Backup file is not valid UTF-8 text."
      recordFailedRestoreValidation(fileName, msg)
      return BackupValidationResult.Invalid(msg)
    }

    return validateAndStageBackupJson(rawJson, fileName, rawBytes.size.toLong())
  }

  /**
   * Parses and validates a JSON backup string, checking format, schemaVersion, package names,
   * types, ranges, and rejecting any secret/credential fields.
   */
  fun validateAndStageBackupJson(
    rawJson: String,
    fileName: String = DEFAULT_BACKUP_FILENAME,
    fileSizeBytes: Long = rawJson.toByteArray(StandardCharsets.UTF_8).size.toLong()
  ): BackupValidationResult {
    if (rawJson.isBlank()) {
      val msg = "Backup file is empty or blank."
      recordFailedRestoreValidation(fileName, msg)
      return BackupValidationResult.Invalid(msg)
    }

    if (fileSizeBytes > MAX_BACKUP_FILE_BYTES) {
      val msg = "Backup payload exceeds maximum allowed size (${MAX_BACKUP_FILE_BYTES / 1024} KB)."
      recordFailedRestoreValidation(fileName, msg)
      return BackupValidationResult.Invalid(msg)
    }

    val rootObj = try {
      JSONObject(rawJson)
    } catch (_: Exception) {
      val msg = "Malformed backup file: content is not valid JSON."
      recordFailedRestoreValidation(fileName, msg)
      return BackupValidationResult.Invalid(msg)
    }

    val formatId = rootObj.optString(HEADER_BACKUP_FORMAT, "")
    if (formatId != BACKUP_FORMAT_IDENTIFIER) {
      val msg = "Unrecognized backup format. Expected '$BACKUP_FORMAT_IDENTIFIER'."
      recordFailedRestoreValidation(fileName, msg)
      return BackupValidationResult.Invalid(msg)
    }

    if (!rootObj.has(HEADER_SCHEMA_VERSION) || rootObj.opt(HEADER_SCHEMA_VERSION) !is Int) {
      val msg = "Missing or invalid backup schemaVersion."
      recordFailedRestoreValidation(fileName, msg)
      return BackupValidationResult.Invalid(msg)
    }

    val schemaVersion = rootObj.getInt(HEADER_SCHEMA_VERSION)
    if (schemaVersion != CURRENT_SCHEMA_VERSION) {
      val msg = "Unsupported backup schema version (v$schemaVersion). Supported version is v$CURRENT_SCHEMA_VERSION."
      recordFailedRestoreValidation(fileName, msg)
      return BackupValidationResult.Invalid(msg)
    }

    val settingsObj = rootObj.optJSONObject(HEADER_SETTINGS)
    if (settingsObj == null) {
      val msg = "Corrupted backup file: missing 'settings' configuration block."
      recordFailedRestoreValidation(fileName, msg)
      return BackupValidationResult.Invalid(msg)
    }

    val appVersionName = rootObj.optString(HEADER_APP_VERSION_NAME, APP_VERSION_NAME)
      .takeIf { it.isNotBlank() } ?: APP_VERSION_NAME
    val exportedAt = rootObj.optLong(HEADER_EXPORTED_AT, System.currentTimeMillis())

    val restorableDescriptions = mutableListOf<String>()
    val skippedDescriptions = mutableListOf<String>()

    // Check root object for any injected secret keys
    val rootKeys = rootObj.keys()
    while (rootKeys.hasNext()) {
      val key = rootKeys.next()
      if (key.lowercase() in FORBIDDEN_SECRET_KEYS) {
        skippedDescriptions.add("$key (Rejected: authentication secrets are never restored)")
      }
    }

    // Check settings object for unknown or forbidden keys first
    val settingsKeys = settingsObj.keys()
    while (settingsKeys.hasNext()) {
      val key = settingsKeys.next()
      if (key.lowercase() in FORBIDDEN_SECRET_KEYS) {
        skippedDescriptions.add("$key (Rejected: authentication/credential data excluded)")
      } else if (key !in SUPPORTED_SETTING_KEYS) {
        skippedDescriptions.add("$key (Skipped: unknown setting field)")
      }
    }

    // 1. Validate protectedPackages
    var validPackagesSet: Set<String>? = null
    if (settingsObj.has(FIELD_PROTECTED_PACKAGES)) {
      val rawPackages = settingsObj.opt(FIELD_PROTECTED_PACKAGES)
      if (rawPackages is JSONArray) {
        val parsedPackages = mutableSetOf<String>()
        var invalidPkgCount = 0
        for (i in 0 until rawPackages.length()) {
          val item = rawPackages.opt(i)
          if (item is String && isValidPackageName(item) && item != appContext.packageName) {
            parsedPackages.add(item)
          } else {
            invalidPkgCount++
          }
        }
        validPackagesSet = parsedPackages
        restorableDescriptions.add("Protected Apps (${parsedPackages.size} valid package(s))")
        if (invalidPkgCount > 0) {
          skippedDescriptions.add("Protected Apps ($invalidPkgCount invalid package name(s) skipped)")
        }
      } else {
        skippedDescriptions.add("$FIELD_PROTECTED_PACKAGES (Invalid type; expected array)")
      }
    } else {
      skippedDescriptions.add("$FIELD_PROTECTED_PACKAGES (Not present; current app selection preserved)")
    }

    // 2. Validate entryAnimationId
    var validEntryAnimId: Int? = null
    if (settingsObj.has(FIELD_ENTRY_ANIMATION_ID)) {
      val rawVal = settingsObj.opt(FIELD_ENTRY_ANIMATION_ID)
      if (rawVal is Int && rawVal in 1..30) {
        validEntryAnimId = rawVal
        val presetName = Catalog30Animations.find { it.id == rawVal }?.name ?: "Preset #$rawVal"
        restorableDescriptions.add("Entry Animation ($presetName)")
      } else {
        skippedDescriptions.add("$FIELD_ENTRY_ANIMATION_ID (Invalid preset ID; must be 1..30)")
      }
    }

    // 3. Validate unlockAnimationId
    var validUnlockAnimId: Int? = null
    if (settingsObj.has(FIELD_UNLOCK_ANIMATION_ID)) {
      val rawVal = settingsObj.opt(FIELD_UNLOCK_ANIMATION_ID)
      if (rawVal is Int && rawVal in 1..30) {
        validUnlockAnimId = rawVal
        val presetName = Catalog30Animations.find { it.id == rawVal }?.name ?: "Preset #$rawVal"
        restorableDescriptions.add("Unlock Animation ($presetName)")
      } else {
        skippedDescriptions.add("$FIELD_UNLOCK_ANIMATION_ID (Invalid preset ID; must be 1..30)")
      }
    }

    // 4. Validate animationSpeed
    var validAnimSpeed: Float? = null
    if (settingsObj.has(FIELD_ANIMATION_SPEED)) {
      val rawVal = settingsObj.opt(FIELD_ANIMATION_SPEED)
      if (rawVal is Number) {
        val speed = rawVal.toFloat()
        if (!speed.isNaN() && speed in 0.5f..2.0f) {
          validAnimSpeed = speed
          restorableDescriptions.add("Animation Playback Speed (${speed}x)")
        } else {
          skippedDescriptions.add("$FIELD_ANIMATION_SPEED (Out of range 0.5x..2.0x)")
        }
      } else {
        skippedDescriptions.add("$FIELD_ANIMATION_SPEED (Invalid type; expected number)")
      }
    }

    // 5. Validate reducedMotion
    val validReducedMotion = parseStrictBoolean(
      settingsObj,
      FIELD_REDUCED_MOTION,
      "Reduced Motion",
      restorableDescriptions,
      skippedDescriptions
    )

    // 6. Validate soundEffectsEnabled
    val validSoundEffects = parseStrictBoolean(
      settingsObj,
      FIELD_SOUND_EFFECTS,
      "Sound Preferences",
      restorableDescriptions,
      skippedDescriptions
    )

    // 7. Validate hapticFeedback
    val validHaptic = parseStrictBoolean(
      settingsObj,
      FIELD_HAPTIC_FEEDBACK,
      "Tactile Haptic Feedback",
      restorableDescriptions,
      skippedDescriptions
    )

    // 8. Validate batterySaverEnabled
    val validBatterySaver = parseStrictBoolean(
      settingsObj,
      FIELD_BATTERY_SAVER,
      "Battery Saver Optimization",
      restorableDescriptions,
      skippedDescriptions
    )

    // 9. Validate theme
    var validTheme: AppTheme? = null
    if (settingsObj.has(FIELD_THEME)) {
      val rawTheme = settingsObj.opt(FIELD_THEME)
      if (rawTheme is String) {
        val matched = AppTheme.entries.find { it.name == rawTheme }
        if (matched != null) {
          validTheme = matched
          restorableDescriptions.add("Visual Theme (${matched.name.replace('_', ' ')})")
        } else {
          skippedDescriptions.add("$FIELD_THEME (Unknown theme '$rawTheme')")
        }
      } else {
        skippedDescriptions.add("$FIELD_THEME (Invalid type; expected string)")
      }
    }

    // 10. Validate forceDarkTheme
    val validForceDark = parseStrictBoolean(
      settingsObj,
      FIELD_FORCE_DARK,
      "Force Dark Appearance",
      restorableDescriptions,
      skippedDescriptions
    )

    // 11. Validate stealthMode
    val validStealth = parseStrictBoolean(
      settingsObj,
      FIELD_STEALTH_MODE,
      "Stealth Mode",
      restorableDescriptions,
      skippedDescriptions
    )

    // 12. Validate autoLockOnExit
    val validLockOnExit = parseStrictBoolean(
      settingsObj,
      FIELD_AUTO_LOCK_ON_EXIT,
      "Auto-Lock on App Exit",
      restorableDescriptions,
      skippedDescriptions
    )

    // 13. Validate inactivityTimeoutSeconds
    var validInactivityTimeout: Int? = null
    if (settingsObj.has(FIELD_INACTIVITY_TIMEOUT)) {
      val rawTimeout = settingsObj.opt(FIELD_INACTIVITY_TIMEOUT)
      if (rawTimeout is Int && rawTimeout in AutoLockRepository.VALID_TIMEOUTS) {
        validInactivityTimeout = rawTimeout
        val label = if (rawTimeout == 0) "Immediate" else "${rawTimeout}s"
        restorableDescriptions.add("Inactivity Auto-Lock Timer ($label)")
      } else {
        skippedDescriptions.add("$FIELD_INACTIVITY_TIMEOUT (Unsupported timeout value)")
      }
    }

    // 14. Validate requireAuthForSettings
    val validRequireAuthSettings = parseStrictBoolean(
      settingsObj,
      FIELD_REQUIRE_AUTH_SETTINGS,
      "Require Auth for Settings",
      restorableDescriptions,
      skippedDescriptions
    )

    // 15. Validate lockOnScreenOff
    val validLockOnScreenOff = parseStrictBoolean(
      settingsObj,
      FIELD_LOCK_ON_SCREEN_OFF,
      "Lock on Screen Off",
      restorableDescriptions,
      skippedDescriptions
    )

    // 16. Validate intruderThreshold
    var validIntruderThreshold: Int? = null
    if (settingsObj.has(FIELD_INTRUDER_THRESHOLD)) {
      val rawThreshold = settingsObj.opt(FIELD_INTRUDER_THRESHOLD)
      if (rawThreshold is Int && rawThreshold in 1..20) {
        validIntruderThreshold = rawThreshold
        restorableDescriptions.add("Intruder Alert Threshold ($rawThreshold attempts)")
      } else {
        skippedDescriptions.add("$FIELD_INTRUDER_THRESHOLD (Out of range 1..20)")
      }
    }

    // 17. Validate dayNightAmbienceMode
    var validDayNightMode: DayNightAmbienceMode? = null
    if (settingsObj.has(FIELD_DAY_NIGHT_AMBIENCE)) {
      val rawMode = settingsObj.opt(FIELD_DAY_NIGHT_AMBIENCE)
      if (rawMode is String) {
        val matched = DayNightAmbienceMode.entries.find { it.name == rawMode }
        if (matched != null) {
          validDayNightMode = matched
          restorableDescriptions.add("Day/Night Ambience Mode (${matched.displayName})")
        } else {
          skippedDescriptions.add("$FIELD_DAY_NIGHT_AMBIENCE (Unknown ambience mode '$rawMode')")
        }
      } else {
        skippedDescriptions.add("$FIELD_DAY_NIGHT_AMBIENCE (Invalid type; expected string)")
      }
    }

    // 18. Validate animationQualityPreset
    var validQualityPreset: AnimationQualityPreset? = null
    if (settingsObj.has(FIELD_ANIMATION_QUALITY_PRESET)) {
      val rawQuality = settingsObj.opt(FIELD_ANIMATION_QUALITY_PRESET)
      if (rawQuality is String) {
        val matched = AnimationQualityPreset.entries.find { it.name == rawQuality }
        if (matched != null) {
          validQualityPreset = matched
          restorableDescriptions.add("Animation Quality Preset (${matched.displayName})")
        } else {
          skippedDescriptions.add("$FIELD_ANIMATION_QUALITY_PRESET (Unknown quality preset '$rawQuality')")
        }
      } else {
        skippedDescriptions.add("$FIELD_ANIMATION_QUALITY_PRESET (Invalid type; expected string)")
      }
    }

    // 19. Validate enabledVisualEffects
    var validVisualEffects: Set<VisualEffectType>? = null
    if (settingsObj.has(FIELD_ENABLED_VISUAL_EFFECTS)) {
      val rawEffects = settingsObj.opt(FIELD_ENABLED_VISUAL_EFFECTS)
      if (rawEffects is JSONArray) {
        val parsedEffects = mutableSetOf<VisualEffectType>()
        var invalidEffectCount = 0
        for (i in 0 until rawEffects.length()) {
          val item = rawEffects.opt(i)
          val matched = if (item is String) VisualEffectType.entries.find { it.name == item } else null
          if (matched != null) {
            parsedEffects.add(matched)
          } else {
            invalidEffectCount++
          }
        }
        validVisualEffects = parsedEffects
        restorableDescriptions.add("Visual Effects (${parsedEffects.size} active layer(s))")
        if (invalidEffectCount > 0) {
          skippedDescriptions.add("Visual Effects ($invalidEffectCount unknown effect name(s) skipped)")
        }
      } else {
        skippedDescriptions.add("$FIELD_ENABLED_VISUAL_EFFECTS (Invalid type; expected array)")
      }
    }

    if (restorableDescriptions.isEmpty()) {
      val msg = "Backup file contains no valid restorable settings."
      recordFailedRestoreValidation(fileName, msg, skippedDescriptions)
      return BackupValidationResult.Invalid(msg)
    }

    val payload = ValidatedSettingsPayload(
      protectedPackages = validPackagesSet,
      entryAnimationId = validEntryAnimId,
      unlockAnimationId = validUnlockAnimId,
      animationSpeed = validAnimSpeed,
      reducedMotion = validReducedMotion,
      soundEffectsEnabled = validSoundEffects,
      hapticFeedback = validHaptic,
      batterySaverEnabled = validBatterySaver,
      theme = validTheme,
      forceDarkTheme = validForceDark,
      stealthMode = validStealth,
      autoLockOnExit = validLockOnExit,
      inactivityTimeoutSeconds = validInactivityTimeout,
      requireAuthForSettings = validRequireAuthSettings,
      lockOnScreenOff = validLockOnScreenOff,
      intruderThreshold = validIntruderThreshold,
      dayNightAmbienceMode = validDayNightMode,
      animationQualityPreset = validQualityPreset,
      enabledVisualEffects = validVisualEffects
    )

    val preview = ValidatedBackupPreview(
      fileName = fileName,
      fileSizeBytes = fileSizeBytes,
      schemaVersion = schemaVersion,
      appVersionName = appVersionName,
      exportedAtEpochMs = exportedAt,
      payload = payload,
      restorableSettings = restorableDescriptions,
      skippedSettings = skippedDescriptions
    )

    _pendingRestorePreview.value = preview
    _uiBannerMessage.value = Pair(
      "Backup validated: ${restorableDescriptions.size} setting(s) ready for confirmation.",
      false
    )
    return BackupValidationResult.Valid(preview)
  }

  /**
   * Applies a validated backup transactionally after user confirmation and authentication check.
   * Preserves and rolls back to pre-restore snapshot if any failure occurs during restoration.
   */
  fun applyValidatedRestore(
    preview: ValidatedBackupPreview? = _pendingRestorePreview.value
  ): RestoreApplyResult {
    if (preview == null) {
      return RestoreApplyResult.Failed("No validated backup is staged for restore.", rolledBack = false)
    }

    // 1. Block Decoy Mode from ever authorizing a restore
    if (decoyRepo.isDecoySessionActive.value) {
      val msg = "Restore denied: Decoy Mode cannot authorize configuration changes."
      _uiBannerMessage.value = Pair(msg, true)
      securityEventRepo.logEvent(
        title = "Unauthorized Restore Blocked",
        description = "Attempted settings restore from Decoy session was rejected.",
        type = SecurityEventType.ALERT,
        authMethod = "Backup Guard"
      )
      return RestoreApplyResult.Unauthorized(msg)
    }

    // 2. Enforce master authentication when sensitive settings protection is active
    if (isAuthenticationRequiredForRestore()) {
      val msg = "Master authentication required before applying backup restore."
      _uiBannerMessage.value = Pair(msg, true)
      return RestoreApplyResult.AuthenticationRequired(msg)
    }

    // 3. Capture full pre-restore snapshot for transactional rollback protection
    val snapshot = captureCurrentSnapshot()

    return try {
      val p = preview.payload

      // Apply non-null validated fields only; missing fields preserve existing values
      p.protectedPackages?.let { appLockRepo.saveSelectedPackages(it) }
      p.entryAnimationId?.let { themeRepo.setEntryAnimationId(it) }
      p.unlockAnimationId?.let { biometricRepo.setSelectedUnlockAnimationId(it) }
      p.animationSpeed?.let { themeRepo.setAnimationSpeed(it) }
      p.reducedMotion?.let { themeRepo.setReducedMotion(it) }
      p.soundEffectsEnabled?.let { themeRepo.setSoundEffectsEnabled(it) }
      p.hapticFeedback?.let { themeRepo.setHapticFeedback(it) }

      if (simulateFailureDuringApplyForTest) {
        throw IllegalStateException("Simulated transactional write failure during restore.")
      }

      p.batterySaverEnabled?.let { themeRepo.setBatterySaverEnabled(it) }
      p.theme?.let { themeRepo.setTheme(it) }
      p.forceDarkTheme?.let { themeRepo.setForceDarkTheme(it) }
      p.stealthMode?.let { themeRepo.setStealthMode(it) }
      p.autoLockOnExit?.let { autoLockRepo.setLockOnExit(it) }
      p.inactivityTimeoutSeconds?.let { autoLockRepo.setInactivityTimeoutSeconds(it) }
      p.requireAuthForSettings?.let { autoLockRepo.setRequireAuthForSettings(it) }
      p.lockOnScreenOff?.let { autoLockRepo.setLockOnScreenOff(it) }
      p.intruderThreshold?.let { securityEventRepo.setIntruderThreshold(it) }
      p.dayNightAmbienceMode?.let { themeRepo.setDayNightAmbienceMode(it) }
      p.animationQualityPreset?.let { themeRepo.setAnimationQualityPreset(it) }
      p.enabledVisualEffects?.let { themeRepo.setEnabledVisualEffects(it) }

      val now = System.currentTimeMillis()
      val skippedCount = preview.skippedSettings.size
      val restoredCount = preview.restorableSettings.size
      val summary = if (skippedCount > 0) {
        "Restored $restoredCount setting(s) from ${preview.fileName} ($skippedCount item(s) skipped)."
      } else {
        "Successfully restored all $restoredCount setting(s) from ${preview.fileName}."
      }

      val status = LastRestoreStatus(
        timestampEpochMs = now,
        isSuccess = true,
        summary = summary,
        fileName = preview.fileName,
        restoredSettings = preview.restorableSettings,
        skippedSettings = preview.skippedSettings
      )

      val fileInfo = BackupFileInfo(
        fileName = preview.fileName,
        fileSizeBytes = preview.fileSizeBytes,
        schemaVersion = preview.schemaVersion,
        appVersionName = preview.appVersionName,
        exportedAtEpochMs = preview.exportedAtEpochMs,
        settingsCount = restoredCount,
        protectedAppsCount = p.protectedPackages?.size ?: appLockRepo.selectedPackages.value.size
      )

      saveLastRestoreStatus(status)
      saveBackupFileInfo(fileInfo)
      _pendingRestorePreview.value = null
      _uiBannerMessage.value = Pair(summary, false)

      securityEventRepo.logEvent(
        title = "Settings Backup Restored",
        description = "Applied $restoredCount validated preferences ($skippedCount skipped) from backup.",
        type = SecurityEventType.SYSTEM,
        authMethod = "Backup Engine",
        details = "Transactional restore completed. Master credentials and biometric state untouched."
      )

      RestoreApplyResult.Success(status)
    } catch (e: Exception) {
      // Transactional rollback to pre-restore snapshot
      rollbackToSnapshot(snapshot)

      val errorMsg = "Restore failed and was rolled back safely: ${e.message ?: "Write error"}"
      val failStatus = LastRestoreStatus(
        timestampEpochMs = System.currentTimeMillis(),
        isSuccess = false,
        summary = errorMsg,
        fileName = preview.fileName,
        restoredSettings = emptyList(),
        skippedSettings = preview.skippedSettings
      )
      saveLastRestoreStatus(failStatus)
      _uiBannerMessage.value = Pair(errorMsg, true)

      RestoreApplyResult.Failed(errorMessage = errorMsg, rolledBack = true)
    }
  }

  private fun captureCurrentSnapshot(): SettingsSnapshot {
    return SettingsSnapshot(
      protectedPackages = appLockRepo.selectedPackages.value.toSet(),
      entryAnimationId = themeRepo.entryAnimationId.value,
      unlockAnimationId = biometricRepo.selectedUnlockAnimationId.value,
      animationSpeed = themeRepo.animationSpeed.value,
      reducedMotion = themeRepo.reducedMotion.value,
      soundEffectsEnabled = themeRepo.soundEffectsEnabled.value,
      hapticFeedback = themeRepo.hapticFeedback.value,
      batterySaverEnabled = themeRepo.batterySaverEnabled.value,
      theme = themeRepo.selectedTheme.value,
      forceDarkTheme = themeRepo.forceDarkTheme.value,
      stealthMode = themeRepo.stealthMode.value,
      autoLockOnExit = autoLockRepo.lockOnExit.value,
      inactivityTimeoutSeconds = autoLockRepo.inactivityTimeoutSeconds.value,
      requireAuthForSettings = autoLockRepo.requireAuthForSettings.value,
      lockOnScreenOff = autoLockRepo.lockOnScreenOff.value,
      intruderThreshold = securityEventRepo.intruderThreshold.value,
      dayNightAmbienceMode = themeRepo.dayNightAmbienceMode.value,
      animationQualityPreset = themeRepo.animationQualityPreset.value,
      enabledVisualEffects = themeRepo.enabledVisualEffects.value.toSet()
    )
  }

  private fun rollbackToSnapshot(snapshot: SettingsSnapshot) {
    appLockRepo.saveSelectedPackages(snapshot.protectedPackages)
    themeRepo.setEntryAnimationId(snapshot.entryAnimationId)
    biometricRepo.setSelectedUnlockAnimationId(snapshot.unlockAnimationId)
    themeRepo.setAnimationSpeed(snapshot.animationSpeed)
    themeRepo.setReducedMotion(snapshot.reducedMotion)
    themeRepo.setSoundEffectsEnabled(snapshot.soundEffectsEnabled)
    themeRepo.setHapticFeedback(snapshot.hapticFeedback)
    themeRepo.setBatterySaverEnabled(snapshot.batterySaverEnabled)
    themeRepo.setTheme(snapshot.theme)
    themeRepo.setForceDarkTheme(snapshot.forceDarkTheme)
    themeRepo.setStealthMode(snapshot.stealthMode)
    autoLockRepo.setLockOnExit(snapshot.autoLockOnExit)
    autoLockRepo.setInactivityTimeoutSeconds(snapshot.inactivityTimeoutSeconds)
    autoLockRepo.setRequireAuthForSettings(snapshot.requireAuthForSettings)
    autoLockRepo.setLockOnScreenOff(snapshot.lockOnScreenOff)
    securityEventRepo.setIntruderThreshold(snapshot.intruderThreshold)
    themeRepo.setDayNightAmbienceMode(snapshot.dayNightAmbienceMode)
    themeRepo.setAnimationQualityPreset(snapshot.animationQualityPreset)
    themeRepo.setEnabledVisualEffects(snapshot.enabledVisualEffects)
  }

  private fun recordFailedRestoreValidation(
    fileName: String,
    reason: String,
    skipped: List<String> = emptyList()
  ) {
    val status = LastRestoreStatus(
      timestampEpochMs = System.currentTimeMillis(),
      isSuccess = false,
      summary = reason,
      fileName = fileName,
      restoredSettings = emptyList(),
      skippedSettings = skipped
    )
    saveLastRestoreStatus(status)
    _pendingRestorePreview.value = null
    _uiBannerMessage.value = Pair(reason, true)
  }

  private fun parseStrictBoolean(
    obj: JSONObject,
    key: String,
    displayName: String,
    restorableOut: MutableList<String>,
    skippedOut: MutableList<String>
  ): Boolean? {
    if (!obj.has(key)) return null
    val raw = obj.opt(key)
    return if (raw is Boolean) {
      restorableOut.add("$displayName (${if (raw) "Enabled" else "Disabled"})")
      raw
    } else {
      skippedOut.add("$key (Invalid type; expected boolean)")
      null
    }
  }

  fun isValidPackageName(packageName: String): Boolean {
    if (packageName.length !in 3..128) return false
    return PACKAGE_NAME_REGEX.matches(packageName)
  }

  private fun resolveDisplayName(uri: Uri): String? {
    return try {
      appContext.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
        ?.use { cursor ->
          if (cursor.moveToFirst()) {
            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (idx >= 0) cursor.getString(idx) else null
          } else null
        } ?: uri.lastPathSegment?.substringAfterLast('/')
    } catch (_: Exception) {
      uri.lastPathSegment?.substringAfterLast('/')
    }
  }

  private fun resolveFileSize(uri: Uri): Long {
    return try {
      appContext.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)
        ?.use { cursor ->
          if (cursor.moveToFirst()) {
            val idx = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (idx >= 0 && !cursor.isNull(idx)) cursor.getLong(idx) else 0L
          } else 0L
        } ?: 0L
    } catch (_: Exception) {
      0L
    }
  }

  private fun saveLastBackupStatus(status: LastBackupStatus) {
    val obj = JSONObject().apply {
      put("timestampEpochMs", status.timestampEpochMs)
      put("isSuccess", status.isSuccess)
      put("summary", status.summary)
      put("fileName", status.fileName)
      put("exportedSettingsCount", status.exportedSettingsCount)
    }
    prefs.edit().putString(KEY_LAST_BACKUP_JSON, obj.toString()).commit()
    _lastBackupStatus.value = status
  }

  private fun loadLastBackupStatus(): LastBackupStatus? {
    val raw = prefs.getString(KEY_LAST_BACKUP_JSON, null) ?: return null
    return try {
      val obj = JSONObject(raw)
      LastBackupStatus(
        timestampEpochMs = obj.optLong("timestampEpochMs", 0L),
        isSuccess = obj.optBoolean("isSuccess", false),
        summary = obj.optString("summary", ""),
        fileName = obj.optString("fileName", DEFAULT_BACKUP_FILENAME),
        exportedSettingsCount = obj.optInt("exportedSettingsCount", 0)
      )
    } catch (_: Exception) {
      null
    }
  }

  private fun saveLastRestoreStatus(status: LastRestoreStatus) {
    val obj = JSONObject().apply {
      put("timestampEpochMs", status.timestampEpochMs)
      put("isSuccess", status.isSuccess)
      put("summary", status.summary)
      put("fileName", status.fileName)
      put("restoredSettings", JSONArray(status.restoredSettings))
      put("skippedSettings", JSONArray(status.skippedSettings))
    }
    prefs.edit().putString(KEY_LAST_RESTORE_JSON, obj.toString()).commit()
    _lastRestoreStatus.value = status
  }

  private fun loadLastRestoreStatus(): LastRestoreStatus? {
    val raw = prefs.getString(KEY_LAST_RESTORE_JSON, null) ?: return null
    return try {
      val obj = JSONObject(raw)
      val restoredArr = obj.optJSONArray("restoredSettings") ?: JSONArray()
      val skippedArr = obj.optJSONArray("skippedSettings") ?: JSONArray()
      val restoredList = (0 until restoredArr.length()).mapNotNull { restoredArr.optString(it).takeIf { s -> s.isNotEmpty() } }
      val skippedList = (0 until skippedArr.length()).mapNotNull { skippedArr.optString(it).takeIf { s -> s.isNotEmpty() } }
      LastRestoreStatus(
        timestampEpochMs = obj.optLong("timestampEpochMs", 0L),
        isSuccess = obj.optBoolean("isSuccess", false),
        summary = obj.optString("summary", ""),
        fileName = obj.optString("fileName", DEFAULT_BACKUP_FILENAME),
        restoredSettings = restoredList,
        skippedSettings = skippedList
      )
    } catch (_: Exception) {
      null
    }
  }

  private fun saveBackupFileInfo(info: BackupFileInfo) {
    val obj = JSONObject().apply {
      put("fileName", info.fileName)
      put("fileSizeBytes", info.fileSizeBytes)
      put("schemaVersion", info.schemaVersion)
      put("appVersionName", info.appVersionName)
      put("exportedAtEpochMs", info.exportedAtEpochMs)
      put("settingsCount", info.settingsCount)
      put("protectedAppsCount", info.protectedAppsCount)
    }
    prefs.edit().putString(KEY_FILE_INFO_JSON, obj.toString()).commit()
    _lastBackupFileInfo.value = info
  }

  private fun loadBackupFileInfo(): BackupFileInfo? {
    val raw = prefs.getString(KEY_FILE_INFO_JSON, null) ?: return null
    return try {
      val obj = JSONObject(raw)
      BackupFileInfo(
        fileName = obj.optString("fileName", DEFAULT_BACKUP_FILENAME),
        fileSizeBytes = obj.optLong("fileSizeBytes", 0L),
        schemaVersion = obj.optInt("schemaVersion", CURRENT_SCHEMA_VERSION),
        appVersionName = obj.optString("appVersionName", APP_VERSION_NAME),
        exportedAtEpochMs = obj.optLong("exportedAtEpochMs", 0L),
        settingsCount = obj.optInt("settingsCount", 0),
        protectedAppsCount = obj.optInt("protectedAppsCount", 0)
      )
    } catch (_: Exception) {
      null
    }
  }

  fun clearBackupHistoryForTest() {
    simulateFailureDuringApplyForTest = false
    prefs.edit().clear().commit()
    _lastBackupStatus.value = null
    _lastRestoreStatus.value = null
    _lastBackupFileInfo.value = null
    _pendingRestorePreview.value = null
    _uiBannerMessage.value = null
  }

  companion object {
    private const val PREFS_NAME = "advanced_app_lock_backup_meta"
    private const val KEY_LAST_BACKUP_JSON = "last_backup_status_json"
    private const val KEY_LAST_RESTORE_JSON = "last_restore_status_json"
    private const val KEY_FILE_INFO_JSON = "last_backup_file_info_json"

    const val BACKUP_FORMAT_IDENTIFIER = "CYBER_REACTOR_SETTINGS_BACKUP"
    const val CURRENT_SCHEMA_VERSION = 1
    const val APP_VERSION_NAME = "1.0.0"
    const val APP_VERSION_CODE = 1
    const val DEFAULT_BACKUP_FILENAME = "cyber_reactor_backup_v1.json"
    const val MAX_BACKUP_FILE_BYTES = 256 * 1024 // 256 KB strict upper bound
    const val TOTAL_EXPORTED_SETTING_KEYS = 19

    const val MANDATORY_SECURITY_NOTICE =
      "Backup contains supported app preferences only. Authentication credentials, PINs, passwords, and biometric data are never included."

    // JSON Header Keys
    const val HEADER_BACKUP_FORMAT = "backupFormat"
    const val HEADER_SCHEMA_VERSION = "schemaVersion"
    const val HEADER_APP_VERSION_NAME = "appVersionName"
    const val HEADER_APP_VERSION_CODE = "appVersionCode"
    const val HEADER_EXPORTED_AT = "exportedAtEpochMs"
    const val HEADER_CONTAINS_SECRETS = "containsSecrets"
    const val HEADER_SETTINGS = "settings"

    // JSON Non-Sensitive Setting Keys
    const val FIELD_PROTECTED_PACKAGES = "protectedPackages"
    const val FIELD_ENTRY_ANIMATION_ID = "entryAnimationId"
    const val FIELD_UNLOCK_ANIMATION_ID = "unlockAnimationId"
    const val FIELD_ANIMATION_SPEED = "animationSpeed"
    const val FIELD_REDUCED_MOTION = "reducedMotion"
    const val FIELD_SOUND_EFFECTS = "soundEffectsEnabled"
    const val FIELD_HAPTIC_FEEDBACK = "hapticFeedback"
    const val FIELD_BATTERY_SAVER = "batterySaverEnabled"
    const val FIELD_THEME = "theme"
    const val FIELD_FORCE_DARK = "forceDarkTheme"
    const val FIELD_STEALTH_MODE = "stealthMode"
    const val FIELD_AUTO_LOCK_ON_EXIT = "autoLockOnExit"
    const val FIELD_INACTIVITY_TIMEOUT = "inactivityTimeoutSeconds"
    const val FIELD_REQUIRE_AUTH_SETTINGS = "requireAuthForSettings"
    const val FIELD_LOCK_ON_SCREEN_OFF = "lockOnScreenOff"
    const val FIELD_INTRUDER_THRESHOLD = "intruderThreshold"
    const val FIELD_DAY_NIGHT_AMBIENCE = "dayNightAmbienceMode"
    const val FIELD_ANIMATION_QUALITY_PRESET = "animationQualityPreset"
    const val FIELD_ENABLED_VISUAL_EFFECTS = "enabledVisualEffects"

    val SUPPORTED_SETTING_KEYS = setOf(
      FIELD_PROTECTED_PACKAGES,
      FIELD_ENTRY_ANIMATION_ID,
      FIELD_UNLOCK_ANIMATION_ID,
      FIELD_ANIMATION_SPEED,
      FIELD_REDUCED_MOTION,
      FIELD_SOUND_EFFECTS,
      FIELD_HAPTIC_FEEDBACK,
      FIELD_BATTERY_SAVER,
      FIELD_THEME,
      FIELD_FORCE_DARK,
      FIELD_STEALTH_MODE,
      FIELD_AUTO_LOCK_ON_EXIT,
      FIELD_INACTIVITY_TIMEOUT,
      FIELD_REQUIRE_AUTH_SETTINGS,
      FIELD_LOCK_ON_SCREEN_OFF,
      FIELD_INTRUDER_THRESHOLD,
      FIELD_DAY_NIGHT_AMBIENCE,
      FIELD_ANIMATION_QUALITY_PRESET,
      FIELD_ENABLED_VISUAL_EFFECTS
    )

    val FORBIDDEN_SECRET_KEYS = setOf(
      "pin",
      "password",
      "pattern",
      "auth_method",
      "auth_salt",
      "auth_hash",
      "credential",
      "credential_hash",
      "decoy_pin",
      "decoy_salt",
      "decoy_hash",
      "decoy_enabled",
      "biometric_data",
      "biometric_template",
      "fingerprint",
      "face_data",
      "auth_token",
      "token",
      "encryption_key",
      "secret_key",
      "private_key"
    )

    private val PACKAGE_NAME_REGEX =
      Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")

    @Volatile
    private var instance: BackupRestoreRepository? = null

    fun getInstance(context: Context): BackupRestoreRepository {
      return instance ?: synchronized(this) {
        instance ?: BackupRestoreRepository(context).also { instance = it }
      }
    }
  }
}
