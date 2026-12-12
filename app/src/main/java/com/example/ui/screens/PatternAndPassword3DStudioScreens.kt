package com.example.ui.screens

import androidx.compose.runtime.Composable
import com.example.data.model.AuthMethod

/**
 * Delegates directly to the unified, clean, normal-yet-premium [Pin3DStyleStudioScreen]
 * with [AuthMethod.PATTERN] pre-selected so PIN, Pattern, and Password 3D styles share
 * one seamless clutter-free screen.
 */
@Composable
fun Pattern3DStyleStudioScreen(
  onNavigateBack: () -> Unit,
  onNavigateToAppSelection: () -> Unit = {},
  onNavigateToPatternSetup: () -> Unit = {},
  onNavigateToPinStudio: () -> Unit = {},
  onNavigateToPasswordStudio: () -> Unit = {},
  reducedMotion: Boolean = false
) {
  Pin3DStyleStudioScreen(
    onNavigateBack = onNavigateBack,
    onNavigateToAppSelection = onNavigateToAppSelection,
    onNavigateToPinSetup = onNavigateToPatternSetup,
    onNavigateToPatternStudio = {},
    onNavigateToPasswordStudio = onNavigateToPasswordStudio,
    initialLockMode = AuthMethod.PATTERN,
    reducedMotion = reducedMotion
  )
}

/**
 * Delegates directly to the unified, clean, normal-yet-premium [Pin3DStyleStudioScreen]
 * with [AuthMethod.PASSWORD] pre-selected so PIN, Pattern, and Password 3D styles share
 * one seamless clutter-free screen.
 */
@Composable
fun Password3DStyleStudioScreen(
  onNavigateBack: () -> Unit,
  onNavigateToAppSelection: () -> Unit = {},
  onNavigateToPasswordSetup: () -> Unit = {},
  onNavigateToPinStudio: () -> Unit = {},
  onNavigateToPatternStudio: () -> Unit = {},
  reducedMotion: Boolean = false
) {
  Pin3DStyleStudioScreen(
    onNavigateBack = onNavigateBack,
    onNavigateToAppSelection = onNavigateToAppSelection,
    onNavigateToPinSetup = onNavigateToPasswordSetup,
    onNavigateToPatternStudio = onNavigateToPatternStudio,
    onNavigateToPasswordStudio = {},
    initialLockMode = AuthMethod.PASSWORD,
    reducedMotion = reducedMotion
  )
}
