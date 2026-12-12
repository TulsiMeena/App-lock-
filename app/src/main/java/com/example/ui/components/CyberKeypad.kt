package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalCyberThemeTokens
import com.example.ui.theme.rememberAppSoundPlayer

@Composable
fun CyberPinIndicator(
  pinLength: Int,
  maxDots: Int = 8,
  modifier: Modifier = Modifier
) {
  val tokens = LocalCyberThemeTokens.current
  Row(
    modifier = modifier,
    horizontalArrangement = Arrangement.spacedBy(14.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    val displayDots = maxDots.coerceIn(4, 8)
    for (i in 0 until displayDots) {
      val isFilled = i < pinLength
      Box(
        modifier = Modifier
          .size(14.dp)
          .clip(CircleShape)
          .background(if (isFilled) tokens.primary else tokens.surfaceVariant)
          .border(
            width = 1.dp,
            color = if (isFilled) tokens.primary else tokens.surfaceBorder,
            shape = CircleShape
          )
      )
    }
  }
}

@Composable
fun CyberNumericKeypad(
  onDigitPress: (Char) -> Unit,
  onBackspace: () -> Unit,
  onClear: () -> Unit,
  modifier: Modifier = Modifier
) {
  val tokens = LocalCyberThemeTokens.current

  val rows = listOf(
    listOf("1", "2", "3"),
    listOf("4", "5", "6"),
    listOf("7", "8", "9"),
    listOf("C", "0", "DEL")
  )

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(14.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    for (row in rows) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
      ) {
        for (key in row) {
          when (key) {
            "DEL" -> {
              KeypadSpecialButton(
                testTag = "keypad_del",
                onClick = onBackspace
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.Backspace,
                  contentDescription = "Delete",
                  tint = tokens.primary,
                  modifier = Modifier.size(22.dp)
                )
              }
            }
            "C" -> {
              KeypadSpecialButton(
                testTag = "keypad_clear",
                onClick = onClear
              ) {
                Icon(
                  imageVector = Icons.Default.Clear,
                  contentDescription = "Clear",
                  tint = tokens.textMuted,
                  modifier = Modifier.size(20.dp)
                )
              }
            }
            else -> {
              KeypadDigitButton(
                digit = key[0],
                onClick = { onDigitPress(key[0]) }
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun KeypadDigitButton(
  digit: Char,
  onClick: () -> Unit
) {
  val tokens = LocalCyberThemeTokens.current
  val (soundEngine, view) = rememberAppSoundPlayer()
  Box(
    modifier = Modifier
      .size(68.dp)
      .clip(CircleShape)
      .background(tokens.surfaceVariant)
      .border(1.dp, tokens.surfaceBorder, CircleShape)
      .clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = ripple(color = tokens.primary, bounded = true),
        onClick = {
          soundEngine.playKeypad(view, digit.digitToIntOrNull() ?: 0)
          onClick()
        }
      )
      .testTag("keypad_$digit"),
    contentAlignment = Alignment.Center
  ) {
    Text(
      text = digit.toString(),
      style = MaterialTheme.typography.titleLarge.copy(fontSize = 24.sp),
      color = tokens.textPrimary
    )
  }
}

@Composable
private fun KeypadSpecialButton(
  testTag: String,
  onClick: () -> Unit,
  content: @Composable () -> Unit
) {
  val tokens = LocalCyberThemeTokens.current
  val (soundEngine, view) = rememberAppSoundPlayer()
  Box(
    modifier = Modifier
      .size(68.dp)
      .clip(CircleShape)
      .background(tokens.surface)
      .border(1.dp, tokens.surfaceBorder, CircleShape)
      .clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = ripple(color = tokens.primary, bounded = true),
        onClick = {
          soundEngine.playClick(view)
          onClick()
        }
      )
      .testTag(testTag),
    contentAlignment = Alignment.Center
  ) {
    content()
  }
}
