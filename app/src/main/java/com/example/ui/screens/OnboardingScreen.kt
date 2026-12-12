package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Password
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.R
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BiometricHardwareStatus
import com.example.data.BiometricRepository
import com.example.ui.components.CosmicGlassBackground
import com.example.ui.components.CyberBadge
import com.example.ui.components.CyberCard
import com.example.ui.components.Glowing3DShieldEmblem
import com.example.ui.theme.LocalCyberThemeTokens

@Composable
fun OnboardingScreen(
  onSkip: () -> Unit,
  onGetStarted: () -> Unit,
  reducedMotion: Boolean = false,
  initialStep: Int = 0
) {
  val tokens = LocalCyberThemeTokens.current
  val context = LocalContext.current
  val biometricHardwareStatus = remember {
    BiometricRepository.getInstance(context).getHardwareStatus()
  }

  var currentStep by rememberSaveable { mutableIntStateOf(initialStep.coerceIn(0, 2)) }

  BackHandler(enabled = currentStep > 0) {
    currentStep = (currentStep - 1).coerceAtLeast(0)
  }

  CosmicGlassBackground {
    Scaffold(
      containerColor = Color.Transparent,
      topBar = {
        OnboardingTopHeader(
          currentStep = currentStep,
          onSkip = onSkip
        )
      },
      bottomBar = {
        OnboardingBottomBar(
          currentStep = currentStep,
          onBack = {
            if (currentStep > 0) {
              currentStep -= 1
            }
          },
          onNext = {
            if (currentStep < 2) {
              currentStep += 1
            }
          },
          onGetStarted = onGetStarted
        )
      }
    ) { innerPadding ->
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
        contentAlignment = Alignment.TopCenter
      ) {
        Column(
          modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 560.dp)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 10.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.SpaceBetween
        ) {
          when (currentStep) {
            0 -> WelcomeStepContent()
            1 -> ProtectAppsStepContent(biometricHardwareStatus = biometricHardwareStatus)
            else -> GetStartedStepContent(
              onOpenSystemSettings = {
                try {
                  val intent = Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", context.packageName, null)
                  ).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                  }
                  context.startActivity(intent)
                } catch (_: Exception) {
                }
              }
            )
          }
        }
      }
    }
  }
}

@Composable
private fun OnboardingTopHeader(
  currentStep: Int,
  onSkip: () -> Unit
) {
  val tokens = LocalCyberThemeTokens.current

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .statusBarsPadding()
      .padding(horizontal = 20.dp, vertical = 10.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.testTag("onboarding_brand_header")
    ) {
      Box(
        modifier = Modifier
          .size(32.dp)
          .clip(RoundedCornerShape(8.dp))
          .border(1.dp, Color(0xFFD4AF5A).copy(alpha = 0.75f), RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center
      ) {
        Image(
          painter = painterResource(id = R.drawable.ic_launcher_art),
          contentDescription = stringResource(R.string.app_name),
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize()
        )
      }
      Spacer(modifier = Modifier.width(10.dp))
      Text(
        text = buildAnnotatedString {
          withStyle(SpanStyle(color = tokens.textPrimary, fontWeight = FontWeight.Bold)) {
            append("Lock")
          }
          withStyle(
            SpanStyle(
              brush = Brush.horizontalGradient(
                listOf(Color(0xFFF6E3B4), Color(0xFFD4AF5A))
              ),
              fontWeight = FontWeight.ExtraBold
            )
          ) {
            append("ora")
          }
        },
        style = MaterialTheme.typography.titleMedium
      )
    }

    if (currentStep < 2) {
      TextButton(
        onClick = onSkip,
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .testTag("btn_onboarding_skip")
      ) {
        Text(
          text = "Skip",
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
          color = tokens.textSecondary
        )
      }
    } else {
      CyberBadge(
        text = "STEP 3 OF 3",
        color = tokens.primary,
        showDot = false
      )
    }
  }
}

@Composable
private fun OnboardingBottomBar(
  currentStep: Int,
  onBack: () -> Unit,
  onNext: () -> Unit,
  onGetStarted: () -> Unit
) {
  val tokens = LocalCyberThemeTokens.current
  val pillGradient = Brush.horizontalGradient(
    colors = listOf(
      Color(0xFF00E5FF),
      Color(0xFF6366F1),
      Color(0xFFD946EF)
    )
  )

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .navigationBarsPadding()
      .padding(horizontal = 24.dp, vertical = 16.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    OnboardingStepIndicator(
      currentStep = currentStep,
      totalSteps = 3
    )

    Spacer(modifier = Modifier.height(18.dp))

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 560.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
      verticalAlignment = Alignment.CenterVertically
    ) {
      if (currentStep > 0) {
        Box(
          modifier = Modifier
            .height(50.dp)
            .weight(0.9f)
            .clip(RoundedCornerShape(50))
            .background(tokens.surfaceVariant.copy(alpha = 0.7f))
            .border(1.dp, tokens.surfaceBorder, RoundedCornerShape(50))
            .clickable(onClick = onBack)
            .testTag("btn_onboarding_back"),
          contentAlignment = Alignment.Center
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
              tint = tokens.primary
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Back",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
              color = tokens.textPrimary
            )
          }
        }
      }

      if (currentStep < 2) {
        Box(
          modifier = Modifier
            .height(52.dp)
            .weight(1.4f)
            .clip(RoundedCornerShape(50))
            .background(pillGradient)
            .border(1.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(50))
            .clickable(onClick = onNext)
            .testTag("btn_onboarding_next"),
          contentAlignment = Alignment.Center
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = "Next",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = Color.White
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowForward,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(18.dp)
            )
          }
        }
      } else {
        Box(
          modifier = Modifier
            .height(52.dp)
            .weight(1.5f)
            .clip(RoundedCornerShape(50))
            .background(pillGradient)
            .border(1.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(50))
            .clickable(onClick = onGetStarted)
            .testTag("btn_onboarding_get_started"),
          contentAlignment = Alignment.Center
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = "Get Started",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = Color.White
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
              imageVector = Icons.Default.RocketLaunch,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(18.dp)
            )
          }
        }
      }
    }
  }
}

@Composable
private fun OnboardingStepIndicator(
  currentStep: Int,
  totalSteps: Int = 3
) {
  Row(
    modifier = Modifier
      .testTag("onboarding_step_indicator")
      .semantics {
        contentDescription = "Step ${currentStep + 1} of $totalSteps"
      },
    horizontalArrangement = Arrangement.spacedBy(10.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    for (index in 0 until totalSteps) {
      val isActive = index == currentStep
      Box(
        modifier = Modifier
          .size(if (isActive) 10.dp else 8.dp)
          .clip(CircleShape)
          .background(
            if (isActive) Color.White else Color(0xFF6366F1).copy(alpha = 0.45f)
          )
          .testTag("step_dot_${index + 1}_${if (isActive) "active" else "inactive"}")
      )
    }
  }
}

// ============================================================================
// SCREEN 1: WELCOME (Reference Image 1 - Left Onboarding Phone)
// ============================================================================

@Composable
private fun WelcomeStepContent() {
  val tokens = LocalCyberThemeTokens.current

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("onboarding_screen_1"),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Spacer(modifier = Modifier.height(10.dp))

    // Photorealistic 3D Shield with Padlock + Floating 3D App Icons (Reference Image 1 Page 1)
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(220.dp),
      contentAlignment = Alignment.Center
    ) {
      Image(
        painter = painterResource(id = R.drawable.hero_onboarding_1),
        contentDescription = "3D security shield with padlock illustration",
        contentScale = ContentScale.Fit,
        modifier = Modifier
          .size(width = 280.dp, height = 215.dp)
          .semantics { contentDescription = "3D security shield with padlock illustration" }
      )
    }

    Spacer(modifier = Modifier.height(18.dp))

    // Primary brand title: "Lockora"
    Text(
      text = buildAnnotatedString {
        withStyle(
          SpanStyle(
            color = tokens.textPrimary,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 36.sp
          )
        ) {
          append("Lock")
        }
        withStyle(
          SpanStyle(
            brush = Brush.horizontalGradient(
              colors = listOf(Color(0xFFF6E3B4), Color(0xFFD4AF5A), Color(0xFFE2C16B))
            ),
            fontWeight = FontWeight.ExtraBold,
            fontSize = 36.sp
          )
        ) {
          append("ora")
        }
      },
      textAlign = TextAlign.Center,
      modifier = Modifier.testTag("onboarding_headline_1")
    )

    Spacer(modifier = Modifier.height(12.dp))

    Text(
      text = "Protect Your Privacy\nLock Your Apps Securely",
      style = MaterialTheme.typography.bodyLarge.copy(
        lineHeight = 24.sp
      ),
      color = tokens.textSecondary,
      textAlign = TextAlign.Center,
      modifier = Modifier
        .padding(horizontal = 8.dp)
        .testTag("onboarding_description_1")
    )

    Spacer(modifier = Modifier.height(22.dp))

    // Local privacy architecture card
    CyberCard(modifier = Modifier.fillMaxWidth()) {
      Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        FeatureHighlightRow(
          icon = Icons.Default.Lock,
          title = "Cryptographic Local Credentials",
          subtitle = "Salted PBKDF2-HMAC-SHA256 verification stored strictly on-device."
        )
        FeatureHighlightRow(
          icon = Icons.Default.Shield,
          title = "Zero Silent Data Collection",
          subtitle = "No cloud uploads, hidden telemetry, or automatic background permissions."
        )
      }
    }
  }
}

@Composable
private fun FloatingMiniAppBubble(
  icon: ImageVector,
  color: Color,
  modifier: Modifier = Modifier
) {
  Box(
    modifier = modifier
      .size(38.dp)
      .clip(RoundedCornerShape(12.dp))
      .background(color.copy(alpha = 0.25f))
      .border(1.2.dp, color.copy(alpha = 0.75f), RoundedCornerShape(12.dp)),
    contentAlignment = Alignment.Center
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = Color.White,
      modifier = Modifier.size(18.dp)
    )
  }
}

// ============================================================================
// SCREEN 2: HOW IT WORKS? (Reference Image 1 - Center Onboarding Phone)
// ============================================================================

@Composable
private fun ProtectAppsStepContent(
  biometricHardwareStatus: BiometricHardwareStatus
) {
  val tokens = LocalCyberThemeTokens.current

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("onboarding_screen_2"),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Spacer(modifier = Modifier.height(6.dp))

    // Photorealistic 3D Smartphone + Shield + Gear + Checkmark Illustration (Reference Image 1 Page 2)
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(210.dp),
      contentAlignment = Alignment.Center
    ) {
      HowItWorksPhoneShieldIllustration(
        modifier = Modifier
          .size(width = 280.dp, height = 205.dp)
          .semantics { contentDescription = "Smartphone and protected app icons illustration" }
      )
    }

    Spacer(modifier = Modifier.height(12.dp))

    Text(
      text = "How It Works?",
      style = MaterialTheme.typography.headlineMedium.copy(
        fontWeight = FontWeight.ExtraBold
      ),
      color = tokens.textPrimary,
      textAlign = TextAlign.Center,
      modifier = Modifier.testTag("onboarding_headline_2")
    )

    Spacer(modifier = Modifier.height(8.dp))

    Text(
      text = "Select Apps, Choose Lock Type\nand Enjoy Security",
      style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 22.sp),
      color = tokens.textSecondary,
      textAlign = TextAlign.Center,
      modifier = Modifier
        .padding(horizontal = 8.dp)
        .testTag("onboarding_description_2")
    )

    Spacer(modifier = Modifier.height(18.dp))

    // 3-Step Visual Flow from Reference Image 1 Page 2:
    // 1 Select Apps -> 2 Choose Lock -> 3 Done!
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceEvenly,
      verticalAlignment = Alignment.CenterVertically
    ) {
      StepCircleBadge(
        stepNumber = "1",
        label = "Select\nApps",
        icon = Icons.Default.Apps,
        accentColor = Color(0xFF38BDF8)
      )
      Icon(
        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
        contentDescription = null,
        tint = tokens.textSecondary,
        modifier = Modifier.size(18.dp)
      )
      StepCircleBadge(
        stepNumber = "2",
        label = "Choose\nLock",
        icon = Icons.Default.Lock,
        accentColor = Color(0xFF6366F1)
      )
      Icon(
        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
        contentDescription = null,
        tint = tokens.textSecondary,
        modifier = Modifier.size(18.dp)
      )
      StepCircleBadge(
        stepNumber = "3",
        label = "Done!",
        icon = Icons.Default.Check,
        accentColor = Color(0xFF00E5FF)
      )
    }

    Spacer(modifier = Modifier.height(16.dp))

    // Supported Lock Types Grid (preserves onboarding_auth_methods_grid)
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .testTag("onboarding_auth_methods_grid"),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        AuthMethodIntroCard(
          icon = Icons.Default.Dialpad,
          title = "PIN Lock",
          subtitle = "10 Stunning 3D Styles",
          badge = "MASTER",
          modifier = Modifier.weight(1f)
        )
        AuthMethodIntroCard(
          icon = Icons.Default.GridOn,
          title = "Pattern Lock",
          subtitle = "Beautiful 3×3 Patterns",
          badge = "MASTER",
          modifier = Modifier.weight(1f)
        )
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        AuthMethodIntroCard(
          icon = Icons.Default.Password,
          title = "Password Lock",
          subtitle = "Secure & Stylish Key",
          badge = "MASTER",
          modifier = Modifier.weight(1f)
        )
        AuthMethodIntroCard(
          icon = Icons.Default.Fingerprint,
          title = "Biometric",
          subtitle = if (biometricHardwareStatus == BiometricHardwareStatus.AVAILABLE) {
            "Fingerprint & Face ready"
          } else {
            "Hardware-backed unlock"
          },
          badge = biometricHardwareStatus.badgeLabel,
          modifier = Modifier.weight(1f)
        )
      }
    }
  }
}

@Composable
private fun StepCircleBadge(
  stepNumber: String,
  label: String,
  icon: ImageVector,
  accentColor: Color
) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Box(
      modifier = Modifier
        .size(54.dp)
        .clip(CircleShape)
        .background(
          Brush.radialGradient(
            colors = listOf(
              accentColor.copy(alpha = 0.32f),
              Color(0xFF101736)
            )
          )
        )
        .border(1.5.dp, accentColor, CircleShape),
      contentAlignment = Alignment.Center
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = Color.White,
        modifier = Modifier.size(24.dp)
      )
    }
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = stepNumber,
      style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
      color = accentColor
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = Color.White,
      textAlign = TextAlign.Center
    )
  }
}

// ============================================================================
// SCREEN 3: STAY PROTECTED! (Reference Image 1 - Right Onboarding Phone)
// ============================================================================

@Composable
private fun GetStartedStepContent(
  onOpenSystemSettings: () -> Unit
) {
  val tokens = LocalCyberThemeTokens.current

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("onboarding_screen_3"),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Spacer(modifier = Modifier.height(6.dp))

    // 3D Glowing Shield with Golden Crown on top & Checkmark inside (Reference Image 1 Page 3)
    Glowing3DShieldEmblem(
      modifier = Modifier
        .size(width = 265.dp, height = 200.dp)
        .semantics { contentDescription = "Crowned security shield with checkmark illustration" },
      shieldPrimary = Color(0xFF00E5FF),
      shieldSecondary = Color(0xFF6366F1),
      showCheckmark = true,
      showCrown = true
    )

    Spacer(modifier = Modifier.height(14.dp))

    Text(
      text = "Stay Protected!",
      style = MaterialTheme.typography.headlineMedium.copy(
        fontWeight = FontWeight.ExtraBold
      ),
      color = tokens.textPrimary,
      textAlign = TextAlign.Center,
      modifier = Modifier.testTag("onboarding_headline_3")
    )

    Spacer(modifier = Modifier.height(8.dp))

    Text(
      text = "Advanced Security Features\nfor Your Peace of Mind",
      style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 22.sp),
      color = tokens.textSecondary,
      textAlign = TextAlign.Center,
      modifier = Modifier
        .padding(horizontal = 8.dp)
        .testTag("onboarding_description_3")
    )

    Spacer(modifier = Modifier.height(18.dp))

    // 3 Green Checkmark Feature Rows from Reference Image 1 Page 3
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      GreenCheckFeatureRow("Multiple Lock Types")
      GreenCheckFeatureRow("Customizable Styles")
      GreenCheckFeatureRow("Smart Security")
    }

    Spacer(modifier = Modifier.height(18.dp))

    // Permission control card preserved for transparency & tests
    CyberCard(
      modifier = Modifier
        .fillMaxWidth()
        .testTag("onboarding_permission_control_card")
    ) {
      Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Default.VerifiedUser,
            contentDescription = null,
            tint = tokens.primary,
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "User-Controlled Permissions",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = tokens.textPrimary
          )
        }

        Text(
          text = "You control every permission grant. App protection is activated once you configure your lock method and required system permissions.",
          style = MaterialTheme.typography.bodySmall,
          color = tokens.textSecondary
        )

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(tokens.surfaceVariant)
            .border(1.dp, tokens.surfaceBorder, RoundedCornerShape(10.dp))
            .clickable(onClick = onOpenSystemSettings)
            .minimumInteractiveComponentSize()
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("btn_onboarding_inspect_permissions"),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.Settings,
              contentDescription = null,
              tint = tokens.primary,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Inspect Android App Settings (Optional)",
              style = MaterialTheme.typography.labelMedium,
              color = tokens.textPrimary
            )
          }
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            tint = tokens.primary,
            modifier = Modifier.size(16.dp)
          )
        }
      }
    }
  }
}

@Composable
private fun GreenCheckFeatureRow(text: String) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    modifier = Modifier.fillMaxWidth()
  ) {
    Icon(
      imageVector = Icons.Default.CheckCircle,
      contentDescription = null,
      tint = Color(0xFF22C55E),
      modifier = Modifier.size(22.dp)
    )
    Spacer(modifier = Modifier.width(12.dp))
    Text(
      text = text,
      style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
      color = Color.White
    )
  }
}

@Composable
private fun FeatureHighlightRow(
  icon: ImageVector,
  title: String,
  subtitle: String
) {
  val tokens = LocalCyberThemeTokens.current

  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Box(
      modifier = Modifier
        .size(36.dp)
        .clip(CircleShape)
        .background(tokens.primary.copy(alpha = 0.16f))
        .border(1.dp, tokens.primary.copy(alpha = 0.5f), CircleShape),
      contentAlignment = Alignment.Center
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = tokens.primary,
        modifier = Modifier.size(18.dp)
      )
    }
    Spacer(modifier = Modifier.width(12.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
        color = tokens.textPrimary
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = tokens.textSecondary
      )
    }
  }
}

@Composable
private fun AuthMethodIntroCard(
  icon: ImageVector,
  title: String,
  subtitle: String,
  badge: String,
  modifier: Modifier = Modifier
) {
  val tokens = LocalCyberThemeTokens.current

  CyberCard(modifier = modifier) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
          modifier = Modifier
            .size(30.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(tokens.primary.copy(alpha = 0.16f))
            .border(1.dp, tokens.primary.copy(alpha = 0.5f), RoundedCornerShape(8.dp)),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tokens.primary,
            modifier = Modifier.size(16.dp)
          )
        }
        Text(
          text = badge,
          style = MaterialTheme.typography.labelSmall.copy(
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold
          ),
          color = tokens.primary
        )
      }
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        color = tokens.textPrimary
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = tokens.textSecondary
      )
    }
  }
}

@Composable
private fun HowItWorksPhoneShieldIllustration(
  modifier: Modifier = Modifier
) {
  Box(
    modifier = modifier,
    contentAlignment = Alignment.Center
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(
            Color(0xFF00E5FF).copy(alpha = 0.28f),
            Color(0xFFA855F7).copy(alpha = 0.16f),
            Color.Transparent
          )
        ),
        radius = size.minDimension * 0.52f,
        center = Offset(size.width / 2f, size.height / 2f)
      )
    }
    Image(
      painter = painterResource(id = R.drawable.hero_onboarding_2),
      contentDescription = null,
      contentScale = ContentScale.Fit,
      modifier = Modifier.fillMaxSize()
    )
  }
}
