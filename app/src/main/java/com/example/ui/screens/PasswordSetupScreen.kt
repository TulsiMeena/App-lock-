package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardCapslock
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.AppLockRepository
import com.example.data.AuthRepository
import com.example.data.model.AuthMethod
import com.example.ui.components.CosmicGlassBackground
import com.example.ui.components.CyberButton
import com.example.ui.components.Pin3DStyle
import com.example.ui.components.Realistic3DPasswordVaultBox
import com.example.ui.theme.LocalCyberThemeTokens
import com.example.ui.theme.StatusAlert
import com.example.ui.theme.rememberAppSoundPlayer

/**
 * Password Lock Setup Screen redesigned to match Reference Image 2 & 3 ("Password Lock" —
 * glowing 3D cyan-blue padlock icon at top, frosted glass "Enter Password" field with eye toggle,
 * cyan-to-purple-pink gradient pill "Confirm" button, and sleek dark-glass QWERTY keyboard deck below).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasswordSetupScreen(
  onSetupSuccess: () -> Unit,
  onNavigateBack: () -> Unit
) {
  BackHandler { onNavigateBack() }
  val context = LocalContext.current
  val authRepository = remember { AuthRepository.getInstance(context) }
  val appLockRepository = remember { AppLockRepository.getInstance(context) }
  val active3DStyle by appLockRepository.globalPin3DStyle.collectAsStateWithLifecycle()
  val tokens = LocalCyberThemeTokens.current
  val (soundEngine, view) = rememberAppSoundPlayer()

  var currentStep by remember { mutableIntStateOf(0) }
  var enteredPassword by remember { mutableStateOf("") }
  var confirmedPassword by remember { mutableStateOf("") }
  var passwordVisible by remember { mutableStateOf(false) }
  var errorMessage by remember { mutableStateOf<String?>(null) }
  var isUppercase by remember { mutableStateOf(false) }
  var isNumbersMode by remember { mutableStateOf(false) }

  val cycleGlobal3DStyle = {
    val all = Pin3DStyle.entries
    val nextIdx = (all.indexOf(active3DStyle) + 1) % all.size
    appLockRepository.setGlobalPin3DStyle(all[nextIdx])
  }

  DisposableEffect(Unit) {
    onDispose {
      enteredPassword = ""
      confirmedPassword = ""
    }
  }

  fun validatePassword(pwd: String): String? {
    if (pwd.length < 6) {
      return "Password must be at least 6 characters"
    }
    val hasLetter = pwd.any { it.isLetter() }
    val hasDigit = pwd.any { it.isDigit() }
    if (!hasLetter || !hasDigit) {
      return "Password must contain both letters and numbers"
    }
    return null
  }

  val handleStepAction = {
    if (currentStep == 0) {
      val err = validatePassword(enteredPassword)
      if (err != null) {
        errorMessage = err
      } else {
        currentStep = 1
        errorMessage = null
      }
    } else {
      if (confirmedPassword == enteredPassword) {
        val chars = enteredPassword.toCharArray()
        authRepository.setupCredential(AuthMethod.PASSWORD, chars)
        onSetupSuccess()
      } else {
        errorMessage = "Passwords do not match. Please try again."
        confirmedPassword = ""
      }
    }
  }

  val activeText = if (currentStep == 0) enteredPassword else confirmedPassword
  val updateActiveText: (String) -> Unit = { newValue ->
    errorMessage = null
    if (currentStep == 0) {
      enteredPassword = newValue
    } else {
      confirmedPassword = newValue
    }
  }

  CosmicGlassBackground {
    Scaffold(
      topBar = {
        TopAppBar(
          title = {
            Text(
              text = stringResource(R.string.password_setup_title),
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
              color = tokens.textPrimary
            )
          },
          navigationIcon = {
            IconButton(
              onClick = {
                soundEngine.playClick(view)
                onNavigateBack()
              },
              modifier = Modifier.testTag("btn_back_password_setup")
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.action_back),
                tint = Color.White
              )
            }
          },
          colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            titleContentColor = tokens.textPrimary
          )
        )
      },
      containerColor = Color.Transparent
    ) { innerPadding ->
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .padding(horizontal = 16.dp)
          .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
      ) {
        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Spacer(modifier = Modifier.height(6.dp))

          // Photorealistic 3D Glowing Padlock Illustration matching Reference Image 2 & 3 "Password Lock"
          Box(
            modifier = Modifier
              .size(width = 165.dp, height = 120.dp)
              .clickable { cycleGlobal3DStyle() }
              .testTag("password_setup_3d_stage"),
            contentAlignment = Alignment.Center
          ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
              drawCircle(
                brush = Brush.radialGradient(
                  colors = listOf(
                    Color(0xFF00E5FF).copy(alpha = 0.32f),
                    Color(0xFFA855F7).copy(alpha = 0.16f),
                    Color.Transparent
                  ),
                  center = Offset(size.width / 2f, size.height / 2f),
                  radius = size.minDimension * 0.58f
                ),
                radius = size.minDimension * 0.58f,
                center = Offset(size.width / 2f, size.height / 2f)
              )
            }
            Image(
              painter = painterResource(id = R.drawable.hero_password_lock_3d),
              contentDescription = null,
              contentScale = ContentScale.Fit,
              modifier = Modifier.fillMaxSize()
            )
          }

          Text(
            text = if (currentStep == 0) {
              stringResource(R.string.password_setup_step1)
            } else {
              stringResource(R.string.password_setup_step2)
            },
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = Color.White
          )
          Text(
            text = "Min 6 alphanumeric characters (letters + numbers)",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF93C5FD)
          )

          Spacer(modifier = Modifier.height(10.dp))

          // Password input field + Confirm button (preserves all test tags)
          Realistic3DPasswordVaultBox(
            style = active3DStyle,
            enteredPassword = activeText,
            onPasswordChange = updateActiveText,
            passwordVisible = passwordVisible,
            onTogglePasswordVisibility = { passwordVisible = !passwordVisible },
            onSubmit = handleStepAction,
            isError = errorMessage != null,
            inputTestTag = "input_password_field",
            visibilityToggleTestTag = "btn_toggle_password_visibility",
            submitButtonTestTag = if (currentStep == 0) "btn_password_continue_step1" else "btn_password_save_step2",
            submitButtonLabel = "Confirm"
          )

          if (errorMessage != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = errorMessage!!,
              style = MaterialTheme.typography.bodySmall,
              color = StatusAlert,
              modifier = Modifier.testTag("password_setup_error_text")
            )
          }

          if (currentStep == 1) {
            Spacer(modifier = Modifier.height(8.dp))
            CyberButton(
              text = "Start Over",
              onClick = {
                currentStep = 0
                enteredPassword = ""
                confirmedPassword = ""
                errorMessage = null
              },
              outlined = true,
              modifier = Modifier.fillMaxWidth(),
              testTag = "btn_password_restart"
            )
          }
        }

        // Sleek Dark-Glass QWERTY Keyboard Deck matching Reference Image 2 & 3 "Password Lock"
        CosmicGlassQwertyDeck(
          isUppercase = isUppercase,
          isNumbersMode = isNumbersMode,
          onToggleUppercase = { isUppercase = !isUppercase },
          onToggleNumbersMode = { isNumbersMode = !isNumbersMode },
          onKeyPress = { ch ->
            if (activeText.length < 24) {
              updateActiveText(activeText + ch)
            }
          },
          onBackspace = {
            if (activeText.isNotEmpty()) {
              updateActiveText(activeText.dropLast(1))
            }
          },
          onConfirm = handleStepAction
        )
      }
    }
  }
}

@Composable
fun CosmicGlassQwertyDeck(
  isUppercase: Boolean,
  isNumbersMode: Boolean,
  onToggleUppercase: () -> Unit,
  onToggleNumbersMode: () -> Unit,
  onKeyPress: (String) -> Unit,
  onBackspace: () -> Unit,
  onConfirm: () -> Unit
) {
  val row1 = if (isNumbersMode) {
    listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
  } else {
    listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p")
  }
  val row2 = if (isNumbersMode) {
    listOf("@", "#", "$", "_", "&", "-", "+", "(", ")")
  } else {
    listOf("a", "s", "d", "f", "g", "h", "j", "k", "l")
  }
  val row3 = if (isNumbersMode) {
    listOf("*", "\"", "'", ":", ";", "!", "?")
  } else {
    listOf("z", "x", "c", "v", "b", "n", "m")
  }

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(bottom = 8.dp)
      .clip(RoundedCornerShape(22.dp))
      .background(
        Brush.verticalGradient(
          listOf(
            Color(0xFF10193D).copy(alpha = 0.95f),
            Color(0xFF0A1028).copy(alpha = 0.98f)
          )
        )
      )
      .border(
        1.dp,
        Brush.horizontalGradient(
          listOf(Color(0xFF00E5FF).copy(alpha = 0.45f), Color(0xFFA855F7).copy(alpha = 0.45f))
        ),
        RoundedCornerShape(22.dp)
      )
      .padding(horizontal = 6.dp, vertical = 10.dp),
    verticalArrangement = Arrangement.spacedBy(7.dp)
  ) {
    // Row 1
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
      row1.forEach { key ->
        val display = if (!isNumbersMode && isUppercase) key.uppercase() else key
        QwertyGlassKey(
          label = display,
          modifier = Modifier.weight(1f),
          onClick = { onKeyPress(display) }
        )
      }
    }

    // Row 2
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 10.dp),
      horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
      row2.forEach { key ->
        val display = if (!isNumbersMode && isUppercase) key.uppercase() else key
        QwertyGlassKey(
          label = display,
          modifier = Modifier.weight(1f),
          onClick = { onKeyPress(display) }
        )
      }
    }

    // Row 3: Shift + Z..M + Backspace
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(4.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier
          .weight(1.3f)
          .height(38.dp)
          .clip(RoundedCornerShape(8.dp))
          .background(if (isUppercase) Color(0xFF00E5FF).copy(alpha = 0.28f) else Color(0xFF182452))
          .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.45f), RoundedCornerShape(8.dp))
          .clickable { onToggleUppercase() },
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = Icons.Default.KeyboardCapslock,
          contentDescription = "Shift",
          tint = Color.White,
          modifier = Modifier.size(18.dp)
        )
      }

      row3.forEach { key ->
        val display = if (!isNumbersMode && isUppercase) key.uppercase() else key
        QwertyGlassKey(
          label = display,
          modifier = Modifier.weight(1f),
          onClick = { onKeyPress(display) }
        )
      }

      Box(
        modifier = Modifier
          .weight(1.3f)
          .height(38.dp)
          .clip(RoundedCornerShape(8.dp))
          .background(Color(0xFF182452))
          .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.45f), RoundedCornerShape(8.dp))
          .clickable { onBackspace() },
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.Backspace,
          contentDescription = "Backspace",
          tint = Color.White,
          modifier = Modifier.size(16.dp)
        )
      }
    }

    // Row 4: ?123 | , | English (Space) | . | Blue Checkmark
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(5.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier
          .weight(1.4f)
          .height(38.dp)
          .clip(RoundedCornerShape(8.dp))
          .background(Color(0xFF182452))
          .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.45f), RoundedCornerShape(8.dp))
          .clickable { onToggleNumbersMode() },
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = if (isNumbersMode) "ABC" else "?123",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
          color = Color.White
        )
      }

      QwertyGlassKey(
        label = ",",
        modifier = Modifier.weight(0.9f),
        onClick = { onKeyPress(",") }
      )

      Box(
        modifier = Modifier
          .weight(3.8f)
          .height(38.dp)
          .clip(RoundedCornerShape(8.dp))
          .background(Color(0xFF15204A))
          .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.4f), RoundedCornerShape(8.dp))
          .clickable { onKeyPress(" ") },
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = "English",
          style = MaterialTheme.typography.labelSmall,
          color = Color(0xFFCBD5E1)
        )
      }

      QwertyGlassKey(
        label = ".",
        modifier = Modifier.weight(0.9f),
        onClick = { onKeyPress(".") }
      )

      Box(
        modifier = Modifier
          .weight(1.4f)
          .height(38.dp)
          .clip(RoundedCornerShape(8.dp))
          .background(
            Brush.horizontalGradient(
              listOf(Color(0xFF00E5FF), Color(0xFF3B82F6))
            )
          )
          .border(1.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(8.dp))
          .clickable { onConfirm() },
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = Icons.Default.Check,
          contentDescription = "Submit Password",
          tint = Color.White,
          modifier = Modifier.size(18.dp)
        )
      }
    }
  }
}

@Composable
private fun QwertyGlassKey(
  label: String,
  modifier: Modifier = Modifier,
  onClick: () -> Unit
) {
  Box(
    modifier = modifier
      .height(38.dp)
      .clip(RoundedCornerShape(8.dp))
      .background(Color(0xFF15204A))
      .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.35f), RoundedCornerShape(8.dp))
      .clickable(onClick = onClick),
    contentAlignment = Alignment.Center
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium.copy(
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp
      ),
      color = Color.White
    )
  }
}
