package com.example.ui.theme

import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.LocalIndication
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import com.example.audio.AppSoundEngine

@Composable
fun AdvancedAppLockTheme(
  theme: AppTheme = AppTheme.CYBER_REACTOR,
  forceDark: Boolean = true,
  content: @Composable () -> Unit
) {
  val isDark = forceDark
  val cyberTokens = theme.toCyberTokens(darkTheme = isDark)
  val colorScheme = theme.toM3ColorScheme(darkTheme = isDark)
  val context = LocalContext.current
  val view = LocalView.current
  val soundEngine = remember(context) { AppSoundEngine.getInstance(context) }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography
  ) {
    val baseIndication = ripple() as IndicationNodeFactory
    val tactileIndication = remember(baseIndication, soundEngine, view) {
      TactileSoundIndicationFactory(
        delegate = baseIndication,
        soundEngine = soundEngine,
        view = view
      )
    }

    CompositionLocalProvider(
      LocalCyberThemeTokens provides cyberTokens,
      LocalAppSoundEngine provides soundEngine,
      LocalIndication provides tactileIndication,
      content = content
    )
  }
}
