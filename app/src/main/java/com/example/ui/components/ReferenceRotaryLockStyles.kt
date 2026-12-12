package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.StatusAlert
import com.example.ui.theme.StatusArmed
import com.example.ui.theme.rememberAppSoundPlayer
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Returns true if the style belongs to the 10 Reference-Image Rotary, Gear & Reactor Lock Styles (IDs 131..140).
 */
fun Pin3DStyle.isReferenceRotary10Style(): Boolean =
  this.category == PinStyleCategory.REFERENCE_ROTARY_AND_GEAR_LOCKS

/**
 * Draws the bespoke full-screen background for each of the 10 Reference-Image Rotary & Gear Lock Styles,
 * closely matching the 10 panels in the reference image.
 */
fun DrawScope.drawReferenceRotaryBackground(style: Pin3DStyle) {
  val w = size.width
  val h = size.height
  val primary = Color(style.accentColorHex)
  val secondary = Color(style.secondaryAccentHex)

  when (style) {
    // 1. Triple Ring Vault Lock: Dark brushed gunmetal steel curved armor plates + warm gold rim glow
    Pin3DStyle.TRIPLE_RING_VAULT_LOCK_REF -> {
      for (i in 0..70) {
        val y = (h / 70f) * i
        drawLine(
          color = if (i % 2 == 0) Color.White.copy(alpha = 0.03f) else Color.Black.copy(alpha = 0.18f),
          start = Offset(0f, y),
          end = Offset(w, y),
          strokeWidth = 1.5.dp.toPx()
        )
      }
      // Curved metallic armor seams in upper & lower corners
      drawArc(
        color = Color(0xFF475569).copy(alpha = 0.35f),
        startAngle = 190f,
        sweepAngle = 160f,
        useCenter = false,
        topLeft = Offset(-w * 0.15f, -h * 0.08f),
        size = Size(w * 1.3f, h * 0.45f),
        style = Stroke(width = 3.dp.toPx())
      )
      drawArc(
        color = primary.copy(alpha = 0.25f),
        startAngle = 10f,
        sweepAngle = 160f,
        useCenter = false,
        topLeft = Offset(-w * 0.1f, h * 0.58f),
        size = Size(w * 1.2f, h * 0.36f),
        style = Stroke(width = 2.5.dp.toPx())
      )
    }

    // 2. Rotary Telephone Lock: Dark vintage leather / cast-iron grain texture + warm brass base plates
    Pin3DStyle.ROTARY_TELEPHONE_LOCK_REF -> {
      for (r in 0..45) {
        val y = (h / 45f) * r
        drawLine(
          color = Color(0xFFD4AF37).copy(alpha = if (r % 5 == 0) 0.05f else 0.015f),
          start = Offset(0f, y),
          end = Offset(w, y + 6.dp.toPx()),
          strokeWidth = 1.4.dp.toPx()
        )
      }
      // Lower curved vintage brass receiver cradle arcs
      for (arcIdx in 0..2) {
        drawArc(
          brush = Brush.horizontalGradient(
            listOf(Color.Transparent, primary.copy(alpha = 0.35f - arcIdx * 0.08f), Color.Transparent)
          ),
          startAngle = 15f,
          sweepAngle = 150f,
          useCenter = false,
          topLeft = Offset(w * 0.04f, h * (0.64f + arcIdx * 0.04f)),
          size = Size(w * 0.92f, h * 0.22f),
          style = Stroke(width = 2.5.dp.toPx())
        )
      }
    }

    // 3. Holographic Orbit Lock: Deep blue space + 3D perspective circular holographic grid at bottom
    Pin3DStyle.HOLOGRAPHIC_ORBIT_LOCK_REF -> {
      // Radial cyan glow behind the dial
      drawCircle(
        brush = Brush.radialGradient(
          listOf(primary.copy(alpha = 0.24f), secondary.copy(alpha = 0.08f), Color.Transparent)
        ),
        radius = w * 0.62f,
        center = Offset(w * 0.5f, h * 0.54f)
      )
      // Bottom 3D perspective holographic emitter rings & radial rays
      val emitterCenter = Offset(w * 0.5f, h * 0.82f)
      for (ring in 1..5) {
        val rw = w * (0.22f * ring)
        val rh = rw * 0.32f
        drawOval(
          color = primary.copy(alpha = (0.36f - ring * 0.05f).coerceAtLeast(0.06f)),
          topLeft = Offset(emitterCenter.x - rw / 2f, emitterCenter.y - rh / 2f),
          size = Size(rw, rh),
          style = Stroke(width = 1.2.dp.toPx())
        )
      }
      for (ray in -5..5) {
        drawLine(
          color = primary.copy(alpha = 0.16f),
          start = Offset(w * 0.5f + ray * (w * 0.04f), h * 0.72f),
          end = Offset(w * 0.5f + ray * (w * 0.12f), h * 0.98f),
          strokeWidth = 1.dp.toPx()
        )
      }
    }

    // 4. Industrial Gear Lock: Diagonal ribbed dark-steel armor + shadowed background cogwheels
    Pin3DStyle.INDUSTRIAL_GEAR_LOCK_REF -> {
      for (d in -10..20) {
        val startY = d * 28.dp.toPx()
        drawLine(
          color = Color.White.copy(alpha = 0.035f),
          start = Offset(0f, startY),
          end = Offset(w, startY + w * 0.65f),
          strokeWidth = 3.dp.toPx()
        )
      }
      // Subtle background mechanical gear silhouettes
      val bgGearCenters = listOf(
        Triple(w * 0.22f, h * 0.36f, w * 0.18f),
        Triple(w * 0.78f, h * 0.36f, w * 0.18f),
        Triple(w * 0.24f, h * 0.74f, w * 0.20f),
        Triple(w * 0.76f, h * 0.74f, w * 0.20f)
      )
      bgGearCenters.forEach { (gx, gy, gr) ->
        drawCircle(
          color = primary.copy(alpha = 0.14f),
          radius = gr,
          center = Offset(gx, gy),
          style = Stroke(width = 4.dp.toPx())
        )
      }
    }

    // 5. Chrono Gear Lock: Luxury black carbon-fiber strap texture & brushed steel case lines
    Pin3DStyle.CHRONO_GEAR_LOCK_REF -> {
      val step = 16.dp.toPx()
      var y = 0f
      while (y < h) {
        drawLine(
          color = Color.White.copy(alpha = 0.03f),
          start = Offset(w * 0.18f, y),
          end = Offset(w * 0.82f, y + step),
          strokeWidth = 2.dp.toPx()
        )
        y += step
      }
      // Vertical watch lug / strap borders
      drawLine(primary.copy(alpha = 0.28f), Offset(w * 0.18f, 0f), Offset(w * 0.18f, h), 2.dp.toPx())
      drawLine(primary.copy(alpha = 0.28f), Offset(w * 0.82f, 0f), Offset(w * 0.82f, h), 2.dp.toPx())
    }

    // 6. Plasma Reactor Lock: Deep violet-indigo void + branching purple & cyan lightning tendrils
    Pin3DStyle.PLASMA_REACTOR_LOCK_REF -> {
      val center = Offset(w * 0.5f, h * 0.54f)
      drawCircle(
        brush = Brush.radialGradient(
          listOf(secondary.copy(alpha = 0.30f), primary.copy(alpha = 0.18f), Color.Transparent)
        ),
        radius = w * 0.65f,
        center = center
      )
      // 12 Procedural branching plasma lightning arcs radiating from the reactor
      for (i in 0 until 12) {
        val baseAng = (i * 30f + 15f) * (PI / 180f).toFloat()
        val r1 = w * 0.34f
        val r2 = w * 0.44f
        val r3 = w * 0.56f
        val r4 = w * 0.68f
        val jitter1 = if (i % 2 == 0) 0.12f else -0.12f
        val jitter2 = if (i % 3 == 0) -0.16f else 0.14f
        val p = Path().apply {
          moveTo(center.x + cos(baseAng) * r1, center.y + sin(baseAng) * r1)
          lineTo(center.x + cos(baseAng + jitter1) * r2, center.y + sin(baseAng + jitter1) * r2)
          lineTo(center.x + cos(baseAng + jitter2) * r3, center.y + sin(baseAng + jitter2) * r3)
          lineTo(center.x + cos(baseAng) * r4, center.y + sin(baseAng) * r4)
        }
        drawPath(
          path = p,
          color = if (i % 2 == 0) primary.copy(alpha = 0.55f) else secondary.copy(alpha = 0.55f),
          style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )
      }
    }

    // 7. Glass Spin Dial Lock: Sleek obsidian glass panels + cyan bottom beacon reflection
    Pin3DStyle.GLASS_SPIN_DIAL_LOCK_REF -> {
      // Diagonal glass panel bevels
      drawLine(
        brush = Brush.linearGradient(listOf(Color.Transparent, primary.copy(alpha = 0.25f), Color.Transparent)),
        start = Offset(w * 0.85f, 0f),
        end = Offset(w * 0.15f, h),
        strokeWidth = 2.dp.toPx()
      )
      // Bottom glowing cyan glass reflection bar
      drawCircle(
        brush = Brush.radialGradient(listOf(primary.copy(alpha = 0.45f), Color.Transparent)),
        radius = w * 0.22f,
        center = Offset(w * 0.5f, h * 0.87f)
      )
    }

    // 8. Antique Bank Vault Lock: Vertical fluted antique brass/bronze door plating + vertical rivet columns
    Pin3DStyle.ANTIQUE_BANK_VAULT_LOCK_REF -> {
      val panelCols = 8
      val colW = w / panelCols
      for (c in 0..panelCols) {
        val x = c * colW
        drawLine(
          color = Color.Black.copy(alpha = 0.45f),
          start = Offset(x, 0f),
          end = Offset(x, h),
          strokeWidth = 2.dp.toPx()
        )
        drawLine(
          color = primary.copy(alpha = 0.18f),
          start = Offset(x + 2.dp.toPx(), 0f),
          end = Offset(x + 2.dp.toPx(), h),
          strokeWidth = 1.dp.toPx()
        )
      }
      // Vertical brass rivets along left & right vault door seams
      for (r in 1..14) {
        val ry = (h / 15f) * r
        listOf(w * 0.08f, w * 0.92f).forEach { rx ->
          drawCircle(Color.Black.copy(alpha = 0.6f), radius = 4.dp.toPx(), center = Offset(rx + 1.dp.toPx(), ry + 1.dp.toPx()))
          drawCircle(primary.copy(alpha = 0.65f), radius = 3.5.dp.toPx(), center = Offset(rx, ry))
        }
      }
    }

    // 9. Cyber Spin Lock: Dark emerald motherboard + glowing neon-green digital PCB circuit traces
    Pin3DStyle.CYBER_SPIN_LOCK_REF -> {
      val traceStep = w / 9f
      for (t in 1..8) {
        val tx = t * traceStep
        val topLen = h * (0.12f + (t % 3) * 0.08f)
        drawLine(primary.copy(alpha = 0.28f), Offset(tx, 0f), Offset(tx, topLen), 1.4.dp.toPx())
        drawCircle(primary.copy(alpha = 0.55f), radius = 2.8.dp.toPx(), center = Offset(tx, topLen))

        val botStart = h * (0.72f + (t % 2) * 0.06f)
        drawLine(primary.copy(alpha = 0.28f), Offset(tx, botStart), Offset(tx, h), 1.4.dp.toPx())
        drawCircle(primary.copy(alpha = 0.55f), radius = 2.8.dp.toPx(), center = Offset(tx, botStart))
      }
    }

    // 10. Iris Aperture Lock: Overlapping curved titanium/gunmetal armor blades
    Pin3DStyle.IRIS_APERTURE_LOCK_REF -> {
      for (b in 0..5) {
        val offsetY = b * (h * 0.18f)
        drawArc(
          color = Color(0xFF94A3B8).copy(alpha = 0.18f),
          startAngle = 200f,
          sweepAngle = 140f,
          useCenter = false,
          topLeft = Offset(-w * 0.2f, offsetY - h * 0.1f),
          size = Size(w * 1.4f, h * 0.42f),
          style = Stroke(width = 2.5.dp.toPx())
        )
      }
    }

    else -> {}
  }
}

/**
 * Renders the top Padlock + "Enter PIN" + 4/6 PIN Indicator Dots header matching the Reference Image,
 * while preserving the style switcher pill and the Special Successful PIN Unlock Key-Moving-Into-Lock animation.
 */
@Composable
fun ReferenceRotaryLockHeroHeader(
  style: Pin3DStyle,
  enteredPin: String,
  expectedPinLength: Int,
  isError: Boolean,
  isSuccess: Boolean,
  unlockKeyProgress: Float,
  onCycleStyle: (() -> Unit)?,
  modifier: Modifier = Modifier
) {
  val accentColor = Color(style.accentColorHex)
  val secondaryColor = Color(style.secondaryAccentHex)
  val totalDots = expectedPinLength.coerceAtLeast(enteredPin.length).coerceIn(4, 8)

  // Dot color matches reference image per style
  val activeDotColor = when (style) {
    Pin3DStyle.TRIPLE_RING_VAULT_LOCK_REF,
    Pin3DStyle.HOLOGRAPHIC_ORBIT_LOCK_REF,
    Pin3DStyle.PLASMA_REACTOR_LOCK_REF,
    Pin3DStyle.GLASS_SPIN_DIAL_LOCK_REF,
    Pin3DStyle.IRIS_APERTURE_LOCK_REF -> Color(0xFF7DD3FC)
    Pin3DStyle.CYBER_SPIN_LOCK_REF -> Color(0xFF4ADE80)
    else -> Color(0xFFE2E8F0)
  }

  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 8.dp, vertical = 2.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    // Compact top style badge & Change Style button
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier
          .clip(RoundedCornerShape(50))
          .background(Color.Black.copy(alpha = 0.55f))
          .border(1.dp, accentColor.copy(alpha = 0.7f), RoundedCornerShape(50))
          .then(if (onCycleStyle != null) Modifier.clickable { onCycleStyle() } else Modifier)
          .padding(horizontal = 10.dp, vertical = 3.dp)
      ) {
        Text(
          text = style.title,
          style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 10.5.sp
          ),
          color = Color.White
        )
      }

      if (onCycleStyle != null) {
        Text(
          text = "CHANGE STYLE",
          style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp
          ),
          color = accentColor,
          modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { onCycleStyle() }
            .padding(horizontal = 6.dp, vertical = 2.dp)
            .testTag("btn_cycle_3d_pin_style")
        )
      }
    }

    Spacer(modifier = Modifier.height(6.dp))

    // 3D Silver/Cyan Padlock Icon with Keyhole (exactly as shown at top center of all 10 panels in reference image)
    Box(
      modifier = Modifier
        .size(width = 96.dp, height = 46.dp),
      contentAlignment = Alignment.Center
    ) {
      Canvas(
        modifier = Modifier
          .size(38.dp)
          .testTag("canvas_3d_pin_stage_${style.storageKey}")
      ) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val lockTint = when {
          isError -> StatusAlert
          isSuccess -> StatusArmed
          style == Pin3DStyle.HOLOGRAPHIC_ORBIT_LOCK_REF ||
            style == Pin3DStyle.PLASMA_REACTOR_LOCK_REF -> Color(0xFF93C5FD)
          else -> Color(0xFFD1D5DB)
        }
        // Padlock Shackle Arch
        val shackleW = size.width * 0.46f
        val shackleH = size.height * 0.44f
        drawArc(
          color = lockTint,
          startAngle = 180f,
          sweepAngle = if (isSuccess) 135f else 180f,
          useCenter = false,
          topLeft = Offset(cx - shackleW / 2f, cy - size.height * 0.42f),
          size = Size(shackleW, shackleH),
          style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
        )
        // Padlock Body
        val bodyW = size.width * 0.64f
        val bodyH = size.height * 0.48f
        drawRoundRect(
          brush = Brush.verticalGradient(
            listOf(lockTint, lockTint.copy(alpha = 0.78f))
          ),
          topLeft = Offset(cx - bodyW / 2f, cy - size.height * 0.06f),
          size = Size(bodyW, bodyH),
          cornerRadius = CornerRadius(4.dp.toPx())
        )
        // Keyhole dot & vertical slot
        drawCircle(
          color = Color(0xFF090D16),
          radius = 2.2.dp.toPx(),
          center = Offset(cx, cy + bodyH * 0.24f)
        )
        drawLine(
          color = Color(0xFF090D16),
          start = Offset(cx, cy + bodyH * 0.24f),
          end = Offset(cx, cy + bodyH * 0.58f),
          strokeWidth = 2.dp.toPx(),
          cap = StrokeCap.Round
        )
      }

      // Preserve the approved Special Successful PIN Unlock Key-Moving-Into-Lock animation on verified unlock
      if (isSuccess && unlockKeyProgress > 0f) {
        Canvas(
          modifier = Modifier
            .fillMaxSize()
            .testTag("canvas_pin_unlock_key_animation")
        ) {
          drawPinSuccessKeyUnlockAnimation(
            progress = unlockKeyProgress,
            primaryAccent = accentColor,
            secondaryAccent = secondaryColor
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(2.dp))

    // "Enter PIN" label (matches reference image)
    Text(
      text = if (isSuccess) "PIN Verified • Unlocking..." else "Enter PIN",
      style = MaterialTheme.typography.titleMedium.copy(
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        letterSpacing = 0.4.sp
      ),
      color = if (isSuccess) StatusArmed else Color.White
    )

    Spacer(modifier = Modifier.height(10.dp))

    // 4 (or N) Circular PIN Indicator Dots (matches reference image)
    Row(
      horizontalArrangement = Arrangement.spacedBy(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.testTag("pin_indicator_3d_slots")
    ) {
      for (i in 0 until totalDots) {
        val isFilled = i < enteredPin.length
        Box(
          modifier = Modifier
            .size(12.dp)
            .shadow(if (isFilled) 8.dp else 2.dp, CircleShape, ambientColor = activeDotColor)
            .clip(CircleShape)
            .background(
              if (isFilled) {
                Brush.radialGradient(listOf(Color.White, activeDotColor, accentColor))
              } else {
                Brush.radialGradient(
                  listOf(
                    activeDotColor.copy(alpha = 0.55f),
                    activeDotColor.copy(alpha = 0.28f)
                  )
                )
              }
            )
            .border(
              width = 1.dp,
              color = if (isFilled) Color.White else activeDotColor.copy(alpha = 0.7f),
              shape = CircleShape
            )
        )
      }
    }
  }
}

/**
 * Interactive 3D Rotary, Gear & Aperture Lock Dial for the 10 Reference Image Lock Styles (131..140).
 *
 * Features:
 * - Real functional touch-drag rotary interaction: users can drag their finger around the dial to rotate
 *   the mechanism, highlight any digit 0..9 in real time, and deterministically select it on release.
 * - Direct tap interaction on every digit 0..9 (`keypad_digit_0` .. `keypad_digit_9`) with >= 48.dp touch targets.
 * - Distinct custom-drawn 3D architecture for each of the 10 designs (Triple Ring Vault, Rotary Telephone,
 *   Holographic Orbit, Industrial Gear, Chrono Gear, Plasma Reactor, Glass Spin Dial, Antique Bank Vault,
 *   Cyber Spin, and Iris Aperture).
 */
@Composable
fun ReferenceRotaryPinLockDial(
  style: Pin3DStyle,
  orderedDigits: List<String>,
  accentColor: Color,
  secondaryColor: Color,
  enabled: Boolean,
  onDigitPress: (String) -> Unit,
  onBackspace: () -> Unit,
  onConfirm: (() -> Unit)?,
  confirmAction: () -> Unit
) {
  // Real interactive rotary drag state
  var rotaryAngleDeg by remember(style) { mutableFloatStateOf(0f) }
  var isDraggingDial by remember(style) { mutableStateOf(false) }
  var draggedDigitCandidate by remember(style) { mutableStateOf<String?>(null) }
  var dragStartAngle by remember(style) { mutableFloatStateOf(0f) }
  var accumulatedDragDegrees by remember(style) { mutableFloatStateOf(0f) }

  // Brief pulse animation for Plasma Reactor / Iris Aperture / Gear rotation when a digit is selected
  val selectionPulse = remember { Animatable(0f) }
  var pulseTriggerCount by remember { mutableStateOf(0) }
  LaunchedEffect(pulseTriggerCount) {
    if (pulseTriggerCount > 0) {
      selectionPulse.snapTo(1f)
      selectionPulse.animateTo(0f, tween(360, easing = FastOutSlowInEasing))
    }
  }

  val (soundEngine, view) = rememberAppSoundPlayer()

  fun commitDigitSelection(digit: String) {
    if (!enabled) return
    soundEngine.playKeypad(view, digit.toIntOrNull() ?: 0)
    pulseTriggerCount++
    rotaryAngleDeg = (rotaryAngleDeg + 28f) % 360f
    onDigitPress(digit)
  }

  // Compute exact 2D positions (in Dp relative to the 300.dp dial center) for all 10 digits (0..9)
  // matching the visual layout of each of the 10 panels in the reference image!
  val digitPositions = remember(style, orderedDigits) {
    computeReferenceDialDigitPositions(style)
  }

  Column(
    modifier = Modifier.fillMaxWidth(),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    // Live Rotary Drag Readout Pill (shows active digit while user drags around the dial)
    Box(
      modifier = Modifier
        .clip(RoundedCornerShape(50))
        .background(Color.Black.copy(alpha = 0.55f))
        .border(
          1.dp,
          if (draggedDigitCandidate != null) Color.White else accentColor.copy(alpha = 0.45f),
          RoundedCornerShape(50)
        )
        .padding(horizontal = 12.dp, vertical = 3.dp)
    ) {
      Text(
        text = if (draggedDigitCandidate != null) {
          "ROTARY DIALING DIGIT: [ ${draggedDigitCandidate!!} ] • RELEASE TO ENTER"
        } else {
          "DRAG DIAL TO ROTATE OR TAP ANY DIGIT (0–9)"
        },
        style = MaterialTheme.typography.labelSmall.copy(
          fontSize = 9.sp,
          fontWeight = FontWeight.ExtraBold,
          letterSpacing = 0.6.sp
        ),
        color = if (draggedDigitCandidate != null) Color.White else accentColor
      )
    }

    // Main 3D Circular Rotary / Gear / Reactor / Aperture Mechanism Box
    Box(
      modifier = Modifier
        .size(296.dp)
        .pointerInput(style, enabled) {
          if (!enabled) return@pointerInput
          detectDragGestures(
            onDragStart = { startOffset ->
              val cx = size.width / 2f
              val cy = size.height / 2f
              val dx = startOffset.x - cx
              val dy = startOffset.y - cy
              dragStartAngle = (atan2(dy, dx) * (180f / PI.toFloat()))
              accumulatedDragDegrees = 0f
              isDraggingDial = true
              draggedDigitCandidate = findNearestDialDigit(
                touchX = dx,
                touchY = dy,
                density = density,
                positions = digitPositions
              )
            },
            onDrag = { change, _ ->
              change.consume()
              val cx = size.width / 2f
              val cy = size.height / 2f
              val dx = change.position.x - cx
              val dy = change.position.y - cy
              val currentAngle = (atan2(dy, dx) * (180f / PI.toFloat()))
              var delta = currentAngle - dragStartAngle
              if (delta > 180f) delta -= 360f
              if (delta < -180f) delta += 360f
              accumulatedDragDegrees += kotlin.math.abs(delta)
              rotaryAngleDeg = (rotaryAngleDeg + delta) % 360f
              dragStartAngle = currentAngle
              val nextCandidate = findNearestDialDigit(
                touchX = dx,
                touchY = dy,
                density = density,
                positions = digitPositions
              )
              if (nextCandidate != null && nextCandidate != draggedDigitCandidate) {
                soundEngine.playDialTick(view)
              }
              draggedDigitCandidate = nextCandidate
            },
            onDragEnd = {
              val selected = draggedDigitCandidate
              if (isDraggingDial && selected != null && accumulatedDragDegrees >= 6f) {
                commitDigitSelection(selected)
              }
              isDraggingDial = false
              draggedDigitCandidate = null
              accumulatedDragDegrees = 0f
            },
            onDragCancel = {
              isDraggingDial = false
              draggedDigitCandidate = null
              accumulatedDragDegrees = 0f
            }
          )
        },
      contentAlignment = Alignment.Center
    ) {
      // 1. Custom 3D Dial / Gear / Reactor / Aperture Canvas matching the exact reference panel
      Canvas(modifier = Modifier.fillMaxSize()) {
        drawReferenceRotaryMechanism3D(
          style = style,
          rotaryAngleDeg = rotaryAngleDeg,
          pulse = selectionPulse.value,
          primary = accentColor,
          secondary = secondaryColor
        )
      }

      // 2. Style-Specific Central 3D Hub Icon Overlay (Telephone Handset, Fingerprint Hologram, Lightning Bolt)
      when (style) {
        Pin3DStyle.ROTARY_TELEPHONE_LOCK_REF -> {
          Icon(
            imageVector = Icons.Default.Call,
            contentDescription = null,
            tint = Color(0xFF14110B),
            modifier = Modifier.size(36.dp)
          )
        }
        Pin3DStyle.HOLOGRAPHIC_ORBIT_LOCK_REF -> {
          Icon(
            imageVector = Icons.Default.Fingerprint,
            contentDescription = null,
            tint = Color(0xFF00F0FF),
            modifier = Modifier.size(44.dp)
          )
        }
        else -> {}
      }

      // 3. Interactive Digit Stations (0..9) positioned to match each reference design
      digitPositions.forEach { station ->
        val isHoveredByDrag = draggedDigitCandidate == station.digit
        ReferenceDialDigitButton(
          style = style,
          station = station,
          isHighlighted = isHoveredByDrag,
          rotaryAngleDeg = rotaryAngleDeg,
          accentColor = accentColor,
          secondaryColor = secondaryColor,
          enabled = enabled,
          onClick = { commitDigitSelection(station.digit) }
        )
      }
    }

    // 4. Bottom Hardware Action Row: Backspace [⌫] & Clear/Confirm [✓]
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      // Left Backspace Control
      Box(
        modifier = Modifier
          .size(width = 104.dp, height = 48.dp)
          .shadow(6.dp, RoundedCornerShape(14.dp))
          .clip(RoundedCornerShape(14.dp))
          .background(
            Brush.verticalGradient(
              listOf(Color(0xFF222834), Color(0xFF0F131A))
            )
          )
          .border(
            1.5.dp,
            Brush.horizontalGradient(listOf(accentColor, Color.White.copy(alpha = 0.55f))),
            RoundedCornerShape(14.dp)
          )
          .clickable(enabled = enabled, onClick = onBackspace)
          .semantics {
            role = Role.Button
            contentDescription = "Backspace"
          }
          .testTag("keypad_backspace"),
        contentAlignment = Alignment.Center
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.Backspace,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(18.dp)
          )
          Text(
            text = "Delete",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = Color.White
          )
        }
      }

      // Right Clear / Confirm Control
      Box(
        modifier = Modifier
          .size(width = 104.dp, height = 48.dp)
          .shadow(6.dp, RoundedCornerShape(14.dp))
          .clip(RoundedCornerShape(14.dp))
          .background(
            Brush.verticalGradient(
              listOf(accentColor.copy(alpha = 0.32f), Color(0xFF0F131A))
            )
          )
          .border(
            1.5.dp,
            Brush.horizontalGradient(listOf(Color.White.copy(alpha = 0.7f), accentColor)),
            RoundedCornerShape(14.dp)
          )
          .clickable(enabled = enabled, onClick = confirmAction)
          .semantics {
            role = Role.Button
            contentDescription = if (onConfirm != null) "Confirm PIN" else "Clear PIN"
          }
          .testTag("keypad_clear"),
        contentAlignment = Alignment.Center
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          Icon(
            imageVector = Icons.Default.Check,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(18.dp)
          )
          Text(
            text = if (onConfirm != null) "Unlock" else "Clear",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = Color.White
          )
        }
      }
    }
  }
}

data class ReferenceDigitStation(
  val digit: String,
  val xOffsetDp: Dp,
  val yOffsetDp: Dp,
  val isBottomCapsule: Boolean = false,
  val isCenterHubDigit: Boolean = false,
  val isIndividualGearOrHole: Boolean = false
)

/**
 * Computes the exact digit coordinates around the 296.dp dial for each of the 10 reference styles.
 * Every digit 0..9 is present and clearly separated for both touch-drag and direct tap.
 */
private fun computeReferenceDialDigitPositions(style: Pin3DStyle): List<ReferenceDigitStation> {
  return when (style) {
    // Style 2: Vintage Rotary Telephone Lock (10 finger holes arranged around the telephone arc)
    Pin3DStyle.ROTARY_TELEPHONE_LOCK_REF -> {
      // Matches Reference Image #2:
      // 1 at ~315° (1:30), 2 at ~275° (12:10), 3 at ~240° (11:00), 4 at ~205° (9:50),
      // 5 at ~172° (8:45), 6 at ~140° (7:40), 7 at ~108° (6:35), 8 at ~76° (5:30), 9 at ~45° (4:30), 0 at ~12° (3:25)
      val phoneAngles = listOf(
        "1" to -42.0,
        "2" to -80.0,
        "3" to -114.0,
        "4" to -148.0,
        "5" to 178.0,
        "6" to 146.0,
        "7" to 114.0,
        "8" to 82.0,
        "9" to 48.0,
        "0" to 14.0
      )
      val rDp = 94f
      phoneAngles.map { (d, deg) ->
        val rad = deg * (PI / 180.0)
        ReferenceDigitStation(
          digit = d,
          xOffsetDp = (cos(rad) * rDp).dp,
          yOffsetDp = (sin(rad) * rDp).dp,
          isIndividualGearOrHole = true
        )
      }
    }

    // Style 4: Industrial Gear Lock (Central gear '5' + surrounding interlocking brass gears + bottom '9'/'0')
    Pin3DStyle.INDUSTRIAL_GEAR_LOCK_REF -> {
      val ringRadius = 86f
      val outerGearAngles = listOf(
        "2" to -90.0,
        "3" to -35.0,
        "6" to 15.0,
        "8" to 60.0,
        "7" to 120.0,
        "4" to 165.0,
        "1" to -145.0
      )
      val list = mutableListOf<ReferenceDigitStation>()
      outerGearAngles.forEach { (d, deg) ->
        val rad = deg * (PI / 180.0)
        list.add(
          ReferenceDigitStation(
            digit = d,
            xOffsetDp = (cos(rad) * ringRadius).dp,
            yOffsetDp = (sin(rad) * ringRadius).dp,
            isIndividualGearOrHole = true
          )
        )
      }
      // Center master gear = 5
      list.add(
        ReferenceDigitStation(
          digit = "5",
          xOffsetDp = 0.dp,
          yOffsetDp = 0.dp,
          isCenterHubDigit = true,
          isIndividualGearOrHole = true
        )
      )
      // Bottom gear = 9 and lower-right gear = 0
      list.add(
        ReferenceDigitStation(
          digit = "9",
          xOffsetDp = (-26).dp,
          yOffsetDp = 114.dp,
          isIndividualGearOrHole = true
        )
      )
      list.add(
        ReferenceDigitStation(
          digit = "0",
          xOffsetDp = 28.dp,
          yOffsetDp = 114.dp,
          isIndividualGearOrHole = true
        )
      )
      list
    }

    // Style 5 (Chrono Gear Lock) & Style 7 (Glass Spin Dial Lock):
    // '5' is prominently in the center hub, '1,2,3,4,6,7,8,9' around the main ring, and '0' in the bottom 6 o'clock capsule!
    Pin3DStyle.CHRONO_GEAR_LOCK_REF,
    Pin3DStyle.GLASS_SPIN_DIAL_LOCK_REF -> {
      val rDp = 82f
      val ringDigits = listOf(
        "2" to -90.0,
        "3" to -42.0,
        "6" to 5.0,
        "9" to 48.0,
        "8" to 90.0,
        "7" to 132.0,
        "4" to 175.0,
        "1" to -138.0
      )
      val list = ringDigits.map { (d, deg) ->
        val rad = deg * (PI / 180.0)
        ReferenceDigitStation(
          digit = d,
          xOffsetDp = (cos(rad) * rDp).dp,
          yOffsetDp = (sin(rad) * rDp).dp
        )
      }.toMutableList()
      // Center hub digit 5
      list.add(
        ReferenceDigitStation(
          digit = "5",
          xOffsetDp = 0.dp,
          yOffsetDp = 0.dp,
          isCenterHubDigit = true
        )
      )
      // Bottom 6 o'clock capsule digit 0
      list.add(
        ReferenceDigitStation(
          digit = "0",
          xOffsetDp = 0.dp,
          yOffsetDp = 122.dp,
          isBottomCapsule = true
        )
      )
      list
    }

    // Styles 1, 3, 6, 8, 9, 10:
    // Ring digits around the circular track (2 at 12 o'clock, 3, 5, 6, 9, 8 at 6 o'clock, 7, 4, 1) + '0' in the bottom 6 o'clock capsule
    else -> {
      val rDp = 84f
      val ringDigits = listOf(
        "2" to -90.0,
        "3" to -48.0,
        "5" to -12.0,
        "6" to 22.0,
        "9" to 56.0,
        "8" to 90.0,
        "7" to 128.0,
        "4" to 172.0,
        "1" to -138.0
      )
      val list = ringDigits.map { (d, deg) ->
        val rad = deg * (PI / 180.0)
        ReferenceDigitStation(
          digit = d,
          xOffsetDp = (cos(rad) * rDp).dp,
          yOffsetDp = (sin(rad) * rDp).dp
        )
      }.toMutableList()
      // Bottom 6 o'clock outer rim capsule for '0' (matches Reference Image #1, #3, #6, #8, #9)
      list.add(
        ReferenceDigitStation(
          digit = "0",
          xOffsetDp = 0.dp,
          yOffsetDp = 122.dp,
          isBottomCapsule = true
        )
      )
      list
    }
  }
}

private fun findNearestDialDigit(
  touchX: Float,
  touchY: Float,
  density: Float,
  positions: List<ReferenceDigitStation>
): String? {
  var bestDigit: String? = null
  var bestDist = Float.MAX_VALUE
  positions.forEach { st ->
    val sx = st.xOffsetDp.value * density
    val sy = st.yOffsetDp.value * density
    val d = hypot(touchX - sx, touchY - sy)
    if (d < bestDist) {
      bestDist = d
      bestDigit = st.digit
    }
  }
  return bestDigit
}

@Composable
private fun ReferenceDialDigitButton(
  style: Pin3DStyle,
  station: ReferenceDigitStation,
  isHighlighted: Boolean,
  rotaryAngleDeg: Float,
  accentColor: Color,
  secondaryColor: Color,
  enabled: Boolean,
  onClick: () -> Unit
) {
  val shape = if (station.isBottomCapsule) RoundedCornerShape(50) else CircleShape
  val btnWidth = if (station.isBottomCapsule) 54.dp else 48.dp
  val btnHeight = if (station.isBottomCapsule) 42.dp else 48.dp

  Box(
    modifier = Modifier
      .offset(x = station.xOffsetDp, y = station.yOffsetDp)
      .size(width = btnWidth, height = btnHeight)
      .clip(shape)
      .background(
        when {
          isHighlighted -> Brush.radialGradient(listOf(accentColor.copy(alpha = 0.65f), Color(0xFF0F172A)))
          station.isBottomCapsule -> Brush.verticalGradient(
            listOf(Color(0xFF262930), Color(0xFF0E1015))
          )
          station.isIndividualGearOrHole && style == Pin3DStyle.ROTARY_TELEPHONE_LOCK_REF -> Brush.radialGradient(
            listOf(Color(0xFF1F242D), Color(0xFF0B0D12), Color(0xFF282D38))
          )
          station.isIndividualGearOrHole && style == Pin3DStyle.INDUSTRIAL_GEAR_LOCK_REF -> Brush.radialGradient(
            listOf(Color(0xFF1E222A), Color(0xFF0D0F14))
          )
          else -> Brush.radialGradient(listOf(Color.Transparent, Color.Transparent))
        }
      )
      .then(
        if (station.isBottomCapsule || station.isIndividualGearOrHole || isHighlighted) {
          Modifier.border(
            width = if (isHighlighted) 2.2.dp else 1.8.dp,
            brush = Brush.linearGradient(
              listOf(
                if (isHighlighted) Color.White else accentColor,
                secondaryColor
              )
            ),
            shape = shape
          )
        } else {
          Modifier
        }
      )
      .clickable(enabled = enabled, onClick = onClick)
      .semantics {
        role = Role.Button
        contentDescription = "Dial Digit ${station.digit}"
      }
      .testTag("keypad_digit_${station.digit}"),
    contentAlignment = Alignment.Center
  ) {
    // If Industrial Gear Lock, draw interlocking brass gear teeth around each individual digit button!
    if (style == Pin3DStyle.INDUSTRIAL_GEAR_LOCK_REF) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val r = size.minDimension / 2f
        val c = Offset(size.width / 2f, size.height / 2f)
        rotate(degrees = if (station.isCenterHubDigit) -rotaryAngleDeg else rotaryAngleDeg, pivot = c) {
          for (t in 0 until 12) {
            val a = (t * 30f) * (PI / 180f).toFloat()
            drawLine(
              color = accentColor,
              start = Offset(c.x + cos(a) * (r * 0.76f), c.y + sin(a) * (r * 0.76f)),
              end = Offset(c.x + cos(a) * (r * 0.98f), c.y + sin(a) * (r * 0.98f)),
              strokeWidth = 3.2.dp.toPx(),
              cap = StrokeCap.Butt
            )
          }
        }
      }
    }

    Text(
      text = station.digit,
      style = MaterialTheme.typography.titleLarge.copy(
        fontWeight = FontWeight.Bold,
        fontSize = if (station.isBottomCapsule) 19.sp else 21.sp
      ),
      color = if (isHighlighted) Color.White else Color.White.copy(alpha = 0.96f)
    )
  }
}

/**
 * Draws the custom 3D hardware dial, rings, rivets, gears, plasma arcs, glass bevels, vault spokes,
 * or iris aperture blades for each of the 10 Reference Image Lock Styles.
 */
fun DrawScope.drawReferenceRotaryMechanism3D(
  style: Pin3DStyle,
  rotaryAngleDeg: Float,
  pulse: Float,
  primary: Color,
  secondary: Color
) {
  val cx = size.width / 2f
  val cy = size.height / 2f
  val maxR = size.minDimension * 0.45f

  // Deep drop shadow beneath the entire circular mechanism
  drawCircle(
    color = Color.Black.copy(alpha = 0.78f),
    radius = maxR * 1.05f,
    center = Offset(cx + 2.dp.toPx(), cy + 6.dp.toPx())
  )

  when (style) {
    // =========================================================================
    // 1. TRIPLE RING VAULT LOCK
    // Heavy gold outer bezel with 12 gold rivets + dark number ring + brushed silver center cone
    // =========================================================================
    Pin3DStyle.TRIPLE_RING_VAULT_LOCK_REF -> {
      // Outer Gold Bezel Ring
      drawCircle(
        brush = Brush.sweepGradient(
          listOf(
            Color(0xFF85581A),
            Color(0xFFFDE08D),
            Color(0xFFC9933B),
            Color(0xFF5A3A0E),
            Color(0xFFFDE08D),
            Color(0xFF85581A)
          )
        ),
        radius = maxR,
        center = Offset(cx, cy)
      )
      drawCircle(
        color = Color(0xFFFEF08A),
        radius = maxR,
        center = Offset(cx, cy),
        style = Stroke(width = 2.dp.toPx())
      )

      // 12 Raised Gold Dome Rivets on the outer gold ring
      val rivetRingR = maxR * 0.91f
      for (i in 0 until 12) {
        val ang = (i * 30f - 75f) * (PI / 180f).toFloat()
        val rx = cx + cos(ang) * rivetRingR
        val ry = cy + sin(ang) * rivetRingR
        drawCircle(Color(0xFF3B2306), radius = 5.5.dp.toPx(), center = Offset(rx + 1.dp.toPx(), ry + 1.dp.toPx()))
        drawCircle(
          brush = Brush.radialGradient(listOf(Color(0xFFFFFBEB), Color(0xFFD97706), Color(0xFF78350F))),
          radius = 4.8.dp.toPx(),
          center = Offset(rx, ry)
        )
      }

      // Middle Dark Gunmetal Number Track
      val trackOuterR = maxR * 0.81f
      val trackInnerR = maxR * 0.44f
      drawCircle(
        brush = Brush.radialGradient(
          listOf(Color(0xFF262930), Color(0xFF121418), Color(0xFF1C1F26))
        ),
        radius = trackOuterR,
        center = Offset(cx, cy)
      )
      drawCircle(
        color = primary,
        radius = trackOuterR,
        center = Offset(cx, cy),
        style = Stroke(width = 2.2.dp.toPx())
      )
      // Rotating gold vernier ticks around the number track
      rotate(degrees = rotaryAngleDeg, pivot = Offset(cx, cy)) {
        for (t in 0 until 36) {
          val a = (t * 10f) * (PI / 180f).toFloat()
          val isMajor = t % 3 == 0
          drawLine(
            color = primary.copy(alpha = if (isMajor) 0.8f else 0.4f),
            start = Offset(cx + cos(a) * (trackOuterR - (if (isMajor) 8.dp.toPx() else 4.dp.toPx())), cy + sin(a) * (trackOuterR - (if (isMajor) 8.dp.toPx() else 4.dp.toPx()))),
            end = Offset(cx + cos(a) * (trackOuterR - 1.dp.toPx()), cy + sin(a) * (trackOuterR - 1.dp.toPx())),
            strokeWidth = if (isMajor) 1.6.dp.toPx() else 1.dp.toPx()
          )
        }
      }

      // Inner Gold Ring + Conical Brushed Silver-Steel Center Hub (Exact match to #1 in reference image)
      drawCircle(
        brush = Brush.linearGradient(listOf(Color(0xFFFDE08D), Color(0xFF925E18), Color(0xFFFDE08D))),
        radius = trackInnerR,
        center = Offset(cx, cy)
      )
      drawCircle(
        brush = Brush.sweepGradient(
          listOf(
            Color(0xFF4B5563),
            Color(0xFFF3F4F6),
            Color(0xFF6B7280),
            Color(0xFF1F2937),
            Color(0xFFE5E7EB),
            Color(0xFF4B5563)
          )
        ),
        radius = trackInnerR * 0.86f,
        center = Offset(cx, cy)
      )
    }

    // =========================================================================
    // 2. ROTARY TELEPHONE LOCK
    // Vintage antique brass bezel + dark iron plate + gold handset medallion + 4 o'clock finger-stop pawl
    // =========================================================================
    Pin3DStyle.ROTARY_TELEPHONE_LOCK_REF -> {
      drawCircle(
        brush = Brush.sweepGradient(
          listOf(Color(0xFF6E521F), Color(0xFFE5C168), Color(0xFF4A3612), Color(0xFFD4AF37), Color(0xFF6E521F))
        ),
        radius = maxR,
        center = Offset(cx, cy)
      )
      drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFF282B30), Color(0xFF101215), Color(0xFF1C1E22))),
        radius = maxR * 0.91f,
        center = Offset(cx, cy)
      )
      // Center Gold Medallion for Telephone Handset Icon
      val centerR = maxR * 0.42f
      drawCircle(
        brush = Brush.linearGradient(listOf(Color(0xFFFDE08D), Color(0xFF8C621E), Color(0xFFFDE08D))),
        radius = centerR,
        center = Offset(cx, cy)
      )
      drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFFEAB308), Color(0xFFA16207), Color(0xFF713F12))),
        radius = centerR * 0.84f,
        center = Offset(cx, cy)
      )
      // 3D Metallic Triangular Finger-Stop Pawl at 4 o'clock
      val pawl = Path().apply {
        moveTo(cx + maxR * 0.98f, cy + maxR * 0.28f)
        lineTo(cx + maxR * 0.44f, cy + maxR * 0.08f)
        lineTo(cx + maxR * 0.82f, cy + maxR * 0.48f)
        close()
      }
      drawPath(pawl, Brush.linearGradient(listOf(Color(0xFFFDE08D), Color(0xFF78551B))))
      drawPath(pawl, Color.White.copy(alpha = 0.7f), style = Stroke(width = 1.5.dp.toPx()))
    }

    // =========================================================================
    // 3. HOLOGRAPHIC ORBIT LOCK
    // Luminous cyan/electric-blue multi-layered neon rings + central fingerprint hologram ring
    // =========================================================================
    Pin3DStyle.HOLOGRAPHIC_ORBIT_LOCK_REF -> {
      // Outer neon halo
      drawCircle(
        brush = Brush.radialGradient(listOf(primary.copy(alpha = 0.35f), Color.Transparent)),
        radius = maxR * 1.12f,
        center = Offset(cx, cy)
      )
      drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFF0B1D3A), Color(0xFF050D1E), Color(0xFF0A1931))),
        radius = maxR * 0.96f,
        center = Offset(cx, cy)
      )
      // Concentric glowing cyan holographic rings
      listOf(maxR * 0.96f, maxR * 0.86f, maxR * 0.44f, maxR * 0.36f).forEachIndexed { idx, r ->
        drawCircle(
          color = if (idx % 2 == 0) primary else Color.White.copy(alpha = 0.85f),
          radius = r,
          center = Offset(cx, cy),
          style = Stroke(width = if (idx == 0) 3.5.dp.toPx() else 1.8.dp.toPx())
        )
      }
      // Rotating holographic segmented arcs & ticks
      rotate(degrees = rotaryAngleDeg, pivot = Offset(cx, cy)) {
        for (i in 0 until 48) {
          val a = (i * 7.5f) * (PI / 180f).toFloat()
          drawLine(
            color = primary.copy(alpha = if (i % 4 == 0) 0.9f else 0.35f),
            start = Offset(cx + cos(a) * (maxR * 0.80f), cy + sin(a) * (maxR * 0.80f)),
            end = Offset(cx + cos(a) * (maxR * 0.85f), cy + sin(a) * (maxR * 0.85f)),
            strokeWidth = 1.5.dp.toPx()
          )
        }
      }
    }

    // =========================================================================
    // 4. INDUSTRIAL GEAR LOCK
    // Toothed outer steel gear rim + exposed dark mechanical gear bed
    // =========================================================================
    Pin3DStyle.INDUSTRIAL_GEAR_LOCK_REF -> {
      // Outer 28-tooth heavy steel cogwheel rim
      rotate(degrees = rotaryAngleDeg * 0.5f, pivot = Offset(cx, cy)) {
        for (t in 0 until 28) {
          val a = (t * (360f / 28f)) * (PI / 180f).toFloat()
          drawLine(
            color = Color(0xFF94A3B8),
            start = Offset(cx + cos(a) * (maxR * 0.88f), cy + sin(a) * (maxR * 0.88f)),
            end = Offset(cx + cos(a) * (maxR * 1.02f), cy + sin(a) * (maxR * 1.02f)),
            strokeWidth = 6.dp.toPx(),
            cap = StrokeCap.Butt
          )
        }
      }
      drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFF262A34), Color(0xFF0E1015), Color(0xFF1B1E26))),
        radius = maxR * 0.92f,
        center = Offset(cx, cy)
      )
      drawCircle(
        color = primary,
        radius = maxR * 0.90f,
        center = Offset(cx, cy),
        style = Stroke(width = 3.dp.toPx())
      )
    }

    // =========================================================================
    // 5. CHRONO GEAR LOCK
    // Top 12 o'clock gold winding crown + gold toothed watch bezel + radial crosshair dial
    // =========================================================================
    Pin3DStyle.CHRONO_GEAR_LOCK_REF -> {
      // 12 o'clock Knurled Gold Watch Winding Crown
      val crownW = 34.dp.toPx()
      val crownH = 18.dp.toPx()
      drawRoundRect(
        brush = Brush.horizontalGradient(listOf(Color(0xFF925E18), Color(0xFFFDE08D), Color(0xFF925E18))),
        topLeft = Offset(cx - crownW / 2f, cy - maxR - crownH * 0.65f),
        size = Size(crownW, crownH),
        cornerRadius = CornerRadius(4.dp.toPx())
      )
      // Outer Gold Watch Case & Toothed Bezel
      drawCircle(
        brush = Brush.sweepGradient(
          listOf(Color(0xFF85581A), Color(0xFFFDE08D), Color(0xFFB47B28), Color(0xFF5A3A0E), Color(0xFFFDE08D), Color(0xFF85581A))
        ),
        radius = maxR,
        center = Offset(cx, cy)
      )
      drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFF1A1E29), Color(0xFF0B0D13))),
        radius = maxR * 0.84f,
        center = Offset(cx, cy)
      )
      // Golden radial crosshair lines & inner tourbillon circle
      for (i in 0 until 12) {
        val a = (i * 30f) * (PI / 180f).toFloat()
        drawLine(
          color = primary.copy(alpha = 0.42f),
          start = Offset(cx + cos(a) * (maxR * 0.36f), cy + sin(a) * (maxR * 0.36f)),
          end = Offset(cx + cos(a) * (maxR * 0.82f), cy + sin(a) * (maxR * 0.82f)),
          strokeWidth = 1.2.dp.toPx()
        )
      }
      drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFF283142), Color(0xFF111520))),
        radius = maxR * 0.36f,
        center = Offset(cx, cy)
      )
      drawCircle(
        color = primary,
        radius = maxR * 0.36f,
        center = Offset(cx, cy),
        style = Stroke(width = 2.2.dp.toPx())
      )
    }

    // =========================================================================
    // 6. PLASMA REACTOR LOCK
    // Glowing blue-violet-magenta energy ring + central lightning bolt reactor core
    // =========================================================================
    Pin3DStyle.PLASMA_REACTOR_LOCK_REF -> {
      val pulseBoost = 1f + pulse * 0.08f
      drawCircle(
        brush = Brush.radialGradient(
          listOf(secondary.copy(alpha = 0.48f), primary.copy(alpha = 0.25f), Color.Transparent)
        ),
        radius = maxR * 1.14f * pulseBoost,
        center = Offset(cx, cy)
      )
      drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFF161233), Color(0xFF090718), Color(0xFF130F2D))),
        radius = maxR * 0.94f,
        center = Offset(cx, cy)
      )
      drawCircle(
        brush = Brush.sweepGradient(listOf(primary, secondary, Color.White, primary)),
        radius = maxR * 0.94f,
        center = Offset(cx, cy),
        style = Stroke(width = 4.dp.toPx())
      )
      drawCircle(
        color = secondary,
        radius = maxR * 0.38f * pulseBoost,
        center = Offset(cx, cy),
        style = Stroke(width = 2.5.dp.toPx())
      )
      // Central 3D Lightning Bolt Emblem inside the reactor core
      val bolt = Path().apply {
        moveTo(cx + 4.dp.toPx(), cy - 18.dp.toPx())
        lineTo(cx - 10.dp.toPx(), cy + 2.dp.toPx())
        lineTo(cx - 1.dp.toPx(), cy + 2.dp.toPx())
        lineTo(cx - 5.dp.toPx(), cy + 18.dp.toPx())
        lineTo(cx + 10.dp.toPx(), cy - 2.dp.toPx())
        lineTo(cx + 1.dp.toPx(), cy - 2.dp.toPx())
        close()
      }
      drawPath(bolt, Brush.verticalGradient(listOf(Color.White, secondary, primary)))
      drawPath(bolt, Color.White, style = Stroke(width = 1.2.dp.toPx()))
    }

    // =========================================================================
    // 7. GLASS SPIN DIAL LOCK
    // Deep-black & cyan translucent polished glass layers + specular rim highlights
    // =========================================================================
    Pin3DStyle.GLASS_SPIN_DIAL_LOCK_REF -> {
      drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFF162436), Color(0xFF090E17), Color(0xFF111C2D))),
        radius = maxR * 0.96f,
        center = Offset(cx, cy)
      )
      drawCircle(
        brush = Brush.sweepGradient(listOf(primary, Color.White, Color(0xFF1E293B), primary)),
        radius = maxR * 0.96f,
        center = Offset(cx, cy),
        style = Stroke(width = 3.2.dp.toPx())
      )
      drawCircle(
        color = primary.copy(alpha = 0.65f),
        radius = maxR * 0.84f,
        center = Offset(cx, cy),
        style = Stroke(width = 1.6.dp.toPx())
      )
      // Center smoked-glass sphere
      drawCircle(
        brush = Brush.radialGradient(
          listOf(Color(0xFF334155), Color(0xFF0F172A), Color(0xFF1E293B))
        ),
        radius = maxR * 0.37f,
        center = Offset(cx, cy)
      )
      drawCircle(
        brush = Brush.linearGradient(listOf(Color.White, primary, Color.Transparent)),
        radius = maxR * 0.37f,
        center = Offset(cx, cy),
        style = Stroke(width = 2.dp.toPx())
      )
    }

    // =========================================================================
    // 8. ANTIQUE BANK VAULT LOCK
    // Cast antique brass vault ring + 12 brass bolts + 6-spoke brass helm wheel in center
    // =========================================================================
    Pin3DStyle.ANTIQUE_BANK_VAULT_LOCK_REF -> {
      drawCircle(
        brush = Brush.sweepGradient(
          listOf(Color(0xFF6B4C1B), Color(0xFFE5C158), Color(0xFF8C6422), Color(0xFF473210), Color(0xFFE5C158), Color(0xFF6B4C1B))
        ),
        radius = maxR,
        center = Offset(cx, cy)
      )
      // 12 Brass Rivets around outer vault ring
      for (i in 0 until 12) {
        val a = (i * 30f - 75f) * (PI / 180f).toFloat()
        drawCircle(
          brush = Brush.radialGradient(listOf(Color(0xFFFEF08A), Color(0xFFB45309), Color(0xFF451A03))),
          radius = 5.dp.toPx(),
          center = Offset(cx + cos(a) * (maxR * 0.91f), cy + sin(a) * (maxR * 0.91f))
        )
      }
      drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFF3B2A14), Color(0xFF1C1308), Color(0xFF2B1E0D))),
        radius = maxR * 0.81f,
        center = Offset(cx, cy)
      )
      // Central 6-Spoke Brass Bank Vault Wheel
      val hubR = maxR * 0.38f
      drawCircle(
        color = primary,
        radius = hubR,
        center = Offset(cx, cy),
        style = Stroke(width = 3.dp.toPx())
      )
      rotate(degrees = rotaryAngleDeg, pivot = Offset(cx, cy)) {
        for (s in 0 until 6) {
          val a = (s * 60f) * (PI / 180f).toFloat()
          drawLine(
            color = Color(0xFFFDE08D),
            start = Offset(cx, cy),
            end = Offset(cx + cos(a) * (hubR * 1.08f), cy + sin(a) * (hubR * 1.08f)),
            strokeWidth = 4.dp.toPx(),
            cap = StrokeCap.Round
          )
          drawCircle(
            color = Color(0xFFFDE08D),
            radius = 4.5.dp.toPx(),
            center = Offset(cx + cos(a) * (hubR * 1.08f), cy + sin(a) * (hubR * 1.08f))
          )
        }
      }
      drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFFFEF08A), Color(0xFFB45309), Color(0xFF78350F))),
        radius = hubR * 0.36f,
        center = Offset(cx, cy)
      )
    }

    // =========================================================================
    // 9. CYBER SPIN LOCK
    // Dark digital security interface + neon-green scanner rings + emerald target core
    // =========================================================================
    Pin3DStyle.CYBER_SPIN_LOCK_REF -> {
      drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFF072617), Color(0xFF03100A), Color(0xFF061E12))),
        radius = maxR * 0.96f,
        center = Offset(cx, cy)
      )
      listOf(maxR * 0.96f, maxR * 0.85f, maxR * 0.42f, maxR * 0.28f).forEachIndexed { idx, r ->
        drawCircle(
          color = if (idx % 2 == 0) primary else secondary,
          radius = r,
          center = Offset(cx, cy),
          style = Stroke(width = if (idx == 0) 3.dp.toPx() else 1.6.dp.toPx())
        )
      }
      rotate(degrees = rotaryAngleDeg, pivot = Offset(cx, cy)) {
        for (i in 0 until 36) {
          val a = (i * 10f) * (PI / 180f).toFloat()
          drawLine(
            color = primary.copy(alpha = if (i % 3 == 0) 0.9f else 0.35f),
            start = Offset(cx + cos(a) * (maxR * 0.78f), cy + sin(a) * (maxR * 0.78f)),
            end = Offset(cx + cos(a) * (maxR * 0.84f), cy + sin(a) * (maxR * 0.84f)),
            strokeWidth = 1.5.dp.toPx()
          )
        }
      }
      // Glowing emerald laser center node
      drawCircle(
        brush = Brush.radialGradient(listOf(Color.White, primary, Color.Transparent)),
        radius = maxR * 0.16f,
        center = Offset(cx, cy)
      )
    }

    // =========================================================================
    // 10. IRIS APERTURE LOCK
    // Precision curved metallic outer blades + 8-blade blue-steel central iris diaphragm
    // =========================================================================
    Pin3DStyle.IRIS_APERTURE_LOCK_REF -> {
      // Outer Overlapping Brushed Steel Aperture Ring
      drawCircle(
        brush = Brush.sweepGradient(
          listOf(Color(0xFF334155), Color(0xFF94A3B8), Color(0xFF1E293B), Color(0xFF64748B), Color(0xFF334155))
        ),
        radius = maxR,
        center = Offset(cx, cy)
      )
      for (b in 0 until 8) {
        val startAng = b * 45f + rotaryAngleDeg * 0.25f
        drawArc(
          color = Color(0xFFCBD5E1).copy(alpha = 0.55f),
          startAngle = startAng,
          sweepAngle = 36f,
          useCenter = false,
          topLeft = Offset(cx - maxR * 0.94f, cy - maxR * 0.94f),
          size = Size(maxR * 1.88f, maxR * 1.88f),
          style = Stroke(width = 2.2.dp.toPx())
        )
      }
      drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFF141B29), Color(0xFF090D16))),
        radius = maxR * 0.82f,
        center = Offset(cx, cy)
      )
      // Central 8-Blade Mechanical Iris Diaphragm + Glowing Cyan Optical Core
      val irisR = maxR * 0.39f
      drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFF1E3A8A), Color(0xFF0F172A))),
        radius = irisR,
        center = Offset(cx, cy)
      )
      rotate(degrees = rotaryAngleDeg + pulse * 25f, pivot = Offset(cx, cy)) {
        for (i in 0 until 8) {
          val a = (i * 45f) * (PI / 180f).toFloat()
          val nextA = ((i + 2) * 45f) * (PI / 180f).toFloat()
          drawLine(
            color = Color(0xFF93C5FD),
            start = Offset(cx + cos(a) * irisR, cy + sin(a) * irisR),
            end = Offset(cx + cos(nextA) * (irisR * 0.36f), cy + sin(nextA) * (irisR * 0.36f)),
            strokeWidth = 2.2.dp.toPx()
          )
        }
      }
      drawCircle(
        brush = Brush.radialGradient(listOf(Color.White, primary, Color.Transparent)),
        radius = irisR * (0.34f + pulse * 0.10f),
        center = Offset(cx, cy)
      )
    }

    else -> {}
  }
}

/**
 * Miniature preview renderer for the 10 Reference Rotary & Gear Lock Styles inside `Pin3DStyleStudioScreen`.
 */
@Composable
fun MiniReferenceRotaryDialPreview(
  style: Pin3DStyle,
  primary: Color,
  secondary: Color
) {
  Box(
    modifier = Modifier.size(98.dp),
    contentAlignment = Alignment.Center
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      drawReferenceRotaryMechanism3D(
        style = style,
        rotaryAngleDeg = 0f,
        pulse = 0f,
        primary = primary,
        secondary = secondary
      )
    }
    // Mini digits around the preview dial
    val miniDigits = listOf("2" to -90.0, "3" to -40.0, "6" to 10.0, "9" to 50.0, "8" to 90.0, "7" to 130.0, "4" to 170.0, "1" to -140.0)
    miniDigits.forEach { (d, deg) ->
      val rad = deg * (PI / 180.0)
      val r = 28.dp
      Text(
        text = d,
        style = MaterialTheme.typography.labelSmall.copy(fontSize = 6.5.sp, fontWeight = FontWeight.Bold),
        color = Color.White,
        modifier = Modifier.offset(
          x = (cos(rad) * r.value).dp,
          y = (sin(rad) * r.value).dp
        )
      )
    }
    // Bottom '0' capsule badge
    Box(
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .clip(RoundedCornerShape(50))
        .background(Color(0xFF181C24))
        .border(0.8.dp, primary, RoundedCornerShape(50))
        .padding(horizontal = 5.dp, vertical = 0.5.dp)
    ) {
      Text("0", fontSize = 6.sp, fontWeight = FontWeight.Bold, color = Color.White)
    }
  }
}
