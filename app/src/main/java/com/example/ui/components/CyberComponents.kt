package com.example.ui.components

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.ThemeRepository
import com.example.ui.theme.LocalCyberThemeTokens
import com.example.ui.theme.TactileSoundIndicationFactory
import com.example.ui.theme.rememberAppSoundPlayer
import kotlin.math.cos
import kotlin.math.sin

/**
 * Photorealistic 3D Cosmic Silk-Wave & Stardust Nebula Background with Live Subtle Motion & 3D Parallax:
 * - Gently floats and pans the 3D cosmic silk-wave artwork in a figure-8 orbital drift
 * - Responds to subtle device tilt via hardware Accelerometer for 3D depth parallax
 * - Renders drifting luminous nebula auras and stardust light motes
 */
@Composable
fun CosmicGlassBackground(
  modifier: Modifier = Modifier,
  suppressAmbientAnimation: Boolean = false,
  content: @Composable BoxScope.() -> Unit
) {
  val context = LocalContext.current
  val tokens = LocalCyberThemeTokens.current
  val themeRepo = remember { ThemeRepository.getInstance(context) }
  val reducedMotion by themeRepo.reducedMotion.collectAsStateWithLifecycle()
  val batterySaver by themeRepo.batterySaverEnabled.collectAsStateWithLifecycle()
  val isRobolectric = remember { Build.FINGERPRINT.equals("robolectric", ignoreCase = true) }
  val isLowRamDevice = remember(context) {
    val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? android.app.ActivityManager
    am?.isLowRamDevice == true
  }

  val shouldAnimate = !reducedMotion && !batterySaver && !isRobolectric && !isLowRamDevice && !suppressAmbientAnimation

  var animTimeSec by remember { mutableFloatStateOf(0f) }
  var tiltX by remember { mutableFloatStateOf(0f) }
  var tiltY by remember { mutableFloatStateOf(0f) }

  // Continuous 60fps gentle ambient orbital wave (reads deferred to draw/graphicsLayer -> 0 recompositions)
  LaunchedEffect(shouldAnimate) {
    if (shouldAnimate) {
      val startNanos = withFrameNanos { it }
      while (true) {
        val nowNanos = withFrameNanos { it }
        animTimeSec = (nowNanos - startNanos) / 1_000_000_000f
      }
    } else {
      animTimeSec = 0f
    }
  }

  // Subtle hardware Accelerometer 3D Parallax when user moves/tilts the phone
  DisposableEffect(shouldAnimate) {
    if (!shouldAnimate) {
      tiltX = 0f
      tiltY = 0f
      onDispose { }
    } else {
      val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
      val accel = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
      val listener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent?) {
          val v = event?.values ?: return
          if (v.size >= 2) {
            // Smooth low-pass filter + deadband so background glides silkily with zero jitter
            val targetX = (-v[0] * 3.2f).coerceIn(-22f, 22f)
            val targetY = (v[1] * 2.4f).coerceIn(-18f, 18f)
            val nextX = tiltX + (targetX - tiltX) * 0.12f
            val nextY = tiltY + (targetY - tiltY) * 0.12f
            if (kotlin.math.abs(nextX - tiltX) > 0.15f) tiltX = nextX
            if (kotlin.math.abs(nextY - tiltY) > 0.15f) tiltY = nextY
          }
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
      }
      if (sensorManager != null && accel != null) {
        sensorManager.registerListener(listener, accel, SensorManager.SENSOR_DELAY_UI)
      }
      onDispose {
        sensorManager?.unregisterListener(listener)
      }
    }
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(tokens.background)
  ) {
    if (tokens.isDark) {
      Image(
        painter = painterResource(id = R.drawable.bg_cosmic_silk_3d),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier
          .fillMaxSize()
          .graphicsLayer {
            val t = animTimeSec
            val bScale = 1.12f + (sin(t * 0.35f) * 0.025f)
            scaleX = bScale
            scaleY = bScale
            translationX = (sin(t * 0.55f) * 18f) + tiltX
            translationY = (cos(t * 0.42f) * 14f) + tiltY
          }
      )

      // Drifting Cosmic Nebula Orbs & Floating Stardust Motes (State read inside DrawScope -> 0 recompositions)
      Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val t = animTimeSec
        val dX = (sin(t * 0.55f) * 18f) + tiltX
        val dY = (cos(t * 0.42f) * 14f) + tiltY

        // Floating cyan & magenta ambient light auras
        val orb1Center = Offset(
          x = w * (0.28f + 0.14f * sin(t * 0.48f)) + dX * 1.4f,
          y = h * (0.24f + 0.10f * cos(t * 0.38f)) + dY * 1.4f
        )
        val orb2Center = Offset(
          x = w * (0.74f + 0.12f * cos(t * 0.42f)) - dX * 1.2f,
          y = h * (0.68f + 0.11f * sin(t * 0.52f)) - dY * 1.2f
        )

        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(
              tokens.primary.copy(alpha = 0.16f),
              Color(0xFF00E5FF).copy(alpha = 0.06f),
              Color.Transparent
            ),
            center = orb1Center,
            radius = w * 0.52f
          ),
          radius = w * 0.52f,
          center = orb1Center
        )

        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(
              tokens.secondary.copy(alpha = 0.15f),
              Color(0xFFA855F7).copy(alpha = 0.05f),
              Color.Transparent
            ),
            center = orb2Center,
            radius = w * 0.55f
          ),
          radius = w * 0.55f,
          center = orb2Center
        )

        // 18 gently drifting stardust particles
        for (i in 0 until 18) {
          val seedX = ((i * 43 + 17) % 100) / 100f
          val seedY = ((i * 71 + 29) % 100) / 100f
          val speed = 0.35f + (i % 5) * 0.12f
          val px = (w * seedX + sin(t * speed + i) * 26f + dX * (0.8f + seedX)) % w
          val py = (h * seedY + cos(t * (speed * 0.85f) + i * 1.7f) * 22f + dY * (0.8f + seedY)) % h
          val resolvedX = if (px < 0f) px + w else px
          val resolvedY = if (py < 0f) py + h else py
          val twinkle = 0.25f + 0.35f * ((sin(t * 1.6f + i * 2.1f) + 1f) * 0.5f)
          val radius = (1.6f + (i % 3) * 1.1f).dp.toPx()

          drawCircle(
            color = if (i % 2 == 0) Color(0xFF7DD3FC).copy(alpha = twinkle)
            else Color(0xFFF5D0FE).copy(alpha = twinkle * 0.85f),
            radius = radius,
            center = Offset(resolvedX, resolvedY)
          )
        }
      }

      // Subtle center depth veil so foreground frosted glass cards and typography remain razor-sharp
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(
            Brush.verticalGradient(
              colors = listOf(
                Color(0xFF030616).copy(alpha = 0.14f),
                Color(0xFF04081E).copy(alpha = 0.22f),
                Color(0xFF030616).copy(alpha = 0.18f)
              )
            )
          )
      )
    } else {
      // Light mode: Frosted ice-pearl glass with subtle moving cosmic silk texture
      Image(
        painter = painterResource(id = R.drawable.bg_cosmic_silk_3d),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        alpha = 0.18f,
        modifier = Modifier
          .fillMaxSize()
          .graphicsLayer {
            val t = animTimeSec
            val bScale = 1.12f + (sin(t * 0.35f) * 0.025f)
            scaleX = bScale
            scaleY = bScale
            translationX = (sin(t * 0.55f) * 18f) + tiltX
            translationY = (cos(t * 0.42f) * 14f) + tiltY
          }
      )
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(
            Brush.verticalGradient(
              colors = listOf(
                tokens.background.copy(alpha = 0.86f),
                tokens.surfaceVariant.copy(alpha = 0.82f),
                tokens.background.copy(alpha = 0.88f)
              )
            )
          )
      )
    }
    content()
  }
}

/**
 * Translucent Glossy 3D Frosted-Glass Card matching Reference Images 1, 2, and 3:
 * - Translucent deep navy/indigo glass fill so the cosmic silk waves subtly glow through
 * - Top-edge white/cyan specular glass reflection highlight
 * - Glowing electric cyan -> royal blue -> neon violet/magenta border
 */
@Composable
fun CyberCard(
  modifier: Modifier = Modifier,
  shape: Shape = RoundedCornerShape(20.dp),
  borderBrush: Brush? = null,
  borderWidth: Dp = 1.3.dp,
  onClick: (() -> Unit)? = null,
  testTag: String? = null,
  content: @Composable BoxScope.() -> Unit
) {
  val tokens = LocalCyberThemeTokens.current
  val resolvedBorderBrush = borderBrush ?: Brush.linearGradient(
    colors = if (tokens.isDark) {
      listOf(
        Color(0xFF00E5FF).copy(alpha = 0.82f),
        Color(0xFF6366F1).copy(alpha = 0.65f),
        Color(0xFFEC4899).copy(alpha = 0.60f)
      )
    } else {
      listOf(
        tokens.primary.copy(alpha = 0.55f),
        tokens.secondary.copy(alpha = 0.45f),
        tokens.surfaceBorder
      )
    }
  )

  val glassBrush = if (tokens.isDark) {
    Brush.linearGradient(
      colors = listOf(
        Color(0xFF141E4A).copy(alpha = 0.68f),
        Color(0xFF0B112E).copy(alpha = 0.74f),
        Color(0xFF16133E).copy(alpha = 0.68f)
      ),
      start = Offset(0f, 0f),
      end = Offset(900f, 500f)
    )
  } else {
    Brush.verticalGradient(
      colors = listOf(
        tokens.surface.copy(alpha = 0.90f),
        tokens.surfaceVariant.copy(alpha = 0.82f)
      )
    )
  }

  val (soundEngine, view) = rememberAppSoundPlayer()
  val baseCardRipple = ripple(color = tokens.primary) as IndicationNodeFactory
  val cardIndication = remember(baseCardRipple, soundEngine, view) {
    TactileSoundIndicationFactory(
      delegate = baseCardRipple,
      soundEngine = soundEngine,
      view = view
    )
  }

  val clickableModifier = if (onClick != null) {
    Modifier.clickable(
      interactionSource = remember { MutableInteractionSource() },
      indication = cardIndication,
      onClick = onClick
    )
  } else {
    Modifier
  }

  val tagModifier = if (testTag != null) Modifier.testTag(testTag) else Modifier

  Box(
    modifier = modifier
      .then(tagModifier)
      .shadow(
        elevation = if (tokens.isDark) 10.dp else 4.dp,
        shape = shape,
        ambientColor = Color(0xFF00E5FF).copy(alpha = 0.35f),
        spotColor = Color(0xFFA855F7).copy(alpha = 0.35f)
      )
      .clip(shape)
      .background(glassBrush)
      .drawWithContent {
        drawContent()
        if (tokens.isDark) {
          // Top-left glossy glass sheen
          drawCircle(
            brush = Brush.radialGradient(
              colors = listOf(
                Color.White.copy(alpha = 0.08f),
                Color(0xFF00E5FF).copy(alpha = 0.04f),
                Color.Transparent
              ),
              center = Offset(size.width * 0.18f, 0f),
              radius = size.width * 0.65f
            ),
            radius = size.width * 0.65f,
            center = Offset(size.width * 0.18f, 0f)
          )
          // Top-edge specular glass highlight line
          drawLine(
            brush = Brush.horizontalGradient(
              colors = listOf(
                Color.Transparent,
                Color.White.copy(alpha = 0.42f),
                Color(0xFF00E5FF).copy(alpha = 0.35f),
                Color.Transparent
              )
            ),
            start = Offset(size.width * 0.08f, 1.dp.toPx()),
            end = Offset(size.width * 0.92f, 1.dp.toPx()),
            strokeWidth = 1.2.dp.toPx(),
            cap = StrokeCap.Round
          )
        }
      }
      .border(borderWidth, resolvedBorderBrush, shape)
      .then(clickableModifier),
    content = content
  )
}

@Composable
fun CyberBadge(
  text: String,
  modifier: Modifier = Modifier,
  color: Color = LocalCyberThemeTokens.current.primary,
  backgroundColor: Color = color.copy(alpha = 0.18f),
  showDot: Boolean = true
) {
  Row(
    modifier = modifier
      .clip(RoundedCornerShape(50))
      .background(backgroundColor)
      .border(1.dp, color.copy(alpha = 0.65f), RoundedCornerShape(50))
      .padding(horizontal = 11.dp, vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    if (showDot) {
      Box(
        modifier = Modifier
          .size(6.dp)
          .clip(CircleShape)
          .background(color)
      )
      Spacer(modifier = Modifier.width(6.dp))
    }
    Text(
      text = text.uppercase(),
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
      color = color
    )
  }
}

@Composable
fun CyberButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  icon: ImageVector? = null,
  testTag: String? = null,
  enabled: Boolean = true,
  outlined: Boolean = false
) {
  val tokens = LocalCyberThemeTokens.current
  val tagModifier = if (testTag != null) Modifier.testTag(testTag) else Modifier
  val pillShape = RoundedCornerShape(50)

  if (outlined) {
    Button(
      onClick = onClick,
      enabled = enabled,
      modifier = modifier
        .height(48.dp)
        .then(tagModifier),
      shape = pillShape,
      border = androidx.compose.foundation.BorderStroke(
        width = 1.3.dp,
        brush = Brush.horizontalGradient(
          listOf(Color(0xFF00E5FF), Color(0xFF6366F1), Color(0xFFEC4899))
        )
      ),
      colors = ButtonDefaults.buttonColors(
        containerColor = Color(0xFF0E1638).copy(alpha = 0.65f),
        contentColor = tokens.textPrimary,
        disabledContainerColor = Color.Transparent,
        disabledContentColor = tokens.textMuted
      ),
      elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        if (icon != null) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tokens.primary,
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
          text = text,
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
        )
      }
    }
  } else {
    val gradientBrush = Brush.horizontalGradient(
      colors = if (enabled) {
        listOf(
          Color(0xFF00E5FF),
          Color(0xFF4F46E5),
          Color(0xFFD946EF)
        )
      } else {
        listOf(tokens.surfaceVariant, tokens.surfaceVariant)
      }
    )

    Box(
      modifier = modifier
        .height(50.dp)
        .then(tagModifier)
        .shadow(
          elevation = if (enabled) 10.dp else 0.dp,
          shape = pillShape,
          ambientColor = Color(0xFF00E5FF),
          spotColor = Color(0xFFD946EF)
        )
        .clip(pillShape)
        .background(gradientBrush)
        .border(
          width = 1.2.dp,
          brush = Brush.verticalGradient(
            colors = if (enabled) {
              listOf(
                Color.White.copy(alpha = 0.65f),
                Color(0xFF00E5FF).copy(alpha = 0.35f)
              )
            } else {
              listOf(tokens.surfaceBorder, tokens.surfaceBorder)
            }
          ),
          shape = pillShape
        )
        .clickable(enabled = enabled, onClick = onClick)
        .padding(horizontal = 22.dp),
      contentAlignment = Alignment.Center
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
      ) {
        if (icon != null) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (enabled) Color.White else tokens.textMuted,
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
          text = text,
          style = MaterialTheme.typography.labelLarge.copy(
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.4.sp
          ),
          color = if (enabled) Color.White else tokens.textMuted
        )
      }
    }
  }
}

/**
 * Photorealistic 3D Glowing Shield Emblem matching Reference Images 1, 2, and 3:
 * Renders the high-res 3D shield artwork (`hero_shield_padlock_3d`, `hero_shield_green_3d`, or `hero_onboarding_3`)
 * backed by a luminous volumetric radial glow halo.
 */
@Composable
fun Glowing3DShieldEmblem(
  modifier: Modifier = Modifier,
  shieldPrimary: Color = Color(0xFF00E5FF),
  shieldSecondary: Color = Color(0xFFA855F7),
  showCheckmark: Boolean = false,
  showCrown: Boolean = false
) {
  val drawableRes = when {
    showCrown -> R.drawable.hero_onboarding_3
    showCheckmark -> R.drawable.hero_shield_green_3d
    else -> R.drawable.hero_shield_padlock_3d
  }

  Box(
    modifier = modifier,
    contentAlignment = Alignment.Center
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val cx = size.width / 2f
      val cy = size.height / 2f
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(
            shieldPrimary.copy(alpha = 0.34f),
            shieldSecondary.copy(alpha = 0.16f),
            Color.Transparent
          ),
          center = Offset(cx, cy),
          radius = size.minDimension * 0.54f
        ),
        radius = size.minDimension * 0.54f,
        center = Offset(cx, cy)
      )
    }
    Image(
      painter = painterResource(id = drawableRes),
      contentDescription = null,
      contentScale = ContentScale.Fit,
      modifier = Modifier.fillMaxSize()
    )
  }
}

@Composable
fun CyberReactorVisual(
  modifier: Modifier = Modifier,
  reducedMotion: Boolean = false
) {
  Glowing3DShieldEmblem(
    modifier = modifier,
    shieldPrimary = Color(0xFF22C55E),
    shieldSecondary = Color(0xFF059669),
    showCheckmark = true,
    showCrown = false
  )
}
