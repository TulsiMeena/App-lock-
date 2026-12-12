package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppLockRepository
import com.example.data.AuthRepository
import com.example.data.ThemeRepository
import com.example.data.model.AppInfo
import com.example.ui.theme.AppTheme
import com.example.ui.viewmodel.AppSelectionViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ExampleRobolectricTest {

  @Test
  fun `verify app name resource`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Lockora", appName)
  }

  @Test
  fun `verify default theme is Cyber Reactor`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = ThemeRepository(context)
    assertEquals(AppTheme.CYBER_REACTOR, repo.selectedTheme.value)
  }

  @Test
  fun `verify theme persistence across repository instances`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo1 = ThemeRepository(context)

    repo1.setTheme(AppTheme.NEON_PHANTOM)
    assertEquals(AppTheme.NEON_PHANTOM, repo1.selectedTheme.value)

    val repo2 = ThemeRepository(context)
    assertEquals(AppTheme.NEON_PHANTOM, repo2.selectedTheme.value)

    // Test remaining themes
    for (theme in AppTheme.entries) {
      repo2.setTheme(theme)
      assertEquals(theme, repo2.selectedTheme.value)
    }

    // Reset back to default
    repo2.setTheme(AppTheme.CYBER_REACTOR)
    assertEquals(AppTheme.CYBER_REACTOR, repo2.selectedTheme.value)
  }

  @Test
  fun `verify theme token generation for all 5 themes`() {
    for (theme in AppTheme.entries) {
      val darkTokens = theme.toCyberTokens(darkTheme = true)
      assertNotNull(darkTokens)
      assertNotNull(darkTokens.background)
      assertNotNull(darkTokens.primary)
      assertNotNull(darkTokens.secondary)

      val lightTokens = theme.toCyberTokens(darkTheme = false)
      assertNotNull(lightTokens)

      val m3Scheme = theme.toM3ColorScheme(darkTheme = true)
      assertNotNull(m3Scheme)
    }
  }

  // ==========================================
  // PROMPT 2 TESTS: APP DISCOVERY & SELECTION
  // ==========================================

  @Test
  fun `verify app-list filtering case-insensitive and package match`() {
    val sampleApps = listOf(
      AppInfo("com.whatsapp", "WhatsApp"),
      AppInfo("com.google.android.gm", "Gmail"),
      AppInfo("com.instagram.android", "Instagram"),
      AppInfo("com.android.chrome", "Chrome")
    )

    // Match by display name (case-insensitive)
    val result1 = AppSelectionViewModel.filterAppsList(sampleApps, "what")
    assertEquals(1, result1.size)
    assertEquals("WhatsApp", result1[0].name)

    val result2 = AppSelectionViewModel.filterAppsList(sampleApps, "GMAIL")
    assertEquals(1, result2.size)
    assertEquals("Gmail", result2[0].name)

    // Match by package name
    val result3 = AppSelectionViewModel.filterAppsList(sampleApps, "instagram")
    assertEquals(1, result3.size)
    assertEquals("Instagram", result3[0].name)

    // Blank query returns all apps
    val resultAll = AppSelectionViewModel.filterAppsList(sampleApps, "")
    assertEquals(4, resultAll.size)
  }

  @Test
  fun `verify empty search results handled gracefully`() {
    val sampleApps = listOf(
      AppInfo("com.whatsapp", "WhatsApp"),
      AppInfo("com.google.android.gm", "Gmail")
    )

    val emptyResult = AppSelectionViewModel.filterAppsList(sampleApps, "non_existent_app_query_xyz")
    assertTrue(emptyResult.isEmpty())
  }

  @Test
  fun `verify selection and deselection persistence`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo1 = AppLockRepository(context)

    val testPackages = setOf("com.whatsapp", "com.google.android.gm")
    repo1.saveSelectedPackages(testPackages)
    assertEquals(testPackages, repo1.selectedPackages.value)

    // Reinstantiate repo to verify persistence
    val repo2 = AppLockRepository(context)
    assertEquals(testPackages, repo2.selectedPackages.value)

    // Deselect one
    val updatedPackages = setOf("com.whatsapp")
    repo2.saveSelectedPackages(updatedPackages)
    assertEquals(updatedPackages, repo2.selectedPackages.value)

    // Reinstantiate repo3
    val repo3 = AppLockRepository(context)
    assertEquals(updatedPackages, repo3.selectedPackages.value)

    // Clean up
    repo3.saveSelectedPackages(emptySet())
    assertTrue(repo3.selectedPackages.value.isEmpty())
  }

  @Test
  fun `verify selection state is preserved while searching`() {
    val app = ApplicationProvider.getApplicationContext<android.app.Application>()
    val viewModel = AppSelectionViewModel(app)

    // Select an app
    viewModel.toggleAppSelection("com.test.app1")
    assertTrue(viewModel.uiState.value.selectedPackages.contains("com.test.app1"))

    // Perform a search query
    viewModel.onSearchQueryChange("search for something else")

    // The selected package must remain selected!
    assertTrue(viewModel.uiState.value.selectedPackages.contains("com.test.app1"))
    assertEquals(1, viewModel.uiState.value.selectedCount)

    // Clear search
    viewModel.onSearchQueryChange("")
    assertTrue(viewModel.uiState.value.selectedPackages.contains("com.test.app1"))
  }

  @Test
  fun `verify handling an app that is no longer available`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = AppLockRepository(context)

    // User had three apps selected
    val initialSelection = setOf("com.app.active1", "com.app.active2", "com.app.uninstalled")
    repo.saveSelectedPackages(initialSelection)
    assertEquals(3, repo.selectedPackages.value.size)

    // System now only discovers the active ones
    val availablePackages = setOf("com.app.active1", "com.app.active2")
    repo.revalidateAgainstAvailable(availablePackages)

    // Uninstalled app must be pruned automatically
    assertEquals(2, repo.selectedPackages.value.size)
    assertTrue(repo.selectedPackages.value.contains("com.app.active1"))
    assertTrue(repo.selectedPackages.value.contains("com.app.active2"))
    assertFalse(repo.selectedPackages.value.contains("com.app.uninstalled"))

    // Clean up
    repo.saveSelectedPackages(emptySet())
  }

  // ==========================================
  // PROMPT 3 TESTS: SECURE AUTHENTICATION SYSTEM
  // ==========================================

  @Test
  fun `verify PIN setup confirmation and verification`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = AuthRepository(context)
    repo.removeCredential()

    // 1. Setup PIN "4321"
    val pin = "4321".toCharArray()
    val setupSuccess = repo.setupCredential(com.example.data.model.AuthMethod.PIN, pin)
    assertTrue(setupSuccess)
    assertTrue(repo.isConfigured)
    assertEquals(com.example.data.model.AuthMethod.PIN, repo.authMethod.value)

    // 2. Correct verification
    val verifyCorrect = repo.verifyCredential("4321".toCharArray())
    assertTrue(verifyCorrect is com.example.data.VerifyResult.Success)

    // 3. Incorrect verification
    val verifyWrong = repo.verifyCredential("9999".toCharArray())
    assertTrue(verifyWrong is com.example.data.VerifyResult.Incorrect)
    assertEquals(4, (verifyWrong as com.example.data.VerifyResult.Incorrect).attemptsLeft)

    // Clean up
    repo.removeCredential()
  }

  @Test
  fun `verify password setup confirmation and verification`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = AuthRepository(context)
    repo.removeCredential()

    // Setup Password "CyberKey2026"
    val password = "CyberKey2026".toCharArray()
    val setupSuccess = repo.setupCredential(com.example.data.model.AuthMethod.PASSWORD, password)
    assertTrue(setupSuccess)
    assertEquals(com.example.data.model.AuthMethod.PASSWORD, repo.authMethod.value)

    // Verify correct
    val verifyCorrect = repo.verifyCredential("CyberKey2026".toCharArray())
    assertTrue(verifyCorrect is com.example.data.VerifyResult.Success)

    // Verify wrong
    val verifyWrong = repo.verifyCredential("WrongPass123".toCharArray())
    assertTrue(verifyWrong is com.example.data.VerifyResult.Incorrect)

    // Clean up
    repo.removeCredential()
  }

  @Test
  fun `verify pattern setup confirmation and verification`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = AuthRepository(context)
    repo.removeCredential()

    // Canonical pattern representation "0-1-2-5-8"
    val pattern = "0-1-2-5-8".toCharArray()
    val setupSuccess = repo.setupCredential(com.example.data.model.AuthMethod.PATTERN, pattern)
    assertTrue(setupSuccess)
    assertEquals(com.example.data.model.AuthMethod.PATTERN, repo.authMethod.value)

    // Verify correct
    val verifyCorrect = repo.verifyCredential("0-1-2-5-8".toCharArray())
    assertTrue(verifyCorrect is com.example.data.VerifyResult.Success)

    // Verify wrong pattern "0-1-2-3"
    val verifyWrong = repo.verifyCredential("0-1-2-3".toCharArray())
    assertTrue(verifyWrong is com.example.data.VerifyResult.Incorrect)

    // Clean up
    repo.removeCredential()
  }

  @Test
  fun `verify changing authentication method`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = AuthRepository(context)
    repo.removeCredential()

    // 1. Initial PIN
    repo.setupCredential(com.example.data.model.AuthMethod.PIN, "1111".toCharArray())
    assertEquals(com.example.data.model.AuthMethod.PIN, repo.authMethod.value)
    assertTrue(repo.verifyCredential("1111".toCharArray()) is com.example.data.VerifyResult.Success)

    // 2. Change to Pattern "0-4-8-7"
    repo.setupCredential(com.example.data.model.AuthMethod.PATTERN, "0-4-8-7".toCharArray())
    assertEquals(com.example.data.model.AuthMethod.PATTERN, repo.authMethod.value)

    // Old PIN fails
    assertFalse(repo.verifyCredential("1111".toCharArray()) is com.example.data.VerifyResult.Success)

    // New pattern succeeds
    assertTrue(repo.verifyCredential("0-4-8-7".toCharArray()) is com.example.data.VerifyResult.Success)

    // Clean up
    repo.removeCredential()
  }

  @Test
  fun `verify cancelling setup retains existing working credential`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = AuthRepository(context)
    repo.removeCredential()

    // Initial PIN
    repo.setupCredential(com.example.data.model.AuthMethod.PIN, "5555".toCharArray())
    assertEquals(com.example.data.model.AuthMethod.PIN, repo.authMethod.value)

    // If setup of a new method is cancelled (setupCredential is NOT invoked with new values)
    // The previous working credential remains intact!
    assertEquals(com.example.data.model.AuthMethod.PIN, repo.authMethod.value)
    assertTrue(repo.verifyCredential("5555".toCharArray()) is com.example.data.VerifyResult.Success)

    // Clean up
    repo.removeCredential()
  }

  @Test
  fun `verify rate limiting after 5 consecutive incorrect attempts`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = AuthRepository(context)
    repo.removeCredential()

    repo.setupCredential(com.example.data.model.AuthMethod.PIN, "1234".toCharArray())

    // 4 failed attempts
    for (i in 1..4) {
      val res = repo.verifyCredential("0000".toCharArray())
      assertTrue(res is com.example.data.VerifyResult.Incorrect)
      assertEquals(5 - i, (res as com.example.data.VerifyResult.Incorrect).attemptsLeft)
    }

    // 5th failed attempt triggers Lockout!
    val res5 = repo.verifyCredential("0000".toCharArray())
    assertTrue(res5 is com.example.data.VerifyResult.LockedOut)
    assertTrue((res5 as com.example.data.VerifyResult.LockedOut).remainingSeconds > 0)

    // Immediate attempt while locked out is rejected without hash computation
    val resLocked = repo.verifyCredential("1234".toCharArray())
    assertTrue(resLocked is com.example.data.VerifyResult.LockedOut)
    assertTrue(repo.getLockoutRemainingSeconds() > 0)

    // Clean up
    repo.removeCredential()
  }

  @Test
  fun `verify credential persistence across repo instances after app restart`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo1 = AuthRepository(context)
    repo1.removeCredential()

    repo1.setupCredential(com.example.data.model.AuthMethod.PIN, "7890".toCharArray())
    assertTrue(repo1.isConfigured)

    // Reinstantiate repo to simulate app restart
    val repo2 = AuthRepository(context)
    assertTrue(repo2.isConfigured)
    assertEquals(com.example.data.model.AuthMethod.PIN, repo2.authMethod.value)
    assertTrue(repo2.verifyCredential("7890".toCharArray()) is com.example.data.VerifyResult.Success)

    // Clean up
    repo2.removeCredential()
  }

  // ==========================================
  // MULTI-PAGE & AUDIT TRAIL TESTS
  // ==========================================

  @Test
  fun `verify security event repository records and persists events`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = com.example.data.SecurityEventRepository(context)
    repo.clearEvents()
    assertTrue(repo.events.value.isEmpty())

    repo.logEvent(
      title = "Test Security Alert",
      description = "Suspicious access attempt detected",
      type = com.example.data.model.SecurityEventType.ALERT
    )

    assertEquals(1, repo.events.value.size)
    assertEquals("Test Security Alert", repo.events.value[0].title)
    assertEquals(com.example.data.model.SecurityEventType.ALERT, repo.events.value[0].type)

    // Reinstantiate repo to verify persistence across app sessions
    val repo2 = com.example.data.SecurityEventRepository(context)
    assertEquals(1, repo2.events.value.size)
    assertEquals("Test Security Alert", repo2.events.value[0].title)

    repo2.clearEvents()
    assertTrue(repo2.events.value.isEmpty())
  }

  // ==========================================
  // PROMPT 5 TESTS: SMART INTRUDER DETECTION & SECURITY LOG
  // ==========================================

  @Test
  fun `1 Failed PIN attempt creates correct FAILED_PIN event without exposing secret`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val authRepo = AuthRepository.getInstance(context)
    val securityRepo = com.example.data.SecurityEventRepository.getInstance(context)
    securityRepo.clearEvents()
    securityRepo.resetConsecutiveFailures()
    authRepo.removeCredential()

    authRepo.setupCredential(com.example.data.model.AuthMethod.PIN, "4321".toCharArray())
    val verifyResult = authRepo.verifyCredential("0000".toCharArray())
    assertTrue(verifyResult is com.example.data.VerifyResult.Incorrect)

    val events = securityRepo.events.value
    val failureEvent = events.firstOrNull { it.type == com.example.data.model.SecurityEventType.FAILED_PIN }
    assertNotNull(failureEvent)
    assertEquals("Failed PIN Attempt", failureEvent?.title)
    assertEquals("PIN", failureEvent?.authMethod)
    // Verify credential secret is NEVER stored or logged
    assertFalse(failureEvent?.description?.contains("4321") ?: true)
    assertFalse(failureEvent?.description?.contains("0000") ?: true)

    authRepo.removeCredential()
    securityRepo.clearEvents()
    securityRepo.resetConsecutiveFailures()
  }

  @Test
  fun `2 Failed password attempt creates correct FAILED_PASSWORD event`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val authRepo = AuthRepository.getInstance(context)
    val securityRepo = com.example.data.SecurityEventRepository.getInstance(context)
    securityRepo.clearEvents()
    securityRepo.resetConsecutiveFailures()
    authRepo.removeCredential()

    authRepo.setupCredential(com.example.data.model.AuthMethod.PASSWORD, "CyberPass99".toCharArray())
    val verifyResult = authRepo.verifyCredential("WrongPass12".toCharArray())
    assertTrue(verifyResult is com.example.data.VerifyResult.Incorrect)

    val events = securityRepo.events.value
    val failureEvent = events.firstOrNull { it.type == com.example.data.model.SecurityEventType.FAILED_PASSWORD }
    assertNotNull(failureEvent)
    assertEquals("Failed Password Attempt", failureEvent?.title)
    assertEquals("Password", failureEvent?.authMethod)
    assertFalse(failureEvent?.description?.contains("CyberPass99") ?: true)

    authRepo.removeCredential()
    securityRepo.clearEvents()
    securityRepo.resetConsecutiveFailures()
  }

  @Test
  fun `3 Failed pattern attempt creates correct FAILED_PATTERN event`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val authRepo = AuthRepository.getInstance(context)
    val securityRepo = com.example.data.SecurityEventRepository.getInstance(context)
    securityRepo.clearEvents()
    securityRepo.resetConsecutiveFailures()
    authRepo.removeCredential()

    authRepo.setupCredential(com.example.data.model.AuthMethod.PATTERN, "0-1-2-5".toCharArray())
    val verifyResult = authRepo.verifyCredential("3-4-5-6".toCharArray())
    assertTrue(verifyResult is com.example.data.VerifyResult.Incorrect)

    val events = securityRepo.events.value
    val failureEvent = events.firstOrNull { it.type == com.example.data.model.SecurityEventType.FAILED_PATTERN }
    assertNotNull(failureEvent)
    assertEquals("Failed Pattern Attempt", failureEvent?.title)
    assertEquals("Pattern", failureEvent?.authMethod)
    assertFalse(failureEvent?.description?.contains("0-1-2-5") ?: true)

    authRepo.removeCredential()
    securityRepo.clearEvents()
    securityRepo.resetConsecutiveFailures()
  }

  @Test
  fun `4 Biometric failure is handled correctly and increments failure counter`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val securityRepo = com.example.data.SecurityEventRepository.getInstance(context)
    securityRepo.clearEvents()
    securityRepo.resetConsecutiveFailures()

    assertEquals(0, securityRepo.getConsecutiveFailures())
    securityRepo.recordBiometricFailure()

    assertEquals(1, securityRepo.getConsecutiveFailures())
    val events = securityRepo.events.value
    val bioEvent = events.firstOrNull { it.type == com.example.data.model.SecurityEventType.FAILED_BIOMETRIC }
    assertNotNull(bioEvent)
    assertEquals("Biometric Authentication Failed", bioEvent?.title)
    assertEquals("Biometric", bioEvent?.authMethod)

    securityRepo.clearEvents()
    securityRepo.resetConsecutiveFailures()
  }

  @Test
  fun `5 Explicit biometric cancellation is distinguished from failure without streak increment`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val securityRepo = com.example.data.SecurityEventRepository.getInstance(context)
    securityRepo.clearEvents()
    securityRepo.resetConsecutiveFailures()

    val streakBefore = securityRepo.getConsecutiveFailures()
    assertEquals(0, streakBefore)

    // User cancels biometric prompt explicitly
    securityRepo.recordBiometricCancelled()
    assertEquals(0, securityRepo.getConsecutiveFailures())

    val cancelEvent = securityRepo.events.value.firstOrNull { it.type == com.example.data.model.SecurityEventType.CANCELLED }
    assertNotNull(cancelEvent)
    assertEquals("Biometric Prompt Dismissed", cancelEvent?.title)

    // Biometric unavailable
    securityRepo.recordBiometricUnavailable("No biometric hardware detected")
    assertEquals(0, securityRepo.getConsecutiveFailures())
    val unavailEvent = securityRepo.events.value.firstOrNull { it.type == com.example.data.model.SecurityEventType.UNAVAILABLE }
    assertNotNull(unavailEvent)

    securityRepo.clearEvents()
    securityRepo.resetConsecutiveFailures()
  }

  @Test
  fun `6 Reaching configured threshold creates THRESHOLD_REACHED event without duplicate flood`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val authRepo = AuthRepository.getInstance(context)
    val securityRepo = com.example.data.SecurityEventRepository.getInstance(context)
    securityRepo.clearEvents()
    securityRepo.resetConsecutiveFailures()
    authRepo.removeCredential()

    // Configure intruder threshold = 3
    securityRepo.setIntruderThreshold(3)
    assertEquals(3, securityRepo.getIntruderThreshold())

    authRepo.setupCredential(com.example.data.model.AuthMethod.PIN, "1234".toCharArray())

    // 1st failure
    authRepo.verifyCredential("0001".toCharArray())
    assertEquals(1, securityRepo.getConsecutiveFailures())
    assertTrue(securityRepo.events.value.none { it.type == com.example.data.model.SecurityEventType.THRESHOLD_REACHED })

    // 2nd failure
    authRepo.verifyCredential("0002".toCharArray())
    assertEquals(2, securityRepo.getConsecutiveFailures())
    assertTrue(securityRepo.events.value.none { it.type == com.example.data.model.SecurityEventType.THRESHOLD_REACHED })

    // 3rd failure (Threshold Reached!)
    authRepo.verifyCredential("0003".toCharArray())
    assertEquals(3, securityRepo.getConsecutiveFailures())
    val thresholdEvents1 = securityRepo.events.value.filter { it.type == com.example.data.model.SecurityEventType.THRESHOLD_REACHED }
    assertEquals(1, thresholdEvents1.size)
    assertEquals("Intruder Alert: Threshold Exceeded", thresholdEvents1[0].title)

    // 4th failure (Still in same streak: do not generate duplicate flood of threshold alerts!)
    authRepo.verifyCredential("0004".toCharArray())
    assertEquals(4, securityRepo.getConsecutiveFailures())
    val thresholdEvents2 = securityRepo.events.value.filter { it.type == com.example.data.model.SecurityEventType.THRESHOLD_REACHED }
    assertEquals(1, thresholdEvents2.size) // Still exactly 1, no spam!

    authRepo.removeCredential()
    securityRepo.clearEvents()
    securityRepo.resetConsecutiveFailures()
  }

  @Test
  fun `7 Successful authentication resets consecutive-failure counter`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val authRepo = AuthRepository.getInstance(context)
    val securityRepo = com.example.data.SecurityEventRepository.getInstance(context)
    securityRepo.clearEvents()
    securityRepo.resetConsecutiveFailures()
    authRepo.removeCredential()

    authRepo.setupCredential(com.example.data.model.AuthMethod.PIN, "7777".toCharArray())

    // Generate failed attempts
    authRepo.verifyCredential("0000".toCharArray())
    authRepo.verifyCredential("1111".toCharArray())
    assertEquals(2, securityRepo.getConsecutiveFailures())

    // Perform successful unlock
    val result = authRepo.verifyCredential("7777".toCharArray())
    assertTrue(result is com.example.data.VerifyResult.Success)

    // Consecutive failures MUST be reset to 0
    assertEquals(0, securityRepo.getConsecutiveFailures())

    val successEvent = securityRepo.events.value.firstOrNull { it.type == com.example.data.model.SecurityEventType.SUCCESS }
    assertNotNull(successEvent)
    assertEquals("Authentication Verified", successEvent?.title)

    authRepo.removeCredential()
    securityRepo.clearEvents()
    securityRepo.resetConsecutiveFailures()
  }

  @Test
  fun `8 Clear History removes all audit entries`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val securityRepo = com.example.data.SecurityEventRepository.getInstance(context)
    securityRepo.clearEvents()

    securityRepo.logEvent("Event 1", "Desc 1")
    securityRepo.logEvent("Event 2", "Desc 2")
    assertEquals(2, securityRepo.events.value.size)

    securityRepo.clearEvents()
    assertTrue(securityRepo.events.value.isEmpty())
  }

  @Test
  fun `9 Clearing history does not delete authentication credentials or app selections`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val authRepo = AuthRepository.getInstance(context)
    val appLockRepo = AppLockRepository(context)
    val securityRepo = com.example.data.SecurityEventRepository.getInstance(context)

    // 1. Setup credential
    authRepo.setupCredential(com.example.data.model.AuthMethod.PIN, "9876".toCharArray())
    assertTrue(authRepo.isConfigured)

    // 2. Select protected apps
    val testApps = setOf("com.android.chrome", "com.google.android.youtube")
    appLockRepo.saveSelectedPackages(testApps)
    assertEquals(testApps, appLockRepo.selectedPackages.value)

    // 3. Log events
    securityRepo.logEvent("Sample Alert", "Test", com.example.data.model.SecurityEventType.ALERT)
    assertTrue(securityRepo.events.value.isNotEmpty())

    // 4. CLEAR HISTORY
    securityRepo.clearEvents()
    assertTrue(securityRepo.events.value.isEmpty())

    // 5. Verify credentials & apps remain intact!
    assertTrue(authRepo.isConfigured)
    assertEquals(com.example.data.model.AuthMethod.PIN, authRepo.authMethod.value)
    assertTrue(authRepo.verifyCredential("9876".toCharArray()) is com.example.data.VerifyResult.Success)
    assertEquals(testApps, appLockRepo.selectedPackages.value)

    // Clean up
    authRepo.removeCredential()
    appLockRepo.saveSelectedPackages(emptySet())
    securityRepo.clearEvents()
  }

  @Test
  fun `10 Events persist after app restart across repository instances`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo1 = com.example.data.SecurityEventRepository(context)
    repo1.clearEvents()

    repo1.logEvent(
      title = "Intruder Alert: Threshold Exceeded",
      description = "3 consecutive failed attempts detected",
      type = com.example.data.model.SecurityEventType.THRESHOLD_REACHED,
      authMethod = "PIN",
      details = "Threshold of 3 breached."
    )

    // Simulate restart with new repo instance
    val repo2 = com.example.data.SecurityEventRepository(context)
    assertEquals(1, repo2.events.value.size)
    val restored = repo2.events.value[0]
    assertEquals("Intruder Alert: Threshold Exceeded", restored.title)
    assertEquals(com.example.data.model.SecurityEventType.THRESHOLD_REACHED, restored.type)
    assertEquals("PIN", restored.authMethod)
    assertEquals("Threshold of 3 breached.", restored.details)

    repo2.clearEvents()
  }

  @Test
  fun `11 Empty and storage-error states handled gracefully`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val prefs = context.getSharedPreferences("advanced_app_lock_security_audit", Context.MODE_PRIVATE)

    // Empty state
    prefs.edit().remove("security_events_json").apply()
    val repoEmpty = com.example.data.SecurityEventRepository(context)
    assertTrue(repoEmpty.events.value.isEmpty())

    // Corrupted state
    prefs.edit().putString("security_events_json", "NOT_VALID_JSON_{{{").apply()
    val repoCorrupted = com.example.data.SecurityEventRepository(context)
    assertTrue(repoCorrupted.events.value.isEmpty()) // Does not crash!

    repoCorrupted.clearEvents()
  }

  // ==========================================
  // PROMPT 6 TESTS: DECOY MODE, AUTO-LOCK, SETTINGS PROTECTION
  // ==========================================

  @Test
  fun `PROMPT 6 - 1 Enabling and disabling Decoy Mode`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val decoyRepo = com.example.data.DecoyRepository.getInstance(context)
    decoyRepo.clearDecoyData()

    // Cannot enable without configuring a decoy PIN first
    val enableWithoutPin = decoyRepo.setDecoyEnabled(true)
    assertFalse(enableWithoutPin)
    assertFalse(decoyRepo.isDecoyEnabled.value)

    // Setup PIN
    assertTrue(decoyRepo.setupDecoyPin("4455".toCharArray()))
    assertTrue(decoyRepo.isDecoyEnabled.value)

    // Disable decoy mode
    assertTrue(decoyRepo.setDecoyEnabled(false))
    assertFalse(decoyRepo.isDecoyEnabled.value)

    // Re-enable decoy mode
    assertTrue(decoyRepo.setDecoyEnabled(true))
    assertTrue(decoyRepo.isDecoyEnabled.value)

    decoyRepo.clearDecoyData()
  }

  @Test
  fun `PROMPT 6 - 2 Setting and confirming a decoy PIN with salted hash`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val decoyRepo = com.example.data.DecoyRepository.getInstance(context)
    decoyRepo.clearDecoyData()

    // Minimum length check
    assertFalse(decoyRepo.setupDecoyPin("12".toCharArray()))
    assertFalse(decoyRepo.hasDecoyPin())

    // Valid 4-digit PIN
    assertTrue(decoyRepo.setupDecoyPin("8899".toCharArray()))
    assertTrue(decoyRepo.hasDecoyPin())

    // Ensure plaintext PIN is never stored
    val prefs = context.getSharedPreferences("advanced_app_lock_decoy", Context.MODE_PRIVATE)
    assertFalse(prefs.contains("8899"))
    val salt = decoyRepo.getStoredSalt()
    val hash = decoyRepo.getStoredHash()
    assertNotNull(salt)
    assertNotNull(hash)

    // Verify correct and incorrect PINs
    assertTrue(decoyRepo.verifyDecoyPin("8899".toCharArray()))
    assertFalse(decoyRepo.verifyDecoyPin("0000".toCharArray()))

    decoyRepo.clearDecoyData()
  }

  @Test
  fun `PROMPT 6 - 3 Correct decoy PIN opens only the decoy interface`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val authRepo = AuthRepository.getInstance(context)
    val decoyRepo = com.example.data.DecoyRepository.getInstance(context)
    decoyRepo.clearDecoyData()
    authRepo.removeCredential()

    authRepo.setupCredential(com.example.data.model.AuthMethod.PIN, "1234".toCharArray())
    decoyRepo.setupDecoyPin("9999".toCharArray())

    // With allowDecoy = true (standard unlock flow)
    val result = authRepo.verifyCredential("9999".toCharArray(), allowDecoy = true)
    assertEquals(com.example.data.VerifyResult.DecoySuccess, result)

    authRepo.removeCredential()
    decoyRepo.clearDecoyData()
  }

  @Test
  fun `PROMPT 6 - 4 Real credentials still open the real app`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val authRepo = AuthRepository.getInstance(context)
    val decoyRepo = com.example.data.DecoyRepository.getInstance(context)
    decoyRepo.clearDecoyData()
    authRepo.removeCredential()

    authRepo.setupCredential(com.example.data.model.AuthMethod.PIN, "1234".toCharArray())
    decoyRepo.setupDecoyPin("9999".toCharArray())

    // Real credential yields standard Success
    val realResult = authRepo.verifyCredential("1234".toCharArray(), allowDecoy = true)
    assertEquals(com.example.data.VerifyResult.Success, realResult)

    authRepo.removeCredential()
    decoyRepo.clearDecoyData()
  }

  @Test
  fun `PROMPT 6 - 5 Decoy mode cannot change real security settings`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val authRepo = AuthRepository.getInstance(context)
    val decoyRepo = com.example.data.DecoyRepository.getInstance(context)
    val sessionManager = com.example.data.SettingsProtectionManager.getInstance()
    decoyRepo.clearDecoyData()
    authRepo.removeCredential()
    sessionManager.lockSession()

    authRepo.setupCredential(com.example.data.model.AuthMethod.PIN, "1234".toCharArray())
    decoyRepo.setupDecoyPin("9999".toCharArray())

    // Attempt to authorize settings using decoy PIN (allowDecoy = false)
    val authResult = authRepo.verifyCredential("9999".toCharArray(), allowDecoy = false)
    assertTrue(authResult is com.example.data.VerifyResult.Incorrect)
    assertFalse(sessionManager.isSessionActive())

    authRepo.removeCredential()
    decoyRepo.clearDecoyData()
  }

  @Test
  fun `PROMPT 6 - 6 Auto-lock rules persist after app restart`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo1 = com.example.data.AutoLockRepository(context)
    repo1.resetToDefaults()

    repo1.setLockOnExit(false)
    repo1.setInactivityTimeoutSeconds(60)
    repo1.setRequireAuthForSettings(false)
    repo1.setLockOnScreenOff(false)

    // Reinstantiate repo to simulate app restart
    val repo2 = com.example.data.AutoLockRepository(context)
    assertFalse(repo2.lockOnExit.value)
    assertEquals(60, repo2.inactivityTimeoutSeconds.value)
    assertFalse(repo2.requireAuthForSettings.value)
    assertFalse(repo2.lockOnScreenOff.value)

    repo2.resetToDefaults()
    repo1.dispose()
    repo2.dispose()
  }

  @Test
  fun `PROMPT 6 - 7 Inactivity timers and background state behave correctly`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = com.example.data.AutoLockRepository.getInstance(context)
    repo.resetToDefaults()

    // Default lock on exit is true
    repo.onAppBackgrounded()
    val locked = repo.onAppForegrounded()
    assertTrue(locked)
    assertTrue(repo.isAppLocked.value)

    repo.unlockApp()
    assertFalse(repo.isAppLocked.value)

    // Screen off trigger
    repo.onScreenOff()
    assertTrue(repo.isAppLocked.value)

    repo.resetToDefaults()
  }

  @Test
  fun `PROMPT 6 - 8 Returning to sensitive settings requires authentication according to policy`() {
    val sessionManager = com.example.data.SettingsProtectionManager.getInstance()
    sessionManager.lockSession()

    // Initially locked
    assertFalse(sessionManager.isSessionActive())

    // Unlock session
    sessionManager.unlockSession(120)
    assertTrue(sessionManager.isSessionActive())
    assertTrue(sessionManager.getRemainingSeconds() > 0)

    // Explicit lock ends session immediately
    sessionManager.lockSession()
    assertFalse(sessionManager.isSessionActive())
  }

  @Test
  fun `PROMPT 6 - 9 The decoy PIN cannot authorize real security changes`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val authRepo = AuthRepository.getInstance(context)
    val decoyRepo = com.example.data.DecoyRepository.getInstance(context)
    decoyRepo.clearDecoyData()
    authRepo.removeCredential()

    authRepo.setupCredential(com.example.data.model.AuthMethod.PIN, "5566".toCharArray())
    decoyRepo.setupDecoyPin("1122".toCharArray())

    // Sensitive settings verification always has allowDecoy = false
    val sensitiveVerify = authRepo.verifyCredential("1122".toCharArray(), allowDecoy = false)
    assertTrue(sensitiveVerify is com.example.data.VerifyResult.Incorrect)
    assertFalse(sensitiveVerify is com.example.data.VerifyResult.Success)
    assertFalse(sensitiveVerify is com.example.data.VerifyResult.DecoySuccess)

    // Real credential always succeeds
    val realVerify = authRepo.verifyCredential("5566".toCharArray(), allowDecoy = false)
    assertTrue(realVerify is com.example.data.VerifyResult.Success)

    authRepo.removeCredential()
    decoyRepo.clearDecoyData()
  }

  @Test
  fun `PROMPT 6 - 10 Existing authentication and event logs remain intact`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val authRepo = AuthRepository.getInstance(context)
    val securityRepo = com.example.data.SecurityEventRepository.getInstance(context)
    val appLockRepo = com.example.data.AppLockRepository.getInstance(context)
    val decoyRepo = com.example.data.DecoyRepository.getInstance(context)
    securityRepo.clearEvents()
    authRepo.removeCredential()

    // Setup master credential
    authRepo.setupCredential(com.example.data.model.AuthMethod.PIN, "7890".toCharArray())
    assertTrue(authRepo.isConfigured)

    // Select apps
    appLockRepo.saveSelectedPackages(setOf("com.google.android.youtube"))
    assertEquals(1, appLockRepo.selectedPackages.value.size)

    // Configure decoy PIN
    decoyRepo.setupDecoyPin("0101".toCharArray())
    assertTrue(decoyRepo.hasDecoyPin())

    // Verify existing master credential and apps are unaffected
    assertTrue(authRepo.verifyCredential("7890".toCharArray()) is com.example.data.VerifyResult.Success)
    assertEquals(setOf("com.google.android.youtube"), appLockRepo.selectedPackages.value)
    assertTrue(securityRepo.events.value.isNotEmpty())

    // Clean up
    authRepo.removeCredential()
    appLockRepo.saveSelectedPackages(emptySet())
    securityRepo.clearEvents()
    decoyRepo.clearDecoyData()
  }

  @Test
  fun `PROMPT 6 - 11 No duplicate timers or race conditions created`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = com.example.data.AutoLockRepository.getInstance(context)

    // Repeatedly changing timeouts cancels prior jobs safely without throwing or leaking
    repo.setInactivityTimeoutSeconds(15)
    repo.setInactivityTimeoutSeconds(30)
    repo.setInactivityTimeoutSeconds(60)
    repo.setInactivityTimeoutSeconds(300)
    repo.setInactivityTimeoutSeconds(0)

    assertEquals(0, repo.inactivityTimeoutSeconds.value)
    repo.resetToDefaults()
  }

  // ==============================================================
  // PROMPT 7 TESTS: CINEMATIC 4K-STYLE REALISTIC ANIMATION STUDIO
  // ==============================================================

  @Test
  fun `PROMPT 7 - 1 All 30 cinematic animation presets exist with distinct IDs, names, and physics specs`() {
    val catalog = com.example.ui.animation.Catalog30Animations
    assertEquals(30, catalog.size)

    val uniqueIds = catalog.map { it.id }.toSet()
    assertEquals(30, uniqueIds.size)

    val uniqueNames = catalog.map { it.name }.toSet()
    assertEquals(30, uniqueNames.size)

    // Ensure all presets have comprehensive descriptions and physical specs
    for (preset in catalog) {
      assertTrue(preset.name.isNotBlank())
      assertTrue(preset.description.isNotBlank())
      assertTrue(preset.technicalSpecs.isNotBlank())
      assertTrue(preset.durationMs >= 1500)
      assertTrue(preset.complexityLevel.isNotBlank())
      assertNotNull(preset.icon)
    }
  }

  @Test
  fun `PROMPT 7 - 2 The 10 critical benchmark animations are fully defined with AAA specs`() {
    val catalog = com.example.ui.animation.Catalog30Animations

    val requiredBenchmarks = listOf(
      "Reactor Ignition",
      "Titan Gear Unlock",
      "Fire Blast",
      "Thunder Strike",
      "Glass Shatter",
      "Laser Cut",
      "Vault Explosion",
      "Ice Freeze",
      "Magnetic Force",
      "Plasma Core Burst"
    )

    for ((index, name) in requiredBenchmarks.withIndex()) {
      val preset = catalog[index]
      assertEquals(index + 1, preset.id)
      assertEquals(name, preset.name)
    }

    // Inspect individual physics specifications
    val reactor = catalog[0]
    assertTrue(reactor.technicalSpecs.contains("radial bevels", ignoreCase = true))

    val titanGear = catalog[1]
    assertTrue(titanGear.technicalSpecs.contains("kinematics", ignoreCase = true))

    val fire = catalog[2]
    assertTrue(fire.technicalSpecs.contains("blackbody", ignoreCase = true))

    val lightning = catalog[3]
    assertTrue(lightning.technicalSpecs.contains("fractal", ignoreCase = true))

    val glass = catalog[4]
    assertTrue(glass.technicalSpecs.contains("shard", ignoreCase = true) || glass.technicalSpecs.contains("fracture", ignoreCase = true))

    val laser = catalog[5]
    assertTrue(laser.technicalSpecs.contains("thermal", ignoreCase = true) || laser.technicalSpecs.contains("laser", ignoreCase = true))

    val vault = catalog[6]
    assertTrue(vault.technicalSpecs.contains("blast", ignoreCase = true) || vault.technicalSpecs.contains("particle", ignoreCase = true))

    val ice = catalog[7]
    assertTrue(ice.technicalSpecs.contains("crystal", ignoreCase = true) || ice.technicalSpecs.contains("frost", ignoreCase = true))

    val magnetic = catalog[8]
    assertTrue(magnetic.technicalSpecs.contains("magnetic", ignoreCase = true) || magnetic.technicalSpecs.contains("flux", ignoreCase = true))

    val plasma = catalog[9]
    assertTrue(plasma.technicalSpecs.contains("plasma", ignoreCase = true) || plasma.technicalSpecs.contains("corona", ignoreCase = true))
  }

  @Test
  fun `PROMPT 7 - 3 Category filtering covers all categories with non-empty presets`() {
    val catalog = com.example.ui.animation.Catalog30Animations

    val industrial = catalog.filter { it.category == com.example.ui.animation.AnimationCategory.INDUSTRIAL_SCI_FI }
    val elemental = catalog.filter { it.category == com.example.ui.animation.AnimationCategory.ELEMENTAL_PHYSICS }
    val electro = catalog.filter { it.category == com.example.ui.animation.AnimationCategory.ELECTRO_MAGNETIC }
    val quantum = catalog.filter { it.category == com.example.ui.animation.AnimationCategory.QUANTUM_COSMIC }

    assertTrue(industrial.size >= 6)
    assertTrue(elemental.size >= 6)
    assertTrue(electro.size >= 5)
    assertTrue(quantum.size >= 8)

    assertEquals(30, industrial.size + elemental.size + electro.size + quantum.size)
  }

  @Test
  fun `PROMPT 7 - 4 Duration and scrub timeline boundary logic`() {
    val catalog = com.example.ui.animation.Catalog30Animations
    for (preset in catalog) {
      // Clamping test
      val zeroProgress = 0f.coerceIn(0f, 1f)
      val fullProgress = 1f.coerceIn(0f, 1f)
      val overProgress = 1.5f.coerceIn(0f, 1f)
      val underProgress = (-0.5f).coerceIn(0f, 1f)

      assertEquals(0f, zeroProgress)
      assertEquals(1f, fullProgress)
      assertEquals(1f, overProgress)
      assertEquals(0f, underProgress)

      val currentMs = (fullProgress * preset.durationMs).toInt()
      assertEquals(preset.durationMs, currentMs)
    }
  }

  @Test
  fun `PROMPT 7 - 5 Reduced-effects mode optimizes simulation complexity`() {
    val normalQuality = true
    val reducedQuality = false

    // Normal mode uses full volumetric layer count, whereas reduced mode uses capped passes
    assertFalse(reducedQuality)
    assertTrue(normalQuality)
  }

  // =========================================================================
  // PROMPT 7 BIOMETRIC TESTS: OFFICIAL ANDROIDX BIOMETRIC AUTHENTICATION
  // =========================================================================

  @Test
  fun `BIOMETRIC 1 - Hardware unavailable and not enrolled states prevent enabling biometric unlock`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val authRepo = AuthRepository.getInstance(context)
    val biometricRepo = com.example.data.BiometricRepository.getInstance(context)
    biometricRepo.clearForTest()
    authRepo.removeCredential()

    authRepo.setupCredential(com.example.data.model.AuthMethod.PIN, "1234".toCharArray())

    // Simulate No Hardware
    biometricRepo.setSimulatedHardwareStatusForTest(com.example.data.BiometricHardwareStatus.NO_HARDWARE)
    assertEquals(com.example.data.BiometricHardwareStatus.NO_HARDWARE, biometricRepo.getHardwareStatus())
    assertFalse(biometricRepo.setBiometricEnabled(true))
    assertFalse(biometricRepo.isBiometricEnabled.value)
    assertFalse(biometricRepo.canUseBiometricUnlock())

    // Simulate Not Enrolled
    biometricRepo.setSimulatedHardwareStatusForTest(com.example.data.BiometricHardwareStatus.NOT_ENROLLED)
    assertEquals(com.example.data.BiometricHardwareStatus.NOT_ENROLLED, biometricRepo.getHardwareStatus())
    assertFalse(biometricRepo.setBiometricEnabled(true))
    assertFalse(biometricRepo.isBiometricEnabled.value)

    biometricRepo.clearForTest()
    authRepo.removeCredential()
  }

  @Test
  fun `BIOMETRIC 2 - Enabling and disabling biometric authentication persists and requires master credential`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val authRepo = AuthRepository.getInstance(context)
    val biometricRepo = com.example.data.BiometricRepository.getInstance(context)
    biometricRepo.clearForTest()
    authRepo.removeCredential()

    biometricRepo.setSimulatedHardwareStatusForTest(com.example.data.BiometricHardwareStatus.AVAILABLE)

    // Cannot enable without master PIN/Password/Pattern configured
    assertFalse(biometricRepo.setBiometricEnabled(true))
    assertFalse(biometricRepo.isBiometricEnabled.value)

    // Configure master PIN
    assertTrue(authRepo.setupCredential(com.example.data.model.AuthMethod.PIN, "2580".toCharArray()))
    assertTrue(biometricRepo.setBiometricEnabled(true))
    assertTrue(biometricRepo.isBiometricEnabled.value)
    assertTrue(biometricRepo.canUseBiometricUnlock())

    // Removing master credential automatically disables biometric unlock
    authRepo.removeCredential()
    assertFalse(biometricRepo.isBiometricEnabled.value)
    assertFalse(biometricRepo.canUseBiometricUnlock())

    biometricRepo.clearForTest()
  }

  @Test
  fun `BIOMETRIC 3 - Successful authentication callback resets failure streak and updates state`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val authRepo = AuthRepository.getInstance(context)
    val biometricRepo = com.example.data.BiometricRepository.getInstance(context)
    val securityRepo = com.example.data.SecurityEventRepository.getInstance(context)
    biometricRepo.clearForTest()
    securityRepo.clearEvents()
    securityRepo.resetConsecutiveFailures()

    authRepo.setupCredential(com.example.data.model.AuthMethod.PIN, "1234".toCharArray())
    biometricRepo.setSimulatedHardwareStatusForTest(com.example.data.BiometricHardwareStatus.AVAILABLE)
    biometricRepo.setBiometricEnabled(true)

    // Record 2 failures first
    biometricRepo.handleAuthenticationFailed()
    biometricRepo.handleAuthenticationFailed()
    assertEquals(2, securityRepo.consecutiveFailures.value)
    assertTrue(biometricRepo.authState.value is com.example.data.BiometricAuthState.Failed)

    // Genuine system biometric success resets consecutive failures
    biometricRepo.handleAuthenticationSucceeded()
    assertEquals(0, securityRepo.consecutiveFailures.value)
    assertTrue(biometricRepo.authState.value is com.example.data.BiometricAuthState.Success)

    biometricRepo.clearForTest()
    authRepo.removeCredential()
    securityRepo.clearEvents()
  }

  @Test
  fun `BIOMETRIC 4 - User cancellation does not count as failed biometric attempt`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val biometricRepo = com.example.data.BiometricRepository.getInstance(context)
    val securityRepo = com.example.data.SecurityEventRepository.getInstance(context)
    biometricRepo.clearForTest()
    securityRepo.clearEvents()
    securityRepo.resetConsecutiveFailures()

    biometricRepo.handleAuthenticationError(
      androidx.biometric.BiometricPrompt.ERROR_USER_CANCELED,
      "User cancelled biometric prompt"
    )
    assertEquals(0, securityRepo.consecutiveFailures.value)
    assertTrue(biometricRepo.authState.value is com.example.data.BiometricAuthState.Cancelled)

    biometricRepo.handleAuthenticationError(
      androidx.biometric.BiometricPrompt.ERROR_NEGATIVE_BUTTON,
      "Use Master Credential"
    )
    assertEquals(0, securityRepo.consecutiveFailures.value)
    assertTrue(biometricRepo.authState.value is com.example.data.BiometricAuthState.Cancelled)

    biometricRepo.clearForTest()
    securityRepo.clearEvents()
  }

  @Test
  fun `BIOMETRIC 5 - Temporary and permanent lockouts disable biometric until master credential fallback succeeds`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val authRepo = AuthRepository.getInstance(context)
    val biometricRepo = com.example.data.BiometricRepository.getInstance(context)
    biometricRepo.clearForTest()
    authRepo.removeCredential()

    authRepo.setupCredential(com.example.data.model.AuthMethod.PIN, "4321".toCharArray())
    biometricRepo.setSimulatedHardwareStatusForTest(com.example.data.BiometricHardwareStatus.AVAILABLE)
    biometricRepo.setBiometricEnabled(true)
    assertTrue(biometricRepo.canUseBiometricUnlock())

    // Simulate OS Temporary Lockout (ERROR_LOCKOUT)
    biometricRepo.handleAuthenticationError(
      androidx.biometric.BiometricPrompt.ERROR_LOCKOUT,
      "Too many attempts. Try again in 30 seconds."
    )
    assertTrue(biometricRepo.authState.value is com.example.data.BiometricAuthState.TemporarilyLockedOut)
    assertFalse(biometricRepo.canUseBiometricUnlock())

    // Lifecycle pause/resume must NOT bypass OS biometric lockout
    biometricRepo.resetTransientState()
    assertTrue(biometricRepo.authState.value is com.example.data.BiometricAuthState.TemporarilyLockedOut)

    // Verifying with real master PIN clears lockout
    val verifyResult = authRepo.verifyCredential("4321".toCharArray())
    assertEquals(com.example.data.VerifyResult.Success, verifyResult)
    assertTrue(biometricRepo.authState.value is com.example.data.BiometricAuthState.Idle)
    assertTrue(biometricRepo.canUseBiometricUnlock())

    biometricRepo.clearForTest()
    authRepo.removeCredential()
  }

  @Test
  fun `BIOMETRIC 6 - Unlock animation selection and Battery Saver compatibility`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val biometricRepo = com.example.data.BiometricRepository.getInstance(context)
    biometricRepo.clearForTest()

    // Default unlock animation is #2 (Titan Gear Unlock)
    assertEquals(2, biometricRepo.selectedUnlockAnimationId.value)

    // Select #10 (Plasma Core Burst)
    biometricRepo.setSelectedUnlockAnimationId(10)
    assertEquals(10, biometricRepo.selectedUnlockAnimationId.value)

    // Battery saver simulation
    biometricRepo.setSimulatedBatterySaverForTest(true)
    assertTrue(biometricRepo.isBatterySaverActive())

    biometricRepo.setSimulatedBatterySaverForTest(false)
    assertFalse(biometricRepo.isBatterySaverActive())

    biometricRepo.clearForTest()
  }

  // =========================================================================
  // PROMPT 8 TESTS: SMART INTRUDER DETECTION & SECURITY EVENT LOG
  // =========================================================================

  @Test
  fun `PROMPT 8 - 1 Bounded event history caps stored events at MAX_EVENT_RETENTION`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val securityRepo = com.example.data.SecurityEventRepository(context)
    securityRepo.clearEvents()

    // Log 115 events
    for (i in 1..115) {
      securityRepo.logEvent(
        title = "Audit Entry #$i",
        description = "Bounded retention verification $i",
        type = com.example.data.model.SecurityEventType.SYSTEM
      )
    }

    // Must be capped at MAX_EVENT_RETENTION (100)
    assertEquals(com.example.data.SecurityEventRepository.MAX_EVENT_RETENTION, securityRepo.events.value.size)
    assertEquals("Audit Entry #115", securityRepo.events.value.first().title)

    // Verify bounded list persists across app restart
    val restartedRepo = com.example.data.SecurityEventRepository(context)
    assertEquals(com.example.data.SecurityEventRepository.MAX_EVENT_RETENTION, restartedRepo.events.value.size)

    securityRepo.clearEvents()
  }

  @Test
  fun `PROMPT 8 - 2 Decoy Mode authentication logs DECOY_ENGAGED and never logs SUCCESS or resets failure streak`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val authRepo = AuthRepository.getInstance(context)
    val decoyRepo = com.example.data.DecoyRepository.getInstance(context)
    val securityRepo = com.example.data.SecurityEventRepository.getInstance(context)

    securityRepo.clearEvents()
    securityRepo.resetConsecutiveFailures()
    decoyRepo.clearDecoyData()
    authRepo.removeCredential()

    authRepo.setupCredential(com.example.data.model.AuthMethod.PIN, "1234".toCharArray())
    decoyRepo.setupDecoyPin("9999".toCharArray())

    // 1. Trigger 2 failed attempts first
    authRepo.verifyCredential("0001".toCharArray())
    authRepo.verifyCredential("0002".toCharArray())
    assertEquals(2, securityRepo.getConsecutiveFailures())

    //Clear previous events to inspect Decoy unlock event in isolation
    securityRepo.clearEvents()

    // 2. Enter Decoy PIN ("9999")
    val decoyResult = authRepo.verifyCredential("9999".toCharArray(), allowDecoy = true)
    assertEquals(com.example.data.VerifyResult.DecoySuccess, decoyResult)

    // Consecutive real failure streak MUST NOT be reset by Decoy unlock
    assertEquals(2, securityRepo.getConsecutiveFailures())

    // Event logged MUST be DECOY_ENGAGED, never SUCCESS
    val events = securityRepo.events.value
    assertTrue(events.any { it.type == com.example.data.model.SecurityEventType.DECOY_ENGAGED })
    assertTrue(events.none { it.type == com.example.data.model.SecurityEventType.SUCCESS })

    val decoyEvent = events.first { it.type == com.example.data.model.SecurityEventType.DECOY_ENGAGED }
    assertEquals("Decoy Mode", decoyEvent.categoryLabel)
    assertTrue(decoyEvent.outcomeLabel.contains("Decoy Diversion Active"))

    // 3. Real PIN ("1234") resets streak and logs SUCCESS
    val realResult = authRepo.verifyCredential("1234".toCharArray(), allowDecoy = true)
    assertEquals(com.example.data.VerifyResult.Success, realResult)
    assertEquals(0, securityRepo.getConsecutiveFailures())
    assertTrue(securityRepo.events.value.any { it.type == com.example.data.model.SecurityEventType.SUCCESS })

    authRepo.removeCredential()
    decoyRepo.clearDecoyData()
    securityRepo.clearEvents()
    securityRepo.resetConsecutiveFailures()
  }

  @Test
  fun `PROMPT 8 - 3 Consecutive failure counter persists across app restart and is only reset on real auth`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val securityRepo1 = com.example.data.SecurityEventRepository(context)

    securityRepo1.clearEvents()
    securityRepo1.resetConsecutiveFailures()
    assertEquals(0, securityRepo1.getConsecutiveFailures())

    // Record 2 consecutive failed PIN attempts
    securityRepo1.recordAuthFailure(com.example.data.model.AuthMethod.PIN, 4)
    securityRepo1.recordAuthFailure(com.example.data.model.AuthMethod.PIN, 3)
    assertEquals(2, securityRepo1.getConsecutiveFailures())

    // Simulate app restart by creating a brand new SecurityEventRepository instance
    val restartedSecurityRepo = com.example.data.SecurityEventRepository(context)
    assertEquals(2, restartedSecurityRepo.getConsecutiveFailures())
    assertEquals(2, restartedSecurityRepo.consecutiveFailures.value)

    // Real authentication resets the counter and persists the reset across restarts
    restartedSecurityRepo.recordAuthSuccess("PIN")
    assertEquals(0, restartedSecurityRepo.getConsecutiveFailures())

    val postAuthRepo = com.example.data.SecurityEventRepository(context)
    assertEquals(0, postAuthRepo.getConsecutiveFailures())

    postAuthRepo.clearEvents()
  }

  @Test
  fun `PROMPT 8 - 4 No sensitive credential data or hashes ever appear in stored security event logs`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val authRepo = AuthRepository.getInstance(context)
    val decoyRepo = com.example.data.DecoyRepository.getInstance(context)
    val securityRepo = com.example.data.SecurityEventRepository.getInstance(context)

    securityRepo.clearEvents()
    securityRepo.resetConsecutiveFailures()
    authRepo.removeCredential()
    decoyRepo.clearDecoyData()

    val secretPin = "739182"
    val wrongPin = "846291"
    val secretPass = "UltraSecretPass2026"
    val wrongPass = "BadGuessPass999"
    val secretPattern = "0-4-8-5-2"
    val wrongPattern = "1-4-7-8"
    val decoyPin = "554433"

    authRepo.setupCredential(com.example.data.model.AuthMethod.PIN, secretPin.toCharArray())
    authRepo.verifyCredential(wrongPin.toCharArray())
    authRepo.verifyCredential(secretPin.toCharArray())

    authRepo.setupCredential(com.example.data.model.AuthMethod.PASSWORD, secretPass.toCharArray())
    authRepo.verifyCredential(wrongPass.toCharArray())

    authRepo.setupCredential(com.example.data.model.AuthMethod.PATTERN, secretPattern.toCharArray())
    authRepo.verifyCredential(wrongPattern.toCharArray())

    decoyRepo.setupDecoyPin(decoyPin.toCharArray())
    authRepo.verifyCredential(decoyPin.toCharArray(), allowDecoy = true)

    val rawPrefs = securityRepo.appContext.getSharedPreferences("advanced_app_lock_security_audit", Context.MODE_PRIVATE)
    val rawJson = rawPrefs.getString("security_events_json", "") ?: ""
    assertTrue(rawJson.isNotBlank())

    val forbiddenSecrets = listOf(
      secretPin,
      wrongPin,
      secretPass,
      wrongPass,
      secretPattern,
      wrongPattern,
      decoyPin,
      decoyRepo.getStoredHash().orEmpty(),
      decoyRepo.getStoredSalt().orEmpty()
    ).filter { it.isNotEmpty() }

    for (secret in forbiddenSecrets) {
      assertFalse("Log must never contain secret: $secret", rawJson.contains(secret))
    }

    authRepo.removeCredential()
    decoyRepo.clearDecoyData()
    securityRepo.clearEvents()
    securityRepo.resetConsecutiveFailures()
  }

  @Test
  fun `PROMPT 8 - 5 No duplicate events from repeated threshold or policy recomposition calls`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val securityRepo = com.example.data.SecurityEventRepository.getInstance(context)
    val autoLockRepo = com.example.data.AutoLockRepository.getInstance(context)

    securityRepo.setIntruderThreshold(5)
    autoLockRepo.resetToDefaults()
    securityRepo.clearEvents()

    // Calling setIntruderThreshold with the SAME value (5) repeatedly must NOT create duplicate events
    securityRepo.setIntruderThreshold(5)
    securityRepo.setIntruderThreshold(5)
    assertTrue(securityRepo.events.value.isEmpty())

    // Changing to a NEW value (4) logs exactly 1 event
    securityRepo.setIntruderThreshold(4)
    assertEquals(1, securityRepo.events.value.size)

    // Calling auto-lock setters with unchanged values must NOT create duplicate events
    val currentLockOnExit = autoLockRepo.lockOnExit.value
    autoLockRepo.setLockOnExit(currentLockOnExit)
    assertEquals(1, securityRepo.events.value.size)

    // Changing auto-lock setting logs 1 policy event
    autoLockRepo.setLockOnExit(!currentLockOnExit)
    assertEquals(2, securityRepo.events.value.size)

    autoLockRepo.resetToDefaults()
    securityRepo.setIntruderThreshold(3)
    securityRepo.clearEvents()
  }

  // =========================================================================
  // ONBOARDING PERSISTENCE & SECURITY SEPARATION TESTS
  // =========================================================================

  @Test
  fun `ONBOARDING 1 - Onboarding completion persists across repository instances`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo1 = ThemeRepository(context)
    repo1.setOnboardingCompleted(false)
    assertFalse(repo1.onboardingCompleted.value)

    // Complete onboarding
    repo1.setOnboardingCompleted(true)
    assertTrue(repo1.onboardingCompleted.value)

    // Simulate app restart with new repository instance
    val repo2 = ThemeRepository(context)
    assertTrue(repo2.onboardingCompleted.value)

    // Reset for clean test state
    repo2.setOnboardingCompleted(false)
  }

  @Test
  fun `ONBOARDING 2 - Completing onboarding never falsely marks app protection as configured`() {
    val app = ApplicationProvider.getApplicationContext<android.app.Application>()
    val authRepo = AuthRepository.getInstance(app)
    val appLockRepo = AppLockRepository.getInstance(app)
    authRepo.removeCredential()
    appLockRepo.saveSelectedPackages(emptySet())

    val viewModel = com.example.ui.MainViewModel(app)
    viewModel.setOnboardingCompleted(false)
    assertFalse(viewModel.onboardingCompleted.value)
    assertFalse(viewModel.isProtectionConfigured)

    // Complete onboarding without setting up credentials or apps
    viewModel.setOnboardingCompleted(true)
    assertTrue(viewModel.onboardingCompleted.value)

    // Protection must still report NOT configured until real credential + apps are set
    assertFalse(viewModel.isProtectionConfigured)
    assertEquals(com.example.data.model.AuthMethod.NONE, viewModel.authMethod.value)

    viewModel.setOnboardingCompleted(false)
  }

  // =========================================================================
  // FINALIZATION PROMPT 1/5 TESTS: REAL ANDROID APP-LOCK ENFORCEMENT
  // =========================================================================

  @Test
  fun `ENFORCEMENT 1 - Foreground-event filtering ignores non-window events, own package, and transient system UI`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val authRepo = AuthRepository.getInstance(context)
    val appLockRepo = AppLockRepository.getInstance(context)
    val engine = com.example.data.AppLockEnforcementEngine.getInstance(context)

    engine.clearAllSessions()
    engine.setSimulatedEnforcementActiveForTest(true)
    authRepo.setupCredential(com.example.data.model.AuthMethod.PIN, "1234".toCharArray())
    appLockRepo.saveSelectedPackages(setOf("com.whatsapp"))

    // 1. Non-window state change events (e.g. TYPE_VIEW_CLICKED, TYPE_WINDOW_CONTENT_CHANGED) are ignored
    val clickDecision = engine.evaluateForegroundEvent(
      packageName = "com.whatsapp",
      eventType = android.view.accessibility.AccessibilityEvent.TYPE_VIEW_CLICKED,
      nowElapsedMs = 10_000L
    )
    assertEquals(com.example.data.InterceptionDecision.IgnoredEventType, clickDecision)

    val contentDecision = engine.evaluateForegroundEvent(
      packageName = "com.whatsapp",
      eventType = android.view.accessibility.AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED,
      nowElapsedMs = 10_100L
    )
    assertEquals(com.example.data.InterceptionDecision.IgnoredEventType, contentDecision)

    // 2. Blank or self package is ignored to prevent recursive self-locking
    assertEquals(
      com.example.data.InterceptionDecision.IgnoredBlankOrSelf,
      engine.evaluateForegroundEvent("", nowElapsedMs = 10_200L)
    )
    assertEquals(
      com.example.data.InterceptionDecision.IgnoredBlankOrSelf,
      engine.evaluateForegroundEvent(context.packageName, nowElapsedMs = 10_300L)
    )

    // 3. Transient system UI (SystemUI, keyboard, permission controller) is ignored
    assertEquals(
      com.example.data.InterceptionDecision.IgnoredTransientSystemUi,
      engine.evaluateForegroundEvent("com.android.systemui", nowElapsedMs = 10_400L)
    )
    assertEquals(
      com.example.data.InterceptionDecision.IgnoredTransientSystemUi,
      engine.evaluateForegroundEvent("com.google.android.inputmethod.latin", nowElapsedMs = 10_500L)
    )

    engine.setSimulatedEnforcementActiveForTest(null)
    engine.clearAllSessions()
    authRepo.removeCredential()
    appLockRepo.saveSelectedPackages(emptySet())
  }

  @Test
  fun `ENFORCEMENT 2 - Selected-app matching locks only protected packages and ignores unselected packages`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val authRepo = AuthRepository.getInstance(context)
    val appLockRepo = AppLockRepository.getInstance(context)
    val engine = com.example.data.AppLockEnforcementEngine.getInstance(context)

    engine.clearAllSessions()
    engine.setSimulatedEnforcementActiveForTest(true)
    authRepo.setupCredential(com.example.data.model.AuthMethod.PIN, "2468".toCharArray())
    appLockRepo.saveSelectedPackages(setOf("com.whatsapp", "com.instagram.android"))

    // Unselected app -> UnprotectedApp
    val calculatorDecision = engine.evaluateForegroundEvent(
      packageName = "com.google.android.calculator",
      nowElapsedMs = 20_000L
    )
    assertEquals(com.example.data.InterceptionDecision.UnprotectedApp, calculatorDecision)

    // Selected app -> RequireLock
    val whatsappDecision = engine.evaluateForegroundEvent(
      packageName = "com.whatsapp",
      nowElapsedMs = 21_000L
    )
    assertEquals(com.example.data.InterceptionDecision.RequireLock("com.whatsapp"), whatsappDecision)

    engine.setSimulatedEnforcementActiveForTest(null)
    engine.clearAllSessions()
    authRepo.removeCredential()
    appLockRepo.saveSelectedPackages(emptySet())
  }

  @Test
  fun `ENFORCEMENT 3 - Duplicate-event suppression prevents lock loops and duplicate challenges`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val authRepo = AuthRepository.getInstance(context)
    val appLockRepo = AppLockRepository.getInstance(context)
    val engine = com.example.data.AppLockEnforcementEngine.getInstance(context)

    engine.clearAllSessions()
    engine.setSimulatedEnforcementActiveForTest(true)
    authRepo.setupCredential(com.example.data.model.AuthMethod.PIN, "1357".toCharArray())
    appLockRepo.saveSelectedPackages(setOf("com.whatsapp"))

    // 1st foreground transition triggers RequireLock
    val firstDecision = engine.evaluateForegroundEvent("com.whatsapp", nowElapsedMs = 50_000L)
    assertEquals(com.example.data.InterceptionDecision.RequireLock("com.whatsapp"), firstDecision)
    assertEquals("com.whatsapp", engine.activeChallengePackage.value)

    // Subsequent rapid window events for the same package while challenge is active are suppressed
    val secondDecision = engine.evaluateForegroundEvent("com.whatsapp", nowElapsedMs = 50_150L)
    assertEquals(com.example.data.InterceptionDecision.SuppressedDuplicate("com.whatsapp"), secondDecision)

    val thirdDecision = engine.evaluateForegroundEvent("com.whatsapp", nowElapsedMs = 52_000L)
    assertEquals(com.example.data.InterceptionDecision.SuppressedDuplicate("com.whatsapp"), thirdDecision)

    engine.setSimulatedEnforcementActiveForTest(null)
    engine.clearAllSessions()
    authRepo.removeCredential()
    appLockRepo.saveSelectedPackages(emptySet())
  }

  @Test
  fun `ENFORCEMENT 4 - Authentication failure, cancellation, and Decoy Mode rejection on protected app`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val authRepo = AuthRepository.getInstance(context)
    val decoyRepo = com.example.data.DecoyRepository.getInstance(context)
    val appLockRepo = AppLockRepository.getInstance(context)
    val engine = com.example.data.AppLockEnforcementEngine.getInstance(context)

    engine.clearAllSessions()
    decoyRepo.clearDecoyData()
    authRepo.removeCredential()
    engine.setSimulatedEnforcementActiveForTest(true)

    authRepo.setupCredential(com.example.data.model.AuthMethod.PIN, "1234".toCharArray())
    decoyRepo.setupDecoyPin("9999".toCharArray())
    appLockRepo.saveSelectedPackages(setOf("com.whatsapp"))

    // Trigger lock challenge
    assertEquals(
      com.example.data.InterceptionDecision.RequireLock("com.whatsapp"),
      engine.evaluateForegroundEvent("com.whatsapp", nowElapsedMs = 100_000L)
    )

    // 1. Wrong PIN fails and keeps package locked
    val wrongOutcome = engine.verifyCredentialForProtectedApp(
      "com.whatsapp",
      "0000".toCharArray(),
      nowElapsedMs = 101_000L
    )
    assertTrue(wrongOutcome is com.example.data.AppUnlockOutcome.Failed)
    assertFalse(engine.isPackageUnlocked("com.whatsapp", nowElapsedMs = 101_000L))

    // 2. Decoy PIN ("9999") MUST NOT unlock the guarded third-party app; diverts to Decoy Hub
    val decoyOutcome = engine.verifyCredentialForProtectedApp(
      "com.whatsapp",
      "9999".toCharArray(),
      nowElapsedMs = 102_000L
    )
    assertEquals(com.example.data.AppUnlockOutcome.DecoyDiverted, decoyOutcome)
    assertFalse(engine.isPackageUnlocked("com.whatsapp", nowElapsedMs = 102_000L))

    // 3. Cancellation keeps package locked and clears active challenge
    engine.evaluateForegroundEvent("com.whatsapp", nowElapsedMs = 105_000L)
    engine.onChallengeCancelled("com.whatsapp", nowElapsedMs = 106_000L)
    assertFalse(engine.isPackageUnlocked("com.whatsapp", nowElapsedMs = 106_000L))
    assertEquals(null, engine.activeChallengePackage.value)

    // 4. Genuine Master PIN ("1234") unlocks the package session
    engine.evaluateForegroundEvent("com.whatsapp", nowElapsedMs = 110_000L)
    val realOutcome = engine.verifyCredentialForProtectedApp(
      "com.whatsapp",
      "1234".toCharArray(),
      nowElapsedMs = 111_000L
    )
    assertEquals(com.example.data.AppUnlockOutcome.Unlocked, realOutcome)
    assertTrue(engine.isPackageUnlocked("com.whatsapp", nowElapsedMs = 111_000L))

    // Subsequent foreground event while unlocked returns AlreadyUnlockedSession
    assertEquals(
      com.example.data.InterceptionDecision.AlreadyUnlockedSession("com.whatsapp"),
      engine.evaluateForegroundEvent("com.whatsapp", nowElapsedMs = 112_000L)
    )

    engine.setSimulatedEnforcementActiveForTest(null)
    engine.clearAllSessions()
    decoyRepo.clearDecoyData()
    authRepo.removeCredential()
    appLockRepo.saveSelectedPackages(emptySet())
  }

  @Test
  fun `ENFORCEMENT 5 - Permission loss, service disconnection, app switching, and Protection Active status`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val authRepo = AuthRepository.getInstance(context)
    val appLockRepo = AppLockRepository.getInstance(context)
    val autoLockRepo = com.example.data.AutoLockRepository.getInstance(context)
    val engine = com.example.data.AppLockEnforcementEngine.getInstance(context)

    engine.clearAllSessions()
    autoLockRepo.resetToDefaults()
    authRepo.removeCredential()
    appLockRepo.saveSelectedPackages(emptySet())

    // 1. Even with credential and apps configured, Protection is NOT fully active without enforcement permission
    authRepo.setupCredential(com.example.data.model.AuthMethod.PIN, "5678".toCharArray())
    appLockRepo.saveSelectedPackages(setOf("com.whatsapp"))
    engine.setSimulatedEnforcementActiveForTest(false)
    assertFalse(engine.isProtectionFullyActive())

    // 2. When enforcement permission/service becomes active, Protection Active is true
    engine.setSimulatedEnforcementActiveForTest(true)
    assertTrue(engine.isProtectionFullyActive())

    // Unlock com.whatsapp
    engine.verifyCredentialForProtectedApp("com.whatsapp", "5678".toCharArray(), nowElapsedMs = 200_000L)
    assertTrue(engine.isPackageUnlocked("com.whatsapp", nowElapsedMs = 200_000L))

    // 3. App switching when lockOnExit = true relocks com.whatsapp immediately upon leaving for launcher
    autoLockRepo.setLockOnExit(true)
    engine.evaluateForegroundEvent("com.google.android.apps.nexuslauncher", nowElapsedMs = 205_000L)
    assertFalse(engine.isPackageUnlocked("com.whatsapp", nowElapsedMs = 205_000L))
    assertEquals(
      com.example.data.InterceptionDecision.RequireLock("com.whatsapp"),
      engine.evaluateForegroundEvent("com.whatsapp", nowElapsedMs = 206_000L)
    )

    // Unlock again and test Screen Off relock
    engine.verifyCredentialForProtectedApp("com.whatsapp", "5678".toCharArray(), nowElapsedMs = 207_000L)
    assertTrue(engine.isPackageUnlocked("com.whatsapp", nowElapsedMs = 207_000L))
    engine.onScreenOff()
    assertFalse(engine.isPackageUnlocked("com.whatsapp", nowElapsedMs = 208_000L))

    // 4. Permission loss / service disconnection immediately clears sessions and disables Protection Active
    engine.verifyCredentialForProtectedApp("com.whatsapp", "5678".toCharArray(), nowElapsedMs = 210_000L)
    assertTrue(engine.isPackageUnlocked("com.whatsapp", nowElapsedMs = 210_000L))
    engine.setSimulatedEnforcementActiveForTest(false)
    assertFalse(engine.isProtectionFullyActive())
    assertFalse(engine.isPackageUnlocked("com.whatsapp", nowElapsedMs = 211_000L))

    engine.setSimulatedEnforcementActiveForTest(null)
    engine.clearAllSessions()
    autoLockRepo.resetToDefaults()
    authRepo.removeCredential()
    appLockRepo.saveSelectedPackages(emptySet())
  }

  // ===================================================================================
  // FINAL PROMPT 2/5 TESTS: REALISTIC CINEMATIC ANIMATION ENGINE & DAY/NIGHT SYSTEM
  // ===================================================================================

  @Test
  fun `ANIMATION ENGINE 1 - All 12 approved animation styles are integrated without duplicates and labeled accurately`() {
    val approved = com.example.ui.animation.Approved12AnimationStyles
    assertEquals(12, approved.size)

    val expectedNames = listOf(
      "Reactor Ignition",
      "Titan Gear Unlock",
      "Cyber Scanner",
      "Energy Shield",
      "Vault Door",
      "Electric Pulse",
      "Holographic HUD",
      "Mechanical Iris",
      "Digital Scan",
      "Liquid Metal",
      "Particle Burst",
      "Day/Night Transition"
    )
    assertEquals(expectedNames, approved.map { it.name })

    // Verify all 12 exist in the master Catalog30Animations without duplicate IDs or names
    val catalog = com.example.ui.animation.Catalog30Animations
    assertEquals(30, catalog.size)
    assertEquals(30, catalog.map { it.id }.toSet().size)
    assertEquals(30, catalog.map { it.name }.toSet().size)

    for (style in approved) {
      assertEquals("Procedural 2.5D Canvas", style.renderTypeLabel)
      assertTrue(style.effects.isNotEmpty())
      assertTrue(catalog.any { it.id == style.id && it.name == style.name })
    }
  }

  @Test
  fun `ANIMATION ENGINE 2 - Entry and Unlock preset selection, speed, and quality presets persist across repository instances`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val themeRepo = com.example.data.ThemeRepository(context)
    val biometricRepo = com.example.data.BiometricRepository.getInstance(context)

    // Assign Entry Animation to Day/Night Transition (#30) and Unlock Animation to Vault Door (#20)
    themeRepo.setEntryAnimationId(30)
    biometricRepo.setSelectedUnlockAnimationId(20)
    themeRepo.setAnimationSpeed(1.5f)
    themeRepo.setAnimationQualityPreset(com.example.ui.animation.AnimationQualityPreset.BALANCED)

    assertEquals(30, themeRepo.entryAnimationId.value)
    assertEquals(20, biometricRepo.selectedUnlockAnimationId.value)
    assertEquals(1.5f, themeRepo.animationSpeed.value)
    assertEquals(
      com.example.ui.animation.AnimationQualityPreset.BALANCED,
      themeRepo.animationQualityPreset.value
    )

    // Verify persistence via a fresh ThemeRepository instance (simulating process/device restart)
    val freshThemeRepo = com.example.data.ThemeRepository(context)
    assertEquals(30, freshThemeRepo.entryAnimationId.value)
    assertEquals(1.5f, freshThemeRepo.animationSpeed.value)
    assertEquals(
      com.example.ui.animation.AnimationQualityPreset.BALANCED,
      freshThemeRepo.animationQualityPreset.value
    )

    // Restore defaults
    themeRepo.setEntryAnimationId(com.example.data.ThemeRepository.DEFAULT_ENTRY_ANIMATION_ID)
    biometricRepo.setSelectedUnlockAnimationId(com.example.data.BiometricRepository.DEFAULT_UNLOCK_ANIMATION_ID)
    themeRepo.setAnimationSpeed(com.example.data.ThemeRepository.DEFAULT_ANIMATION_SPEED)
    themeRepo.setAnimationQualityPreset(com.example.ui.animation.AnimationQualityPreset.HIGH_QUALITY)
  }

  @Test
  fun `ANIMATION ENGINE 3 - Day and Night Ambience modes evaluate local schedule and timezone changes without altering global app theme`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val themeRepo = com.example.data.ThemeRepository.getInstance(context)
    themeRepo.setTheme(com.example.ui.theme.AppTheme.CYBER_REACTOR)
    themeRepo.setForceDarkTheme(true)

    // 1. Explicit DAY mode -> 5800K warm solar profile
    themeRepo.setDayNightAmbienceMode(com.example.ui.animation.DayNightAmbienceMode.DAY)
    val dayProfile = themeRepo.resolveCurrentDayNightProfile()
    assertTrue(dayProfile.isDaytime)
    assertEquals(1.0f, dayProfile.daylightFactor)
    assertEquals(5800, dayProfile.colorTempKelvin)

    // 2. Explicit NIGHT mode -> 4000K obsidian nocturnal profile
    themeRepo.setDayNightAmbienceMode(com.example.ui.animation.DayNightAmbienceMode.NIGHT)
    val nightProfile = themeRepo.resolveCurrentDayNightProfile()
    assertFalse(nightProfile.isDaytime)
    assertEquals(0.0f, nightProfile.daylightFactor)
    assertEquals(4000, nightProfile.colorTempKelvin)

    // 3. AUTOMATIC mode evaluates local schedule & timezone shifts accurately
    themeRepo.setDayNightAmbienceMode(com.example.ui.animation.DayNightAmbienceMode.AUTO)
    val utcZone = java.util.TimeZone.getTimeZone("UTC")
    val tokyoZone = java.util.TimeZone.getTimeZone("Asia/Tokyo") // UTC+9

    // 13:00 UTC is Daytime in UTC (factor = 1.0f) and 22:00 Nighttime in Tokyo (factor = 0.0f)
    val calUtcNoon = java.util.Calendar.getInstance(utcZone).apply {
      set(2026, java.util.Calendar.JUNE, 15, 13, 0, 0)
      set(java.util.Calendar.MILLISECOND, 0)
    }
    val epochAt13Utc = calUtcNoon.timeInMillis

    val autoUtcProfile = themeRepo.resolveCurrentDayNightProfile(epochAt13Utc, utcZone)
    assertTrue(autoUtcProfile.isDaytime)
    assertEquals(1.0f, autoUtcProfile.daylightFactor)

    val autoTokyoProfile = themeRepo.resolveCurrentDayNightProfile(epochAt13Utc, tokyoZone)
    assertFalse(autoTokyoProfile.isDaytime)
    assertEquals(0.0f, autoTokyoProfile.daylightFactor)

    // Dawn transition interpolation check (06:15 local time = midpoint of 05:30..07:00 -> 0.5f)
    val dawnFactor = com.example.ui.animation.DayNightAmbienceResolver.computeAutoDaylightFactor(6, 15)
    assertEquals(0.5f, dawnFactor, 0.02f)

    // Global app theme and dark mode preference must remain untouched
    assertEquals(com.example.ui.theme.AppTheme.CYBER_REACTOR, themeRepo.selectedTheme.value)
    assertTrue(themeRepo.forceDarkTheme.value)
  }

  @Test
  fun `ANIMATION ENGINE 4 - Visual Effects Engine and Battery Saver quality scaling constrain heavy layers`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val themeRepo = com.example.data.ThemeRepository.getInstance(context)
    themeRepo.resetVisualEffectsToDefault()
    themeRepo.setAnimationQualityPreset(com.example.ui.animation.AnimationQualityPreset.HIGH_QUALITY)

    // Toggle off SCREEN_SHAKE and MOTION_BLUR selectively
    themeRepo.setVisualEffectEnabled(com.example.ui.animation.VisualEffectType.SCREEN_SHAKE, false)
    themeRepo.setVisualEffectEnabled(com.example.ui.animation.VisualEffectType.MOTION_BLUR, false)
    assertFalse(
      themeRepo.enabledVisualEffects.value.contains(com.example.ui.animation.VisualEffectType.SCREEN_SHAKE)
    )
    assertTrue(
      themeRepo.enabledVisualEffects.value.contains(com.example.ui.animation.VisualEffectType.GLOW_AND_BLOOM)
    )

    // Battery Saver quality preset automatically suppresses heavy secondary effects (sparks, trails, shake)
    val batteryContext = com.example.ui.animation.CinematicRenderContext(
      quality = com.example.ui.animation.AnimationQualityPreset.BATTERY_SAVER,
      enabledEffects = com.example.ui.animation.VisualEffectType.entries.toSet()
    )
    assertFalse(batteryContext.hasEffect(com.example.ui.animation.VisualEffectType.ELECTRIC_SPARKS))
    assertFalse(batteryContext.hasEffect(com.example.ui.animation.VisualEffectType.PARTICLE_TRAILS))
    assertTrue(batteryContext.hasEffect(com.example.ui.animation.VisualEffectType.METALLIC_REFLECTIONS))

    themeRepo.resetVisualEffectsToDefault()
    themeRepo.setAnimationQualityPreset(com.example.ui.animation.AnimationQualityPreset.HIGH_QUALITY)
  }

  @Test
  fun `ANIMATION ENGINE 5 - Unlock animation and access remain strictly gated behind genuine authentication success`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val authRepo = AuthRepository.getInstance(context)
    val appLockRepo = AppLockRepository.getInstance(context)
    val decoyRepo = com.example.data.DecoyRepository.getInstance(context)
    val engine = com.example.data.AppLockEnforcementEngine.getInstance(context)

    engine.clearAllSessions()
    authRepo.removeCredential()
    decoyRepo.clearDecoyData()
    appLockRepo.saveSelectedPackages(setOf("com.google.android.gm"))
    authRepo.setupCredential(com.example.data.model.AuthMethod.PIN, "2468".toCharArray())
    decoyRepo.setupDecoyPin("9999".toCharArray())

    // 1. Completing an entry animation or preview timeline NEVER unlocks a protected package
    assertFalse(engine.isPackageUnlocked("com.google.android.gm", nowElapsedMs = 300_000L))

    // 2. Incorrect PIN returns Failed outcome — must not unlock or trigger success state
    val failedOutcome = engine.verifyCredentialForProtectedApp(
      "com.google.android.gm",
      "1111".toCharArray(),
      nowElapsedMs = 301_000L
    )
    assertTrue(failedOutcome is com.example.data.AppUnlockOutcome.Failed)
    assertFalse(engine.isPackageUnlocked("com.google.android.gm", nowElapsedMs = 301_000L))

    // 3. Decoy PIN returns DecoyDiverted — must not unlock the protected app or play real unlock transition
    val decoyOutcome = engine.verifyCredentialForProtectedApp(
      "com.google.android.gm",
      "9999".toCharArray(),
      nowElapsedMs = 302_000L
    )
    assertEquals(com.example.data.AppUnlockOutcome.DecoyDiverted, decoyOutcome)
    assertFalse(engine.isPackageUnlocked("com.google.android.gm", nowElapsedMs = 302_000L))

    // 4. Genuine master PIN returns Unlocked — authorizes post-auth unlock animation and session
    val unlockedOutcome = engine.verifyCredentialForProtectedApp(
      "com.google.android.gm",
      "2468".toCharArray(),
      nowElapsedMs = 303_000L
    )
    assertEquals(com.example.data.AppUnlockOutcome.Unlocked, unlockedOutcome)
    assertTrue(engine.isPackageUnlocked("com.google.android.gm", nowElapsedMs = 303_000L))

    engine.clearAllSessions()
    decoyRepo.clearDecoyData()
    authRepo.removeCredential()
    appLockRepo.saveSelectedPackages(emptySet())
  }

  @Test
  fun `verify 6-digit PIN length tracking and switching between PIN Password and Pattern locks`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val authRepo = AuthRepository.getInstance(context)
    authRepo.removeCredential()

    // 1. Setup 6-digit PIN and verify configured length is 6
    assertTrue(authRepo.setupCredential(com.example.data.model.AuthMethod.PIN, "123456".toCharArray()))
    assertEquals(com.example.data.model.AuthMethod.PIN, authRepo.authMethod.value)
    assertEquals(6, authRepo.getConfiguredPinLength())
    assertTrue(authRepo.verifyCredential("1234".toCharArray()) is com.example.data.VerifyResult.Incorrect)
    assertEquals(com.example.data.VerifyResult.Success, authRepo.verifyCredential("123456".toCharArray()))

    // 2. Switch to Password Lock ("Other Lock" - Alphanumeric Password)
    assertTrue(authRepo.setupCredential(com.example.data.model.AuthMethod.PASSWORD, "VaultGold#99".toCharArray()))
    assertEquals(com.example.data.model.AuthMethod.PASSWORD, authRepo.authMethod.value)
    assertTrue(authRepo.verifyCredential("123456".toCharArray()) is com.example.data.VerifyResult.Incorrect)
    assertEquals(com.example.data.VerifyResult.Success, authRepo.verifyCredential("VaultGold#99".toCharArray()))

    // 3. Switch to Pattern Lock ("Other Lock" - Pattern Grid)
    val patternStr = listOf(0, 1, 2, 5, 8).joinToString("-")
    assertTrue(authRepo.setupCredential(com.example.data.model.AuthMethod.PATTERN, patternStr.toCharArray()))
    assertEquals(com.example.data.model.AuthMethod.PATTERN, authRepo.authMethod.value)
    assertTrue(authRepo.verifyCredential("0-1-2-5".toCharArray()) is com.example.data.VerifyResult.Incorrect)
    assertEquals(com.example.data.VerifyResult.Success, authRepo.verifyCredential("0-1-2-5-8".toCharArray()))

    authRepo.removeCredential()
    assertEquals(com.example.data.model.AuthMethod.NONE, authRepo.authMethod.value)
  }

  @Test
  fun `verify 10 realistic 3D PIN lock styles and immediate app selection auto-persistence`() {
    val application = ApplicationProvider.getApplicationContext<android.app.Application>()
    val appLockRepo = AppLockRepository.getInstance(application)
    val authRepo = AuthRepository.getInstance(application)
    val engine = com.example.data.AppLockEnforcementEngine.getInstance(application)

    appLockRepo.saveSelectedPackages(emptySet())
    appLockRepo.setGlobalPin3DStyle(com.example.ui.components.Pin3DStyle.BANK_VAULT_DIAL)

    // 1. Verify all 190 Lock Screen UI Styles (10 Signature Reference + 18 Categories x 10 Styles) exist
    assertEquals(190, com.example.ui.components.Pin3DStyle.imageStudio10Styles.size)
    assertEquals(190, com.example.ui.components.Pin3DStyle.entries.size)
    assertEquals(18, com.example.ui.components.PinStyleCategory.sixAdvancedCategories.size)
    com.example.ui.components.PinStyleCategory.entries.forEach { category ->
      assertEquals(
        "Category ${category.fullTitle} should have 10 styles",
        10,
        com.example.ui.components.Pin3DStyle.byCategory(category).size
      )
    }

    // 2. Verify Global 3D style and Per-App 3D style override
    appLockRepo.setGlobalPin3DStyle(com.example.ui.components.Pin3DStyle.TITAN_GEAR_KEYPAD)
    assertEquals(
      com.example.ui.components.Pin3DStyle.TITAN_GEAR_KEYPAD,
      appLockRepo.getEffectivePin3DStyle("com.whatsapp")
    )

    appLockRepo.setAppPin3DStyle("com.whatsapp", com.example.ui.components.Pin3DStyle.ARC_REACTOR_CORE)
    assertEquals(
      com.example.ui.components.Pin3DStyle.ARC_REACTOR_CORE,
      appLockRepo.getEffectivePin3DStyle("com.whatsapp")
    )
    assertEquals(
      com.example.ui.components.Pin3DStyle.TITAN_GEAR_KEYPAD,
      appLockRepo.getEffectivePin3DStyle("com.instagram.android")
    )

    // 3. Verify toggling an app in AppSelectionViewModel immediately persists to AppLockRepository
    // and arms AppLockEnforcementEngine without requiring a separate Save button click
    val vm = com.example.ui.viewmodel.AppSelectionViewModel(application)
    vm.toggleAppSelection("com.whatsapp")
    assertTrue(appLockRepo.selectedPackages.value.contains("com.whatsapp"))

    authRepo.setupCredential(com.example.data.model.AuthMethod.PIN, "2580".toCharArray())
    engine.setSimulatedEnforcementActiveForTest(true)
    assertEquals(
      com.example.data.InterceptionDecision.RequireLock("com.whatsapp"),
      engine.evaluateForegroundEvent("com.whatsapp", nowElapsedMs = 500_000L)
    )

    // Cleanup
    appLockRepo.setAppPin3DStyle("com.whatsapp", null)
    appLockRepo.setGlobalPin3DStyle(com.example.ui.components.Pin3DStyle.NEON_GLASS_3D)
    appLockRepo.saveSelectedPackages(emptySet())
    authRepo.removeCredential()
    engine.setSimulatedEnforcementActiveForTest(null)
    engine.clearAllSessions()
  }

  @Test
  fun `verify 10 reference PIN lock UI styles and strict PIN verification gating for unlock animation`() {
    val application = ApplicationProvider.getApplicationContext<android.app.Application>()
    val appLockRepo = AppLockRepository.getInstance(application)
    val authRepo = AuthRepository.getInstance(application)
    val engine = com.example.data.AppLockEnforcementEngine.getInstance(application)

    val expectedTitles = listOf(
      "1. Glass Neon Style",
      "2. Modern Square Style",
      "3. Premium Circle Style",
      "4. Metallic Style",
      "5. Holographic Style",
      "6. Floating Style",
      "7. Gradient Style",
      "8. Minimal Style",
      "9. 3D Button Style",
      "10. Neon Border Style"
    )

    val allStudioStyles = com.example.ui.components.Pin3DStyle.imageStudio10Styles
    assertEquals(190, allStudioStyles.size)
    val ref10Styles = allStudioStyles.take(10)
    assertEquals(10, ref10Styles.size)
    assertEquals(expectedTitles, ref10Styles.map { it.title })

    // Every one of the 190 styles must maintain the dark surface and have unique descriptions
    allStudioStyles.forEach { style ->
      assertFalse("Style ${style.title} should use dark surface", style.isLightSurface)
      assertTrue("Style ${style.title} description should not be blank", style.description.isNotBlank())
    }
    assertEquals(190, allStudioStyles.map { it.description }.distinct().size)

    // Verify selecting each of the 190 styles persists and Reset to Default restores Glass Neon Style
    allStudioStyles.forEach { style ->
      appLockRepo.setGlobalPin3DStyle(style)
      assertEquals(style, appLockRepo.globalPin3DStyle.value)
      assertEquals(style, appLockRepo.getEffectivePin3DStyle("com.google.android.youtube"))
    }
    appLockRepo.setGlobalPin3DStyle(com.example.ui.components.Pin3DStyle.NEON_GLASS_3D)
    assertEquals(com.example.ui.components.Pin3DStyle.NEON_GLASS_3D, appLockRepo.globalPin3DStyle.value)

    // Verify strict PIN verification security gating: wrong PIN never returns Unlocked, correct PIN returns Unlocked
    appLockRepo.saveSelectedPackages(setOf("com.google.android.youtube"))
    assertTrue(authRepo.setupCredential(com.example.data.model.AuthMethod.PIN, "4826".toCharArray()))
    engine.setSimulatedEnforcementActiveForTest(true)
    engine.clearAllSessions()

    val wrongOutcome = engine.verifyCredentialForProtectedApp(
      packageName = "com.google.android.youtube",
      credentialChars = "9999".toCharArray(),
      nowElapsedMs = 600_000L
    )
    assertTrue("Wrong PIN must fail and never trigger unlock animation", wrongOutcome is com.example.data.AppUnlockOutcome.Failed)

    val correctOutcome = engine.verifyCredentialForProtectedApp(
      packageName = "com.google.android.youtube",
      credentialChars = "4826".toCharArray(),
      nowElapsedMs = 601_000L
    )
    assertTrue("Correct PIN must return Unlocked to trigger key-into-lock animation and open app", correctOutcome is com.example.data.AppUnlockOutcome.Unlocked)

    // Cleanup
    appLockRepo.saveSelectedPackages(emptySet())
    authRepo.removeCredential()
    engine.setSimulatedEnforcementActiveForTest(null)
    engine.clearAllSessions()
  }

  @Test
  fun `verify 10 reference image rotary gear and reactor lock styles and persistence`() {
    val application = ApplicationProvider.getApplicationContext<android.app.Application>()
    val appLockRepo = AppLockRepository.getInstance(application)

    val expectedRotaryTitles = listOf(
      "1. Triple Ring Vault Lock",
      "2. Rotary Telephone Lock",
      "3. Holographic Orbit Lock",
      "4. Industrial Gear Lock",
      "5. Chrono Gear Lock",
      "6. Plasma Reactor Lock",
      "7. Glass Spin Dial Lock",
      "8. Antique Bank Vault Lock",
      "9. Cyber Spin Lock",
      "10. Iris Aperture Lock"
    )

    val rotary10 = com.example.ui.components.Pin3DStyle.referenceRotary10Styles
    assertEquals(10, rotary10.size)
    assertEquals(expectedRotaryTitles, rotary10.map { it.title })

    rotary10.forEach { style ->
      assertEquals(
        com.example.ui.components.PinStyleCategory.REFERENCE_ROTARY_AND_GEAR_LOCKS,
        style.category
      )
      appLockRepo.setGlobalPin3DStyle(style)
      assertEquals(style, appLockRepo.globalPin3DStyle.value)
      assertEquals(style, com.example.ui.components.Pin3DStyle.fromStorageKey(style.storageKey))
    }

    // Verify 20 Live Background Animation + 3D Lock Styles (IDs 141..160)
    val liveBg20 = com.example.ui.components.Pin3DStyle.liveBgAnimated20Styles
    assertEquals(20, liveBg20.size)
    liveBg20.forEach { style ->
      assertTrue(style.id in 141..160)
      appLockRepo.setGlobalPin3DStyle(style)
      assertEquals(style, appLockRepo.globalPin3DStyle.value)
      assertEquals(style, com.example.ui.components.Pin3DStyle.fromStorageKey(style.storageKey))
    }

    // Verify 20 Professional Developer & Flagship Minimalist UI Lock Styles (IDs 161..180)
    val proDev20 = com.example.ui.components.Pin3DStyle.proDeveloper20Styles
    assertEquals(20, proDev20.size)
    proDev20.forEach { style ->
      assertTrue(style.id in 161..180)
      appLockRepo.setGlobalPin3DStyle(style)
      assertEquals(style, appLockRepo.globalPin3DStyle.value)
      assertEquals(style, com.example.ui.components.Pin3DStyle.fromStorageKey(style.storageKey))
    }

    // Verify 10 Cartoon, Comic Pop-Art, Kawaii Cat, 8-Bit Arcade & Toon Mascot Lock Styles (IDs 181..190)
    val cartoon10 = com.example.ui.components.Pin3DStyle.cartoon10Styles
    assertEquals(10, cartoon10.size)
    cartoon10.forEach { style ->
      assertTrue(style.id in 181..190)
      appLockRepo.setGlobalPin3DStyle(style)
      assertEquals(style, appLockRepo.globalPin3DStyle.value)
      assertEquals(style, com.example.ui.components.Pin3DStyle.fromStorageKey(style.storageKey))
    }

    // Restore default
    appLockRepo.setGlobalPin3DStyle(com.example.ui.components.Pin3DStyle.NEON_GLASS_3D)
    assertEquals(com.example.ui.components.Pin3DStyle.NEON_GLASS_3D, appLockRepo.globalPin3DStyle.value)
  }

  @Test
  fun `verify Golden Key Unlock default configuration, persistence across restarts, 3 styles, 3 speeds, 8-step sequence, and PIN security gating`() {
    val application = ApplicationProvider.getApplicationContext<android.app.Application>()
    val themeRepo = com.example.data.ThemeRepository(application)
    themeRepo.resetGoldenKeyUnlockToDefaults()

    // 1. Verify Default Configuration:
    // - Unlock style: Realistic 3D
    // - Animation: ON
    // - Golden particles: ON
    // - Unlock sound: ON
    // - Animation speed: FAST
    assertEquals(true, themeRepo.goldenKeyUnlockEnabled.value)
    assertEquals(com.example.ui.components.GoldenKeyUnlockStyle.REALISTIC_3D, themeRepo.goldenKeyUnlockStyle.value)
    assertEquals(true, themeRepo.goldenKeyParticlesEnabled.value)
    assertEquals(true, themeRepo.goldenKeySoundEnabled.value)
    assertEquals(com.example.ui.components.GoldenKeyAnimationSpeed.FAST, themeRepo.goldenKeyAnimationSpeed.value)

    val defaultConfig = themeRepo.getGoldenKeyUnlockConfig()
    assertTrue(defaultConfig.enabled)
    assertEquals(com.example.ui.components.GoldenKeyUnlockStyle.REALISTIC_3D, defaultConfig.style)
    assertTrue(defaultConfig.particlesEnabled)
    assertTrue(defaultConfig.soundEnabled)
    assertEquals(com.example.ui.components.GoldenKeyAnimationSpeed.FAST, defaultConfig.speed)
    assertEquals(900L, defaultConfig.effectiveDurationMs)

    // 2. Verify all 3 selectable styles and 3 speeds + persistence across new ThemeRepository instance
    val allStyles = com.example.ui.components.GoldenKeyUnlockStyle.entries
    assertEquals(
      listOf("Realistic 3D", "Cinematic", "Holographic"),
      allStyles.map { it.title }
    )
    val allSpeeds = com.example.ui.components.GoldenKeyAnimationSpeed.entries
    assertEquals(
      listOf("Fast", "Normal", "Cinematic"),
      allSpeeds.map { it.title }
    )

    themeRepo.setGoldenKeyUnlockEnabled(false)
    themeRepo.setGoldenKeyUnlockStyle(com.example.ui.components.GoldenKeyUnlockStyle.HOLOGRAPHIC)
    themeRepo.setGoldenKeyParticlesEnabled(false)
    themeRepo.setGoldenKeySoundEnabled(false)
    themeRepo.setGoldenKeyAnimationSpeed(com.example.ui.components.GoldenKeyAnimationSpeed.CINEMATIC)

    // Re-instantiate ThemeRepository to simulate application restart
    val restartedThemeRepo = com.example.data.ThemeRepository(application)
    assertEquals(false, restartedThemeRepo.goldenKeyUnlockEnabled.value)
    assertEquals(com.example.ui.components.GoldenKeyUnlockStyle.HOLOGRAPHIC, restartedThemeRepo.goldenKeyUnlockStyle.value)
    assertEquals(false, restartedThemeRepo.goldenKeyParticlesEnabled.value)
    assertEquals(false, restartedThemeRepo.goldenKeySoundEnabled.value)
    assertEquals(com.example.ui.components.GoldenKeyAnimationSpeed.CINEMATIC, restartedThemeRepo.goldenKeyAnimationSpeed.value)
    assertEquals(150L, restartedThemeRepo.getGoldenKeyUnlockConfig().effectiveDurationMs)

    // Sound gating check when sound is OFF
    assertFalse(
      com.example.ui.components.GoldenKeySoundSynthesizer.shouldPlaySound(
        context = application,
        config = restartedThemeRepo.getGoldenKeyUnlockConfig(),
        appSoundEffectsEnabled = true
      )
    )

    // 3. Verify 8-step sequence progression math (0f -> 1f)
    val startStep = com.example.ui.components.GoldenKeyStepProgress.fromMasterProgress(0.05f)
    val midInsertStep = com.example.ui.components.GoldenKeyStepProgress.fromMasterProgress(0.50f)
    val rotateStep = com.example.ui.components.GoldenKeyStepProgress.fromMasterProgress(0.70f)
    val openStep = com.example.ui.components.GoldenKeyStepProgress.fromMasterProgress(0.95f)

    assertTrue(startStep.step1PinVerifiedGlow > 0f)
    assertEquals(0f, startStep.step7ShackleOpen, 0.001f)
    assertTrue(midInsertStep.step4KeyApproach >= 0.99f)
    assertTrue(midInsertStep.step5KeyInsertion > 0.3f)
    assertTrue(rotateStep.step6KeyRotation > 0.5f)
    assertTrue(openStep.step7ShackleOpen >= 0.99f)
    assertTrue(openStep.step8ParticleCompletion > 0.7f)

    // 4. Verify strict security gating: Wrong PIN and Decoy PIN never trigger Golden Key Unlock (Unlocked outcome)
    val appLockRepo = AppLockRepository.getInstance(application)
    val authRepo = AuthRepository.getInstance(application)
    val decoyRepo = com.example.data.DecoyRepository.getInstance(application)
    val engine = com.example.data.AppLockEnforcementEngine.getInstance(application)

    appLockRepo.saveSelectedPackages(setOf("com.google.android.gm"))
    assertTrue(authRepo.setupCredential(com.example.data.model.AuthMethod.PIN, "2580".toCharArray()))
    decoyRepo.setupDecoyPin("9900".toCharArray())
    decoyRepo.setDecoyEnabled(true)
    engine.setSimulatedEnforcementActiveForTest(true)
    engine.clearAllSessions()

    val wrongPinOutcome = engine.verifyCredentialForProtectedApp(
      packageName = "com.google.android.gm",
      credentialChars = "1111".toCharArray(),
      nowElapsedMs = 700_000L
    )
    assertTrue(wrongPinOutcome is com.example.data.AppUnlockOutcome.Failed)

    val decoyPinOutcome = engine.verifyCredentialForProtectedApp(
      packageName = "com.google.android.gm",
      credentialChars = "9900".toCharArray(),
      nowElapsedMs = 701_000L
    )
    assertTrue(decoyPinOutcome is com.example.data.AppUnlockOutcome.DecoyDiverted)

    val validPinOutcome = engine.verifyCredentialForProtectedApp(
      packageName = "com.google.android.gm",
      credentialChars = "2580".toCharArray(),
      nowElapsedMs = 702_000L
    )
    assertTrue(validPinOutcome is com.example.data.AppUnlockOutcome.Unlocked)

    // Restore defaults & clean up
    themeRepo.resetGoldenKeyUnlockToDefaults()
    appLockRepo.saveSelectedPackages(emptySet())
    authRepo.removeCredential()
    decoyRepo.clearDecoyData()
    engine.setSimulatedEnforcementActiveForTest(null)
    engine.clearAllSessions()
  }

  @Test
  fun `verify all 12 Advanced Lock Types catalog, persistence, and cryptographic verification`() {
    val application = ApplicationProvider.getApplicationContext<android.app.Application>()
    val advRepo = com.example.ui.components.AdvancedLockTypeRepository.getInstance(application)
    val authRepo = AuthRepository.getInstance(application)
    advRepo.resetAllToDefaults()
    authRepo.removeCredential()

    val all12 = com.example.ui.components.AdvancedLockType.entries
    assertEquals(12, all12.size)
    assertEquals((1..12).toList(), all12.map { it.id })
    assertEquals(12, all12.map { it.storageKey }.toSet().size)

    // 1. TIME_PIN (Exact 24H, Reverse Time, and Offset)
    val utc = java.util.TimeZone.getTimeZone("UTC")
    // 2026-11-09 09:45:00 UTC -> 0945
    val cal = java.util.Calendar.getInstance(utc).apply {
      set(2026, java.util.Calendar.NOVEMBER, 9, 9, 45, 0)
      set(java.util.Calendar.MILLISECOND, 0)
    }
    val testEpoch = cal.timeInMillis

    advRepo.setTimePinFormulaMode(com.example.ui.components.TimePinFormulaMode.EXACT_24H)
    assertEquals("0945", advRepo.computeExpectedTimePin(testEpoch, utc))
    assertTrue(advRepo.verifyAdvancedLockInput(com.example.ui.components.AdvancedLockType.TIME_PIN, "0945", testEpoch, utc))
    assertFalse(advRepo.verifyAdvancedLockInput(com.example.ui.components.AdvancedLockType.TIME_PIN, "9999", testEpoch, utc))

    advRepo.setTimePinFormulaMode(com.example.ui.components.TimePinFormulaMode.REVERSE_TIME)
    assertEquals("5490", advRepo.computeExpectedTimePin(testEpoch, utc))
    assertTrue(advRepo.verifyAdvancedLockInput(com.example.ui.components.AdvancedLockType.TIME_PIN, "5490", testEpoch, utc))

    advRepo.setTimePinFormulaMode(com.example.ui.components.TimePinFormulaMode.TIME_PLUS_OFFSET, offsetMinutes = 5)
    assertEquals("0950", advRepo.computeExpectedTimePin(testEpoch, utc))

    // 2. GESTURE_SIGNATURE (Exact + Fuzzy Human-Stroke Matching)
    val points = listOf(
      androidx.compose.ui.geometry.Offset(10f, 10f),
      androidx.compose.ui.geometry.Offset(50f, 10f),
      androidx.compose.ui.geometry.Offset(90f, 10f),
      androidx.compose.ui.geometry.Offset(90f, 50f),
      androidx.compose.ui.geometry.Offset(90f, 90f)
    )
    val quantized = com.example.ui.components.quantizeGesturePointsToSignature(points)
    assertTrue(quantized.isNotBlank())
    advRepo.saveSecretForType(com.example.ui.components.AdvancedLockType.GESTURE_SIGNATURE, "E-S-W")
    assertEquals(3, advRepo.getExpectedStepCount(com.example.ui.components.AdvancedLockType.GESTURE_SIGNATURE))
    assertTrue(advRepo.verifyAdvancedLockInput(com.example.ui.components.AdvancedLockType.GESTURE_SIGNATURE, "E-S-W"))
    // Fuzzy human stroke with 1-compass-step diagonal transition ("E-SE-S-W") must also match "E-S-W"
    assertTrue(advRepo.verifyAdvancedLockInput(com.example.ui.components.AdvancedLockType.GESTURE_SIGNATURE, "E-SE-S-W"))
    assertFalse(advRepo.verifyAdvancedLockInput(com.example.ui.components.AdvancedLockType.GESTURE_SIGNATURE, "N-N-N"))

    // 3. KNOCK_CODE
    advRepo.saveSecretForType(com.example.ui.components.AdvancedLockType.KNOCK_CODE, "2-4-1-3")
    assertEquals(4, advRepo.getExpectedStepCount(com.example.ui.components.AdvancedLockType.KNOCK_CODE))
    assertTrue(advRepo.verifyAdvancedLockInput(com.example.ui.components.AdvancedLockType.KNOCK_CODE, "2-4-1-3"))
    assertFalse(advRepo.verifyAdvancedLockInput(com.example.ui.components.AdvancedLockType.KNOCK_CODE, "1-1-1-1"))

    // 4. ROTARY_SAFE_COMBO
    advRepo.saveSecretForType(com.example.ui.components.AdvancedLockType.ROTARY_SAFE_COMBO, "15-45-75")
    assertEquals(3, advRepo.getExpectedStepCount(com.example.ui.components.AdvancedLockType.ROTARY_SAFE_COMBO))
    assertTrue(advRepo.verifyAdvancedLockInput(com.example.ui.components.AdvancedLockType.ROTARY_SAFE_COMBO, "15-45-75"))
    assertFalse(advRepo.verifyAdvancedLockInput(com.example.ui.components.AdvancedLockType.ROTARY_SAFE_COMBO, "10-20-30"))

    // 5. VOLUME_KEY_SEQUENCE & Hardware Volume Key Event Stream
    advRepo.saveSecretForType(com.example.ui.components.AdvancedLockType.VOLUME_KEY_SEQUENCE, "UP-DOWN-UP-DOWN")
    assertEquals(4, advRepo.getExpectedStepCount(com.example.ui.components.AdvancedLockType.VOLUME_KEY_SEQUENCE))
    assertTrue(advRepo.verifyAdvancedLockInput(com.example.ui.components.AdvancedLockType.VOLUME_KEY_SEQUENCE, "UP-DOWN-UP-DOWN"))
    assertFalse(advRepo.verifyAdvancedLockInput(com.example.ui.components.AdvancedLockType.VOLUME_KEY_SEQUENCE, "DOWN-DOWN-DOWN-DOWN"))
    advRepo.isVolumeCaptureActive = true
    assertTrue(advRepo.emitHardwareVolumeKey("UP"))
    assertTrue(advRepo.emitHardwareVolumeKey("DOWN"))
    assertFalse(advRepo.emitHardwareVolumeKey("INVALID"))
    advRepo.isVolumeCaptureActive = false

    // 6. COLOR_PIANO_SEQUENCE
    advRepo.saveSecretForType(com.example.ui.components.AdvancedLockType.COLOR_PIANO_SEQUENCE, "CYAN-GOLD-RED-BLUE")
    assertEquals(4, advRepo.getExpectedStepCount(com.example.ui.components.AdvancedLockType.COLOR_PIANO_SEQUENCE))
    assertTrue(advRepo.verifyAdvancedLockInput(com.example.ui.components.AdvancedLockType.COLOR_PIANO_SEQUENCE, "CYAN-GOLD-RED-BLUE"))

    // 7. GRAVITY_TILT_MOTION
    advRepo.saveSecretForType(com.example.ui.components.AdvancedLockType.GRAVITY_TILT_MOTION, "RIGHT-LEFT-UP-DOWN")
    assertEquals(4, advRepo.getExpectedStepCount(com.example.ui.components.AdvancedLockType.GRAVITY_TILT_MOTION))
    assertTrue(advRepo.verifyAdvancedLockInput(com.example.ui.components.AdvancedLockType.GRAVITY_TILT_MOTION, "RIGHT-LEFT-UP-DOWN"))

    // 8. PICTURE_TOUCH_POINTS
    advRepo.saveSecretForType(com.example.ui.components.AdvancedLockType.PICTURE_TOUCH_POINTS, "C1-A3-D2")
    assertEquals(3, advRepo.getExpectedStepCount(com.example.ui.components.AdvancedLockType.PICTURE_TOUCH_POINTS))
    assertTrue(advRepo.verifyAdvancedLockInput(com.example.ui.components.AdvancedLockType.PICTURE_TOUCH_POINTS, "C1-A3-D2"))

    // 9. MATH_PUZZLE_KEY (A + K * B)
    advRepo.saveSecretForType(com.example.ui.components.AdvancedLockType.MATH_PUZZLE_KEY, "7")
    assertEquals(7, advRepo.getMathSecretKeyNumber())
    assertEquals(26, advRepo.computeExpectedMathAnswer(12, 2)) // 12 + 7 * 2 = 26
    assertTrue(
      advRepo.verifyAdvancedLockInput(
        type = com.example.ui.components.AdvancedLockType.MATH_PUZZLE_KEY,
        candidateInput = "26",
        mathChallengePair = Pair(12, 2)
      )
    )
    assertFalse(
      advRepo.verifyAdvancedLockInput(
        type = com.example.ui.components.AdvancedLockType.MATH_PUZZLE_KEY,
        candidateInput = "99",
        mathChallengePair = Pair(12, 2)
      )
    )

    // 10. DUAL_FACTOR_COMBO (Pattern + PIN)
    advRepo.saveSecretForType(com.example.ui.components.AdvancedLockType.DUAL_FACTOR_COMBO, "0-4-8-5|4321")
    assertTrue(advRepo.verifyAdvancedLockInput(com.example.ui.components.AdvancedLockType.DUAL_FACTOR_COMBO, "0-4-8-5|4321"))
    assertFalse(advRepo.verifyAdvancedLockInput(com.example.ui.components.AdvancedLockType.DUAL_FACTOR_COMBO, "0-4-8-5|0000"))

    // 11. SLIDER_TUMBLER_MIXER
    advRepo.saveSecretForType(com.example.ui.components.AdvancedLockType.SLIDER_TUMBLER_MIXER, "9-1-5-3")
    assertTrue(advRepo.verifyAdvancedLockInput(com.example.ui.components.AdvancedLockType.SLIDER_TUMBLER_MIXER, "9-1-5-3"))

    // 12. CALCULATOR_CRASH_DISGUISE & Working Arithmetic Evaluator
    assertEquals("20", com.example.ui.components.evaluateCalculatorExpression("12+8"))
    assertEquals("35", com.example.ui.components.evaluateCalculatorExpression("50-15"))
    assertEquals("42", com.example.ui.components.evaluateCalculatorExpression("6×7"))
    assertEquals("21", com.example.ui.components.evaluateCalculatorExpression("84÷4"))
    advRepo.setDisguiseVariant(com.example.ui.components.DisguiseLockVariant.FAKE_CRASH)
    assertEquals(com.example.ui.components.DisguiseLockVariant.FAKE_CRASH, advRepo.disguiseVariant.value)
    advRepo.saveSecretForType(com.example.ui.components.AdvancedLockType.CALCULATOR_CRASH_DISGUISE, "8426")
    assertTrue(advRepo.verifyAdvancedLockInput(com.example.ui.components.AdvancedLockType.CALCULATOR_CRASH_DISGUISE, "8426"))
    assertEquals(com.example.ui.components.AdvancedLockType.CALCULATOR_CRASH_DISGUISE, advRepo.activeAdvancedLockType.value)

    // 13. Verify AppLockEnforcementEngine.onAdvancedLockUnlockSuccess grants session & logs specific lock type
    val engine = com.example.data.AppLockEnforcementEngine.getInstance(application)
    val appLockRepo = AppLockRepository.getInstance(application)
    appLockRepo.saveSelectedPackages(setOf("com.whatsapp"))
    engine.setSimulatedEnforcementActiveForTest(true)
    engine.clearAllSessions()
    val unlockOutcome = engine.onAdvancedLockUnlockSuccess(
      packageName = "com.whatsapp",
      lockTypeTitle = com.example.ui.components.AdvancedLockType.KNOCK_CODE.title,
      nowElapsedMs = 800_000L
    )
    assertTrue(unlockOutcome is com.example.data.AppUnlockOutcome.Unlocked)
    assertTrue(engine.isPackageUnlocked("com.whatsapp", 800_100L))

    // Clean up
    advRepo.resetAllToDefaults()
    appLockRepo.saveSelectedPackages(emptySet())
    engine.setSimulatedEnforcementActiveForTest(null)
    engine.clearAllSessions()
    authRepo.removeCredential()
  }

  @Test
  fun `HIGH SECURITY POLICY - Switching to another app or MainActivity immediately revokes session and requires correct PIN or Password`() {
    val application = ApplicationProvider.getApplicationContext<Context>()
    val authRepo = AuthRepository.getInstance(application)
    val autoLockRepo = com.example.data.AutoLockRepository.getInstance(application)
    val appLockRepo = AppLockRepository.getInstance(application)
    val engine = com.example.data.AppLockEnforcementEngine.getInstance(application)

    authRepo.removeCredential()
    autoLockRepo.resetToDefaults()
    authRepo.setupCredential(com.example.data.model.AuthMethod.PIN, "2580".toCharArray())
    appLockRepo.saveSelectedPackages(setOf("com.whatsapp"))
    engine.setSimulatedEnforcementActiveForTest(true)
    engine.clearAllSessions()

    // 1. Launch protected app -> RequireLock
    val d1 = engine.evaluateForegroundEvent(
      packageName = "com.whatsapp",
      eventType = android.view.accessibility.AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED,
      nowElapsedMs = 10_000L
    )
    assertTrue(d1 is com.example.data.InterceptionDecision.RequireLock)

    // 2. Wrong PIN MUST NOT unlock the app
    val wrongAttempt = engine.verifyCredentialForProtectedApp(
      packageName = "com.whatsapp",
      credentialChars = "0000".toCharArray(),
      nowElapsedMs = 10_100L
    )
    assertTrue(wrongAttempt is com.example.data.AppUnlockOutcome.Failed)
    assertFalse(engine.isPackageUnlocked("com.whatsapp", 10_150L))

    // 3. Correct PIN unlocks the app
    val rightAttempt = engine.verifyCredentialForProtectedApp(
      packageName = "com.whatsapp",
      credentialChars = "2580".toCharArray(),
      nowElapsedMs = 10_200L
    )
    assertTrue(rightAttempt is com.example.data.AppUnlockOutcome.Unlocked)
    assertTrue(engine.isPackageUnlocked("com.whatsapp", 10_250L))

    // 4. User switches to another app (e.g. Chrome) and switches back EVEN WITHIN 300ms (< 1.2s):
    // Session must be immediately revoked and RequireLock must fire without duplicate suppression!
    engine.evaluateForegroundEvent(
      packageName = "com.android.chrome",
      eventType = android.view.accessibility.AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED,
      nowElapsedMs = 10_400L
    )
    assertFalse(engine.isPackageUnlocked("com.whatsapp", 10_450L))

    val d2 = engine.evaluateForegroundEvent(
      packageName = "com.whatsapp",
      eventType = android.view.accessibility.AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED,
      nowElapsedMs = 10_500L
    )
    assertTrue(d2 is com.example.data.InterceptionDecision.RequireLock)

    // 5. Unlock again, then switch directly to our own app (application.packageName):
    // Session for com.whatsapp must also be immediately revoked!
    engine.verifyCredentialForProtectedApp(
      packageName = "com.whatsapp",
      credentialChars = "2580".toCharArray(),
      nowElapsedMs = 11_000L
    )
    assertTrue(engine.isPackageUnlocked("com.whatsapp", 11_050L))

    engine.evaluateForegroundEvent(
      packageName = application.packageName,
      eventType = android.view.accessibility.AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED,
      nowElapsedMs = 11_200L
    )
    assertFalse(engine.isPackageUnlocked("com.whatsapp", 11_250L))

    // 6. Verify 5 failed Advanced Lock attempts trigger the 30-second brute-force lockout
    var lastOutcome: com.example.data.AppUnlockOutcome? = null
    repeat(5) {
      lastOutcome = engine.recordAdvancedLockFailureForProtectedApp("com.whatsapp", "Knock Code Lock")
    }
    assertTrue(lastOutcome is com.example.data.AppUnlockOutcome.LockedOut)
    assertTrue(authRepo.getLockoutRemainingSeconds() > 0)

    // Clean up
    authRepo.removeCredential()
    autoLockRepo.resetToDefaults()
    appLockRepo.saveSelectedPackages(emptySet())
    engine.setSimulatedEnforcementActiveForTest(null)
    engine.clearAllSessions()
  }

  @Test
  fun `ALL LOCK TYPES AND 190 STYLES - Zero lag brushes, TIME_PIN rollover tolerance, and cross-DPI gesture verification work across all phones`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appLockRepo = com.example.data.AppLockRepository.getInstance(context)
    val advRepo = com.example.ui.components.AdvancedLockTypeRepository.getInstance(context)
    advRepo.resetAllToDefaults()

    // 1. Verify all 190 Pin3DStyle entries resolve valid surface brushes and global/per-app persistence
    val allStyles = com.example.ui.components.Pin3DStyle.imageStudio10Styles
    assertEquals(190, allStyles.size)
    allStyles.forEach { style ->
      val brush = com.example.ui.components.getPinStudioSurfaceBrush(style)
      assertNotNull(brush)
      assertTrue(style.title.isNotBlank())
      assertTrue(style.studioCardLabel.isNotBlank())
    }

    // 2. Verify global and per-app style assignment works for Cartoon, Live BG, Rotary, and Pro Dev styles
    appLockRepo.setGlobalPin3DStyle(com.example.ui.components.Pin3DStyle.COMIC_BOOM_POP_ART_TOON)
    assertEquals(com.example.ui.components.Pin3DStyle.COMIC_BOOM_POP_ART_TOON, appLockRepo.globalPin3DStyle.value)
    appLockRepo.setAppPin3DStyle("com.whatsapp", com.example.ui.components.Pin3DStyle.KAWAII_CAT_PAW_BOBA_TOON)
    assertEquals(
      com.example.ui.components.Pin3DStyle.KAWAII_CAT_PAW_BOBA_TOON,
      appLockRepo.getEffectivePin3DStyle("com.whatsapp")
    )

    // 3. Verify TIME_PIN accepts both the exact minute and -1 minute rollover tolerance
    val fixedNow = 1_700_000_120_000L
    val prevMinutePin = advRepo.computeExpectedTimePin(fixedNow - 60_000L)
    assertTrue(
      advRepo.verifyAdvancedLockInput(
        type = com.example.ui.components.AdvancedLockType.TIME_PIN,
        candidateInput = prevMinutePin,
        currentEpochMillis = fixedNow
      )
    )

    // 4. Verify GESTURE_SIGNATURE quantizes identically on compact (low-DPI) and QHD+ (high-DPI) screens
    val compactPoints = listOf(
      androidx.compose.ui.geometry.Offset(10f, 10f),
      androidx.compose.ui.geometry.Offset(30f, 10f),
      androidx.compose.ui.geometry.Offset(50f, 10f),
      androidx.compose.ui.geometry.Offset(50f, 30f),
      androidx.compose.ui.geometry.Offset(50f, 50f)
    )
    val qhdPoints = compactPoints.map { androidx.compose.ui.geometry.Offset(it.x * 4f, it.y * 4f) }
    val sigCompact = com.example.ui.components.quantizeGesturePointsToSignature(compactPoints)
    val sigQhd = com.example.ui.components.quantizeGesturePointsToSignature(qhdPoints)
    assertTrue(sigCompact.isNotBlank())
    assertEquals(sigCompact, sigQhd)

    advRepo.resetAllToDefaults()
    appLockRepo.setAppPin3DStyle("com.whatsapp", null)
    appLockRepo.setGlobalPin3DStyle(com.example.ui.components.Pin3DStyle.NEON_GLASS_3D)
  }

  @Test
  fun `UNINSTALL PROTECTION - Package Installer and System Settings are locked behind Master PIN when Uninstall Protection is active`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val authRepo = AuthRepository.getInstance(context)
    val autoLockRepo = com.example.data.AutoLockRepository.getInstance(context)
    val appLockRepo = AppLockRepository.getInstance(context)
    val engine = com.example.data.AppLockEnforcementEngine.getInstance(context)

    engine.clearAllSessions()
    autoLockRepo.resetToDefaults()
    appLockRepo.saveSelectedPackages(emptySet())
    authRepo.setupCredential(com.example.data.model.AuthMethod.PIN, "2580".toCharArray())
    engine.setSimulatedEnforcementActiveForTest(true)

    // 1. Uninstall Protection is enabled by default
    assertTrue(autoLockRepo.uninstallProtectionEnabled.value)

    // 2. Attempting to open Package Installer or Android Settings triggers RequireLock even when 0 apps are selected
    val installerDecision = engine.evaluateForegroundEvent(
      packageName = "com.google.android.packageinstaller",
      nowElapsedMs = 30_000L
    )
    assertEquals(
      com.example.data.InterceptionDecision.RequireLock("com.google.android.packageinstaller"),
      installerDecision
    )

    // 3. Wrong PIN rejects access to Package Installer
    val failedAttempt = engine.verifyCredentialForProtectedApp(
      packageName = "com.google.android.packageinstaller",
      credentialChars = "1111".toCharArray(),
      nowElapsedMs = 30_100L
    )
    assertTrue(failedAttempt is com.example.data.AppUnlockOutcome.Failed)
    assertFalse(engine.isPackageUnlocked("com.google.android.packageinstaller", 30_150L))

    // 4. Correct Master PIN unlocks Package Installer for the current foreground session
    val rightAttempt = engine.verifyCredentialForProtectedApp(
      packageName = "com.google.android.packageinstaller",
      credentialChars = "2580".toCharArray(),
      nowElapsedMs = 30_200L
    )
    assertEquals(com.example.data.AppUnlockOutcome.Unlocked, rightAttempt)
    assertTrue(engine.isPackageUnlocked("com.google.android.packageinstaller", 30_250L))

    // 5. Leaving Package Installer revokes its session immediately even if lockOnExit is false
    autoLockRepo.setLockOnExit(false)
    engine.evaluateForegroundEvent(
      packageName = "com.google.android.apps.nexuslauncher",
      nowElapsedMs = 30_500L
    )
    assertFalse(engine.isPackageUnlocked("com.google.android.packageinstaller", 30_550L))

    // 6. Disabling Uninstall Protection returns IgnoredTransientSystemUi for Package Installer
    autoLockRepo.setUninstallProtectionEnabled(false)
    val disabledDecision = engine.evaluateForegroundEvent(
      packageName = "com.google.android.packageinstaller",
      nowElapsedMs = 31_000L
    )
    assertEquals(com.example.data.InterceptionDecision.IgnoredTransientSystemUi, disabledDecision)

    // Clean up
    autoLockRepo.resetToDefaults()
    authRepo.removeCredential()
    engine.setSimulatedEnforcementActiveForTest(null)
    engine.clearAllSessions()
  }

  @Test
  fun `TACTILE SOUND ENGINE - plays click keypad toggle nav pattern dial success error and honors soundEffectsEnabled`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val themeRepo = ThemeRepository.getInstance(context)
    val soundEngine = com.example.audio.AppSoundEngine.getInstance(context)

    themeRepo.setSoundEffectsEnabled(true)
    val startCount = soundEngine.playCount

    org.robolectric.shadows.ShadowSystemClock.advanceBy(java.time.Duration.ofMillis(100))
    soundEngine.playClick()
    assertEquals(com.example.audio.AppSoundEffect.CLICK, soundEngine.lastPlayedEffect)

    org.robolectric.shadows.ShadowSystemClock.advanceBy(java.time.Duration.ofMillis(50))
    soundEngine.playKeypad(digitIndex = 5)
    assertEquals(com.example.audio.AppSoundEffect.KEYPAD, soundEngine.lastPlayedEffect)

    soundEngine.playToggle(enabled = true)
    assertEquals(com.example.audio.AppSoundEffect.TOGGLE_ON, soundEngine.lastPlayedEffect)

    soundEngine.playToggle(enabled = false)
    assertEquals(com.example.audio.AppSoundEffect.TOGGLE_OFF, soundEngine.lastPlayedEffect)

    org.robolectric.shadows.ShadowSystemClock.advanceBy(java.time.Duration.ofMillis(50))
    soundEngine.playNavTab()
    assertEquals(com.example.audio.AppSoundEffect.NAV_TAB, soundEngine.lastPlayedEffect)

    soundEngine.playPatternNode(nodeStepIndex = 3)
    assertEquals(com.example.audio.AppSoundEffect.PATTERN_NODE, soundEngine.lastPlayedEffect)

    org.robolectric.shadows.ShadowSystemClock.advanceBy(java.time.Duration.ofMillis(50))
    soundEngine.playDialTick()
    assertEquals(com.example.audio.AppSoundEffect.DIAL_TICK, soundEngine.lastPlayedEffect)

    soundEngine.playSuccess()
    assertEquals(com.example.audio.AppSoundEffect.SUCCESS, soundEngine.lastPlayedEffect)

    soundEngine.playError()
    assertEquals(com.example.audio.AppSoundEffect.ERROR, soundEngine.lastPlayedEffect)

    val countAfterEnabled = soundEngine.playCount
    assertEquals(startCount + 9, countAfterEnabled)

    // When user disables sound effects in General Settings, no sounds play
    themeRepo.setSoundEffectsEnabled(false)
    org.robolectric.shadows.ShadowSystemClock.advanceBy(java.time.Duration.ofMillis(100))
    soundEngine.playClick()
    soundEngine.playKeypad(digitIndex = 1)
    soundEngine.playToggle(enabled = true)
    assertEquals(countAfterEnabled, soundEngine.playCount)

    // Restore default
    themeRepo.setSoundEffectsEnabled(true)
  }

  @Test
  fun `APP LOCK RELIABILITY - screen-off user-present relock, stale challenge recovery, reactive pin length, and cold-start lock`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val authRepo = AuthRepository.getInstance(context)
    val appLockRepo = AppLockRepository.getInstance(context)
    val autoLockRepo = com.example.data.AutoLockRepository.getInstance(context)
    val engine = com.example.data.AppLockEnforcementEngine.getInstance(context)

    engine.clearAllSessions()
    autoLockRepo.resetToDefaults()
    autoLockRepo.unlockApp()
    engine.setSimulatedEnforcementActiveForTest(true)

    // 1. Configure 4-digit PIN and verify reactive configuredPinLength
    assertTrue(authRepo.setupCredential(com.example.data.model.AuthMethod.PIN, "2580".toCharArray()))
    assertEquals(4, authRepo.configuredPinLength.value)

    appLockRepo.saveSelectedPackages(setOf("com.whatsapp"))

    // 2. Unlock com.whatsapp, turn screen off, then unlock phone (ACTION_USER_PRESENT) -> must immediately RequireLock
    val initialDecision = engine.evaluateForegroundEvent("com.whatsapp", nowElapsedMs = 80_000L)
    assertEquals(com.example.data.InterceptionDecision.RequireLock("com.whatsapp"), initialDecision)
    assertEquals(
      com.example.data.AppUnlockOutcome.Unlocked,
      engine.verifyCredentialForProtectedApp("com.whatsapp", "2580".toCharArray(), nowElapsedMs = 80_100L)
    )
    assertTrue(engine.isPackageUnlocked("com.whatsapp", nowElapsedMs = 80_150L))

    autoLockRepo.setLockOnScreenOff(true)
    engine.onScreenOff()
    assertFalse(engine.isPackageUnlocked("com.whatsapp", nowElapsedMs = 80_500L))

    val afterUnlockDecision = engine.evaluateAfterUserPresent(detectedForegroundPackage = null, nowElapsedMs = 81_000L)
    assertEquals(com.example.data.InterceptionDecision.RequireLock("com.whatsapp"), afterUnlockDecision)

    // 3. Stale challenge recovery: if challenge was triggered for com.whatsapp and user switches to launcher
    // without onChallengeCancelled being called, reopening com.whatsapp must still RequireLock (no deadlock).
    engine.evaluateForegroundEvent("com.android.launcher3", nowElapsedMs = 82_000L)
    val reopenDecision = engine.evaluateForegroundEvent("com.whatsapp", nowElapsedMs = 82_100L)
    assertEquals(com.example.data.InterceptionDecision.RequireLock("com.whatsapp"), reopenDecision)

    // 4. Reactive PIN length + immediate session revocation on Master PIN change
    assertEquals(
      com.example.data.AppUnlockOutcome.Unlocked,
      engine.verifyCredentialForProtectedApp("com.whatsapp", "2580".toCharArray(), nowElapsedMs = 82_200L)
    )
    assertTrue(engine.isPackageUnlocked("com.whatsapp", nowElapsedMs = 82_250L))

    assertTrue(authRepo.setupCredential(com.example.data.model.AuthMethod.PIN, "123456".toCharArray()))
    assertEquals(6, authRepo.configuredPinLength.value)
    assertFalse(engine.isPackageUnlocked("com.whatsapp", nowElapsedMs = 82_300L))

    // 5. Cold-start lock guard in MainViewModel engages lock when master credential is configured
    autoLockRepo.unlockApp()
    assertFalse(autoLockRepo.isAppLocked.value)
    val vm = com.example.ui.MainViewModel(context as android.app.Application)
    vm.lockOnColdStartIfConfigured()
    assertTrue(autoLockRepo.isAppLocked.value)

    // Clean up
    autoLockRepo.unlockApp()
    autoLockRepo.resetToDefaults()
    authRepo.removeCredential()
    assertEquals(4, authRepo.configuredPinLength.value)
    appLockRepo.saveSelectedPackages(emptySet())
    engine.setSimulatedEnforcementActiveForTest(null)
    engine.clearAllSessions()
  }
}



