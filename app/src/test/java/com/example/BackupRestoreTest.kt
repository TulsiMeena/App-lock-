package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppLockRepository
import com.example.data.AuthRepository
import com.example.data.AutoLockRepository
import com.example.data.BackupExportResult
import com.example.data.BackupRestoreRepository
import com.example.data.BackupValidationResult
import com.example.data.BiometricRepository
import com.example.data.DecoyRepository
import com.example.data.RestoreApplyResult
import com.example.data.SecurityEventRepository
import com.example.data.SettingsProtectionManager
import com.example.data.ThemeRepository
import com.example.data.VerifyResult
import com.example.data.model.AuthMethod
import com.example.ui.animation.AnimationQualityPreset
import com.example.ui.animation.DayNightAmbienceMode
import com.example.ui.animation.VisualEffectType
import com.example.ui.theme.AppTheme
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.nio.charset.StandardCharsets

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class BackupRestoreTest {

  private lateinit var context: Context
  private lateinit var backupRepo: BackupRestoreRepository
  private lateinit var appLockRepo: AppLockRepository
  private lateinit var themeRepo: ThemeRepository
  private lateinit var biometricRepo: BiometricRepository
  private lateinit var autoLockRepo: AutoLockRepository
  private lateinit var securityEventRepo: SecurityEventRepository
  private lateinit var authRepo: AuthRepository
  private lateinit var decoyRepo: DecoyRepository
  private lateinit var settingsProtection: SettingsProtectionManager

  @Before
  fun setUp() {
    context = ApplicationProvider.getApplicationContext()
    backupRepo = BackupRestoreRepository.getInstance(context)
    appLockRepo = AppLockRepository.getInstance(context)
    themeRepo = ThemeRepository.getInstance(context)
    biometricRepo = BiometricRepository.getInstance(context)
    autoLockRepo = AutoLockRepository.getInstance(context)
    securityEventRepo = SecurityEventRepository.getInstance(context)
    authRepo = AuthRepository.getInstance(context)
    decoyRepo = DecoyRepository.getInstance(context)
    settingsProtection = SettingsProtectionManager.getInstance()

    backupRepo.clearBackupHistoryForTest()
    authRepo.removeCredential()
    decoyRepo.removeDecoyPin()
    decoyRepo.exitDecoySession()
    settingsProtection.lockSession()
    autoLockRepo.setRequireAuthForSettings(false)
  }

  @Test
  fun `mandatory security notice matches exact required specification`() {
    assertEquals(
      "Backup contains supported app preferences only. Authentication credentials, PINs, passwords, and biometric data are never included.",
      BackupRestoreRepository.MANDATORY_SECURITY_NOTICE
    )
  }

  @Test
  fun `createBackupPayload exports non-sensitive settings and never includes credentials`() {
    // Configure master PIN and decoy PIN
    assertTrue(authRepo.setupCredential(AuthMethod.PIN, "739182".toCharArray()))
    assertTrue(decoyRepo.setupDecoyPin("1234".toCharArray()))
    assertTrue(decoyRepo.setDecoyEnabled(true))

    // Configure non-sensitive preferences
    appLockRepo.saveSelectedPackages(setOf("com.whatsapp", "org.telegram.messenger"))
    themeRepo.setEntryAnimationId(12)
    biometricRepo.setSelectedUnlockAnimationId(24)
    themeRepo.setAnimationSpeed(1.5f)
    themeRepo.setReducedMotion(true)
    themeRepo.setSoundEffectsEnabled(false)
    themeRepo.setHapticFeedback(false)
    themeRepo.setBatterySaverEnabled(true)
    themeRepo.setTheme(AppTheme.NEON_PHANTOM)
    themeRepo.setForceDarkTheme(false)
    themeRepo.setStealthMode(true)
    autoLockRepo.setLockOnExit(false)
    autoLockRepo.setInactivityTimeoutSeconds(60)
    autoLockRepo.setRequireAuthForSettings(false)
    autoLockRepo.setLockOnScreenOff(false)
    securityEventRepo.setIntruderThreshold(5)
    themeRepo.setDayNightAmbienceMode(DayNightAmbienceMode.DAY)
    themeRepo.setAnimationQualityPreset(AnimationQualityPreset.BALANCED)
    themeRepo.setEnabledVisualEffects(setOf(VisualEffectType.GLOW_AND_BLOOM, VisualEffectType.LIGHT_SWEEP))

    val exportResult = backupRepo.createBackupPayload("unit_test_backup.json")
    assertTrue(exportResult is BackupExportResult.Success)
    val success = exportResult as BackupExportResult.Success

    val json = success.jsonContent
    val root = JSONObject(json)
    assertEquals(BackupRestoreRepository.BACKUP_FORMAT_IDENTIFIER, root.getString("backupFormat"))
    assertEquals(BackupRestoreRepository.CURRENT_SCHEMA_VERSION, root.getInt("schemaVersion"))
    assertFalse(root.getBoolean("containsSecrets"))

    // Verify no secret values or forbidden keys exist anywhere in exported JSON
    assertFalse(json.contains("739182"))
    assertFalse(json.contains("1234"))
    for (forbidden in BackupRestoreRepository.FORBIDDEN_SECRET_KEYS) {
      assertFalse("Exported JSON must not contain key: $forbidden", root.has(forbidden))
      assertFalse(
        "Exported settings must not contain key: $forbidden",
        root.getJSONObject("settings").has(forbidden)
      )
    }

    // Mutate all settings to different values
    appLockRepo.saveSelectedPackages(emptySet())
    themeRepo.setEntryAnimationId(1)
    biometricRepo.setSelectedUnlockAnimationId(1)
    themeRepo.setAnimationSpeed(1.0f)
    themeRepo.setReducedMotion(false)
    themeRepo.setSoundEffectsEnabled(true)
    themeRepo.setHapticFeedback(true)
    themeRepo.setBatterySaverEnabled(false)
    themeRepo.setTheme(AppTheme.CYBER_REACTOR)
    themeRepo.setForceDarkTheme(true)
    themeRepo.setStealthMode(false)
    autoLockRepo.setLockOnExit(true)
    autoLockRepo.setInactivityTimeoutSeconds(15)
    autoLockRepo.setLockOnScreenOff(true)
    securityEventRepo.setIntruderThreshold(3)
    themeRepo.setDayNightAmbienceMode(DayNightAmbienceMode.NIGHT)
    themeRepo.setAnimationQualityPreset(AnimationQualityPreset.HIGH_QUALITY)
    themeRepo.setEnabledVisualEffects(VisualEffectType.entries.toSet())

    // Stage and restore from the exported JSON
    val validation = backupRepo.validateAndStageBackupJson(json, "unit_test_backup.json")
    assertTrue(validation is BackupValidationResult.Valid)
    val preview = (validation as BackupValidationResult.Valid).preview
    assertEquals(19, preview.restorableSettings.size)
    assertTrue(preview.skippedSettings.isEmpty())

    val applyResult = backupRepo.applyValidatedRestore(preview)
    assertTrue(applyResult is RestoreApplyResult.Success)

    // Verify all non-sensitive settings were restored accurately
    assertEquals(setOf("com.whatsapp", "org.telegram.messenger"), appLockRepo.selectedPackages.value)
    assertEquals(12, themeRepo.entryAnimationId.value)
    assertEquals(24, biometricRepo.selectedUnlockAnimationId.value)
    assertEquals(1.5f, themeRepo.animationSpeed.value, 0.01f)
    assertTrue(themeRepo.reducedMotion.value)
    assertFalse(themeRepo.soundEffectsEnabled.value)
    assertFalse(themeRepo.hapticFeedback.value)
    assertTrue(themeRepo.batterySaverEnabled.value)
    assertEquals(AppTheme.NEON_PHANTOM, themeRepo.selectedTheme.value)
    assertFalse(themeRepo.forceDarkTheme.value)
    assertTrue(themeRepo.stealthMode.value)
    assertFalse(autoLockRepo.lockOnExit.value)
    assertEquals(60, autoLockRepo.inactivityTimeoutSeconds.value)
    assertFalse(autoLockRepo.lockOnScreenOff.value)
    assertEquals(5, securityEventRepo.intruderThreshold.value)
    assertEquals(DayNightAmbienceMode.DAY, themeRepo.dayNightAmbienceMode.value)
    assertEquals(AnimationQualityPreset.BALANCED, themeRepo.animationQualityPreset.value)
    assertEquals(setOf(VisualEffectType.GLOW_AND_BLOOM, VisualEffectType.LIGHT_SWEEP), themeRepo.enabledVisualEffects.value)
  }

  @Test
  fun `validateAndStageBackupJson rejects malformed json, unsupported schema, and oversized files`() {
    // 1. Malformed JSON
    val malformed = backupRepo.validateAndStageBackupJson("{ broken_json: [123 ", "bad.json")
    assertTrue(malformed is BackupValidationResult.Invalid)
    assertNull(backupRepo.pendingRestorePreview.value)

    // 2. Unsupported schema version
    val futureSchemaJson = JSONObject().apply {
      put("backupFormat", BackupRestoreRepository.BACKUP_FORMAT_IDENTIFIER)
      put("schemaVersion", 99)
      put("settings", JSONObject().apply { put("reducedMotion", true) })
    }.toString()
    val unsupported = backupRepo.validateAndStageBackupJson(futureSchemaJson, "future.json")
    assertTrue(unsupported is BackupValidationResult.Invalid)
    assertTrue((unsupported as BackupValidationResult.Invalid).errorMessage.contains("Unsupported backup schema version"))

    // 3. Oversized file (> 256 KB)
    val oversizedBytes = ByteArray(BackupRestoreRepository.MAX_BACKUP_FILE_BYTES + 1024) { 'a'.code.toByte() }
    val oversized = backupRepo.validateAndStageBackupBytes(oversizedBytes, "huge.json")
    assertTrue(oversized is BackupValidationResult.Invalid)
    assertTrue((oversized as BackupValidationResult.Invalid).errorMessage.contains("exceeds maximum"))
  }

  @Test
  fun `validateAndStageBackupJson skips invalid fields and injected secret keys while restoring valid fields`() {
    assertTrue(authRepo.setupCredential(AuthMethod.PIN, "884422".toCharArray()))

    val mixedSettings = JSONObject().apply {
      put("protectedPackages", JSONArray(listOf("com.valid.app", "INVALID PACKAGE!!", context.packageName)))
      put("entryAnimationId", 999) // out of 1..30 range -> skipped
      put("unlockAnimationId", 18) // valid
      put("animationSpeed", 9.5) // out of 0.5..2.0 range -> skipped
      put("theme", "NON_EXISTENT_THEME") // invalid enum -> skipped
      put("reducedMotion", true) // valid
      put("inactivityTimeoutSeconds", 13) // not in VALID_TIMEOUTS -> skipped
      put("intruderThreshold", 45) // out of 1..20 range -> skipped
      put("pin", "0000") // forbidden secret key -> skipped
      put("auth_hash", "injected_hash") // forbidden secret key -> skipped
    }

    val root = JSONObject().apply {
      put("backupFormat", BackupRestoreRepository.BACKUP_FORMAT_IDENTIFIER)
      put("schemaVersion", BackupRestoreRepository.CURRENT_SCHEMA_VERSION)
      put("settings", mixedSettings)
    }

    val validation = backupRepo.validateAndStageBackupJson(
      root.toString(),
      "mixed.json".toByteArray(StandardCharsets.UTF_8).size.toLong().let { "mixed.json" }
    )
    assertTrue(validation is BackupValidationResult.Valid)
    val preview = (validation as BackupValidationResult.Valid).preview

    // Valid fields: protectedPackages (1 valid app), unlockAnimationId (18), reducedMotion (true)
    assertEquals(3, preview.restorableSettings.size)
    // Invalid/skipped items should be reported
    assertTrue(preview.skippedSettings.size >= 7)

    val applyResult = backupRepo.applyValidatedRestore(preview)
    assertTrue(applyResult is RestoreApplyResult.Success)

    assertEquals(setOf("com.valid.app"), appLockRepo.selectedPackages.value)
    assertEquals(18, biometricRepo.selectedUnlockAnimationId.value)
    assertTrue(themeRepo.reducedMotion.value)

    // Master PIN must remain untouched
    assertTrue(authRepo.verifyCredential("884422".toCharArray()) is VerifyResult.Success)
    assertFalse(authRepo.verifyCredential("0000".toCharArray()) is VerifyResult.Success)
  }

  @Test
  fun `cancellation of SAF export or import leaves state intact without errors`() {
    val exportCancel = backupRepo.exportBackupToUri(null)
    assertTrue(exportCancel is BackupExportResult.Cancelled)

    val importCancel = backupRepo.inspectAndStageBackupUri(null)
    assertTrue(importCancel is BackupValidationResult.Cancelled)
    assertNull(backupRepo.pendingRestorePreview.value)
  }

  @Test
  fun `restore is blocked during Decoy Mode and gated when Settings Protection requires authentication`() {
    val exportResult = backupRepo.createBackupPayload("gate_test.json") as BackupExportResult.Success
    val validation = backupRepo.validateAndStageBackupJson(exportResult.jsonContent, "gate_test.json")
    val preview = (validation as BackupValidationResult.Valid).preview

    // 1. Block when Decoy Mode is active
    decoyRepo.enterDecoySession()
    val decoyAttempt = backupRepo.applyValidatedRestore(preview)
    assertTrue(decoyAttempt is RestoreApplyResult.Unauthorized)
    decoyRepo.exitDecoySession()

    // 2. Require master authentication when requireAuthForSettings is true and session is locked
    assertTrue(authRepo.setupCredential(AuthMethod.PIN, "556677".toCharArray()))
    autoLockRepo.setRequireAuthForSettings(true)
    settingsProtection.lockSession()

    val unauthAttempt = backupRepo.applyValidatedRestore(preview)
    assertTrue(unauthAttempt is RestoreApplyResult.AuthenticationRequired)

    // 3. Succeed once SettingsProtectionManager session is unlocked
    settingsProtection.unlockSession()
    val authAttempt = backupRepo.applyValidatedRestore(preview)
    assertTrue(authAttempt is RestoreApplyResult.Success)
  }

  @Test
  fun `transactional rollback restores all original settings if an error occurs mid-restore`() {
    // Establish baseline settings
    appLockRepo.saveSelectedPackages(setOf("com.original.app"))
    themeRepo.setTheme(AppTheme.DARK_TITANIUM)
    themeRepo.setEntryAnimationId(7)
    biometricRepo.setSelectedUnlockAnimationId(9)
    themeRepo.setReducedMotion(false)
    securityEventRepo.setIntruderThreshold(4)

    // Create a backup payload with completely different settings
    val newSettings = JSONObject().apply {
      put("protectedPackages", JSONArray(listOf("com.changed.app")))
      put("theme", AppTheme.HOLOGRAPHIC_BLUE.name)
      put("entryAnimationId", 25)
      put("unlockAnimationId", 28)
      put("reducedMotion", true)
      put("intruderThreshold", 10)
    }
    val root = JSONObject().apply {
      put("backupFormat", BackupRestoreRepository.BACKUP_FORMAT_IDENTIFIER)
      put("schemaVersion", BackupRestoreRepository.CURRENT_SCHEMA_VERSION)
      put("settings", newSettings)
    }

    val validation = backupRepo.validateAndStageBackupJson(root.toString(), "rollback_test.json")
    val preview = (validation as BackupValidationResult.Valid).preview

    // Enable mid-apply fault injection
    backupRepo.simulateFailureDuringApplyForTest = true
    val result = backupRepo.applyValidatedRestore(preview)
    assertTrue(result is RestoreApplyResult.Failed)
    assertTrue((result as RestoreApplyResult.Failed).rolledBack)

    // Verify every single setting rolled back to the baseline snapshot
    assertEquals(setOf("com.original.app"), appLockRepo.selectedPackages.value)
    assertEquals(AppTheme.DARK_TITANIUM, themeRepo.selectedTheme.value)
    assertEquals(7, themeRepo.entryAnimationId.value)
    assertEquals(9, biometricRepo.selectedUnlockAnimationId.value)
    assertFalse(themeRepo.reducedMotion.value)
    assertEquals(4, securityEventRepo.intruderThreshold.value)
  }
}
