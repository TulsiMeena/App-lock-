package com.example.ui.components

import android.os.Build
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.StrokeJoin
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.StatusAlert
import com.example.ui.theme.StatusArmed
import com.example.ui.theme.rememberAppSoundPlayer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Identifies the 10 Cartoon, Comic Pop-Art, Anime, Pixel Arcade & Toon Mascot Lock Styles (IDs 181..190).
 */
fun Pin3DStyle.isCartoon10Style(): Boolean =
  this.category == PinStyleCategory.CARTOON_TOON_AND_COMIC_UI

/**
 * Returns vibrant dark-mode cartoon backdrop brushes for all 10 Cartoon PIN Lock Styles (IDs 181..190).
 */
fun getCartoonSurfaceBrush(style: Pin3DStyle): Brush {
  return when (style) {
    // 181. Comic Boom Pop-Art Toon
    Pin3DStyle.COMIC_BOOM_POP_ART_TOON -> Brush.verticalGradient(
      listOf(Color(0xFF1F0933), Color(0xFF120520), Color(0xFF280B3A))
    )
    // 182. Kawaii Cat Paw Boba Toon
    Pin3DStyle.KAWAII_CAT_PAW_BOBA_TOON -> Brush.verticalGradient(
      listOf(Color(0xFF231130), Color(0xFF150A21), Color(0xFF2B1438))
    )
    // 183. Retro 8-Bit Pixel Arcade Toon
    Pin3DStyle.RETRO_8BIT_PIXEL_ARCADE_TOON -> Brush.verticalGradient(
      listOf(Color(0xFF0B0926), Color(0xFF060516), Color(0xFF140E38))
    )
    // 184. 1930s Vintage Rubber-Hose Toon
    Pin3DStyle.RUBBER_HOSE_1930_VINTAGE_TOON -> Brush.radialGradient(
      listOf(Color(0xFF2B2218), Color(0xFF17120C), Color(0xFF0E0B07))
    )
    // 185. Sponge Bubble Ocean Toon
    Pin3DStyle.SPONGE_BUBBLE_OCEAN_TOON -> Brush.verticalGradient(
      listOf(Color(0xFF05263B), Color(0xFF031726), Color(0xFF06324D))
    )
    // 186. Anime Mecha Chibi Robot Toon
    Pin3DStyle.ANIME_MECHA_CHIBI_ROBOT_TOON -> Brush.verticalGradient(
      listOf(Color(0xFF101935), Color(0xFF080D1E), Color(0xFF1B1238))
    )
    // 187. Gravity Monster Munch Toon
    Pin3DStyle.GRAVITY_MONSTER_MUNCH_TOON -> Brush.verticalGradient(
      listOf(Color(0xFF1B0C2E), Color(0xFF0F061C), Color(0xFF13261C))
    )
    // 188. Candy Donut Sprinkle Toon
    Pin3DStyle.CANDY_DONUT_SPRINKLE_TOON -> Brush.verticalGradient(
      listOf(Color(0xFF2B0E26), Color(0xFF190717), Color(0xFF33122B))
    )
    // 189. Cartoon UFO Alien Abduction Toon
    Pin3DStyle.CARTOON_UFO_ALIEN_ABDUCTION_TOON -> Brush.verticalGradient(
      listOf(Color(0xFF071326), Color(0xFF040A17), Color(0xFF09222C))
    )
    // 190. Doodle Sketchbook Paper Toon
    Pin3DStyle.DOODLE_SKETCHBOOK_PAPER_TOON -> Brush.verticalGradient(
      listOf(Color(0xFF161B22), Color(0xFF0F1318), Color(0xFF1B222C))
    )
    else -> Brush.verticalGradient(listOf(Color(0xFF141824), Color(0xFF0A0D14)))
  }
}

/**
 * Draws the custom cartoon background illustrations (Halftone dots, Cat stars, Pixel blocks,
 * 1930s film strip, Ocean flower clouds, Anime speedlines, Monster slime drips, Candy sprinkles,
 * UFO tractor beam cone, or Notebook spiral rings & grid lines).
 */
fun DrawScope.drawCartoonBackground(style: Pin3DStyle) {
  val w = size.width
  val h = size.height
  val primary = Color(style.accentColorHex)
  val secondary = Color(style.secondaryAccentHex)

  when (style) {
    // 181. Halftone Pop-Art Dots + Action Speed Lines + Comic Panel Frame
    Pin3DStyle.COMIC_BOOM_POP_ART_TOON -> {
      val step = 22.dp.toPx()
      var row = 0
      var y = step * 0.6f
      while (y < h) {
        var x = if (row % 2 == 0) step * 0.6f else step * 1.1f
        while (x < w) {
          drawCircle(
            color = primary.copy(alpha = 0.14f),
            radius = 2.8.dp.toPx(),
            center = Offset(x, y)
          )
          x += step
        }
        y += step
        row++
      }
      // Radial comic action burst lines from center-top
      val burstCenter = Offset(w * 0.5f, h * 0.25f)
      for (i in 0 until 16) {
        val ang = (i * 22.5f) * (PI / 180f).toFloat()
        drawLine(
          color = secondary.copy(alpha = 0.13f),
          start = Offset(burstCenter.x + cos(ang) * (w * 0.18f), burstCenter.y + sin(ang) * (w * 0.18f)),
          end = Offset(burstCenter.x + cos(ang) * (w * 0.95f), burstCenter.y + sin(ang) * (w * 0.95f)),
          strokeWidth = 2.dp.toPx()
        )
      }
      // Thick comic book page border
      val pad = 8.dp.toPx()
      drawRect(
        color = Color.Black,
        topLeft = Offset(pad, pad),
        size = Size(w - pad * 2, h - pad * 2),
        style = Stroke(width = 3.dp.toPx())
      )
      drawRect(
        color = primary.copy(alpha = 0.55f),
        topLeft = Offset(pad + 3.dp.toPx(), pad + 3.dp.toPx()),
        size = Size(w - (pad + 3.dp.toPx()) * 2, h - (pad + 3.dp.toPx()) * 2),
        style = Stroke(width = 1.5.dp.toPx())
      )
    }

    // 182. Kawaii Twinkling Pastel Stars, Paw Prints & Bokeh Bubbles
    Pin3DStyle.KAWAII_CAT_PAW_BOBA_TOON -> {
      for (i in 0 until 14) {
        val cx = ((i * 67 + 19) % 92) / 100f * w
        val cy = ((i * 43 + 11) % 90) / 100f * h
        val rad = (4 + (i % 4) * 2).dp.toPx()
        drawCircle(
          color = if (i % 2 == 0) primary.copy(alpha = 0.16f) else secondary.copy(alpha = 0.16f),
          radius = rad,
          center = Offset(cx, cy)
        )
        // Little 4-point kawaii sparkle star
        if (i % 3 == 0) {
          drawLine(
            color = Color.White.copy(alpha = 0.45f),
            start = Offset(cx - rad * 1.4f, cy),
            end = Offset(cx + rad * 1.4f, cy),
            strokeWidth = 1.5.dp.toPx(),
            cap = StrokeCap.Round
          )
          drawLine(
            color = Color.White.copy(alpha = 0.45f),
            start = Offset(cx, cy - rad * 1.4f),
            end = Offset(cx, cy + rad * 1.4f),
            strokeWidth = 1.5.dp.toPx(),
            cap = StrokeCap.Round
          )
        }
      }
    }

    // 183. 8-Bit Pixel Dungeon Grid & Retro Brick Border
    Pin3DStyle.RETRO_8BIT_PIXEL_ARCADE_TOON -> {
      val grid = 20.dp.toPx()
      var gx = 0f
      while (gx <= w) {
        drawLine(primary.copy(alpha = 0.08f), Offset(gx, 0f), Offset(gx, h), 1.dp.toPx())
        gx += grid
      }
      var gy = 0f
      while (gy <= h) {
        drawLine(secondary.copy(alpha = 0.08f), Offset(0f, gy), Offset(w, gy), 1.dp.toPx())
        gy += grid
      }
      // Pixel stars
      for (s in 0 until 16) {
        val sx = ((s * 59 + 15) % 94) / 100f * w
        val sy = ((s * 37 + 9) % 90) / 100f * h
        val pSize = 3.5.dp.toPx()
        drawRect(
          color = if (s % 2 == 0) primary.copy(alpha = 0.55f) else secondary.copy(alpha = 0.55f),
          topLeft = Offset(sx, sy),
          size = Size(pSize, pSize)
        )
      }
    }

    // 184. 1930s Vintage Rubber-Hose Film Strip Sprockets & Spotlight Rays
    Pin3DStyle.RUBBER_HOSE_1930_VINTAGE_TOON -> {
      // Vintage theatrical spotlight cone
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(primary.copy(alpha = 0.22f), Color.Transparent),
          center = Offset(w * 0.5f, h * 0.35f),
          radius = w * 0.65f
        ),
        radius = w * 0.65f,
        center = Offset(w * 0.5f, h * 0.35f)
      )
      // Left & Right vintage film-strip sprocket holes
      val holeH = 10.dp.toPx()
      val holeW = 6.dp.toPx()
      val stepY = 22.dp.toPx()
      var fy = 12.dp.toPx()
      while (fy < h - 12.dp.toPx()) {
        drawRoundRect(
          color = primary.copy(alpha = 0.25f),
          topLeft = Offset(6.dp.toPx(), fy),
          size = Size(holeW, holeH),
          cornerRadius = CornerRadius(2.dp.toPx())
        )
        drawRoundRect(
          color = primary.copy(alpha = 0.25f),
          topLeft = Offset(w - 6.dp.toPx() - holeW, fy),
          size = Size(holeW, holeH),
          cornerRadius = CornerRadius(2.dp.toPx())
        )
        fy += stepY
      }
    }

    // 185. Undersea Cartoon Flower Clouds & Rising Glossy Bubbles
    Pin3DStyle.SPONGE_BUBBLE_OCEAN_TOON -> {
      for (b in 0 until 14) {
        val bx = ((b * 61 + 17) % 90) / 100f * w
        val by = ((b * 47 + 13) % 88) / 100f * h
        val br = (6 + (b % 4) * 4).dp.toPx()
        drawCircle(
          color = primary.copy(alpha = 0.22f),
          radius = br,
          center = Offset(bx, by),
          style = Stroke(width = 1.5.dp.toPx())
        )
        drawCircle(
          color = Color.White.copy(alpha = 0.45f),
          radius = br * 0.26f,
          center = Offset(bx - br * 0.35f, by - br * 0.35f)
        )
      }
    }

    // 186. Anime Mecha Cel-Shaded Speedlines & Tech Corner Frames
    Pin3DStyle.ANIME_MECHA_CHIBI_ROBOT_TOON -> {
      for (i in -3..3) {
        val xTop = w * 0.5f + i * (w * 0.14f)
        val xBot = w * 0.5f + i * (w * 0.26f)
        drawLine(
          color = primary.copy(alpha = 0.14f),
          start = Offset(xTop, 0f),
          end = Offset(xBot, h),
          strokeWidth = 2.dp.toPx()
        )
      }
    }

    // 187. Goofy Monster Neon Slime Drips at Top & Polka Spots
    Pin3DStyle.GRAVITY_MONSTER_MUNCH_TOON -> {
      val dripCount = 9
      val dripW = w / dripCount
      for (i in 0 until dripCount) {
        val dripH = (18 + (i * 13) % 28).dp.toPx()
        drawRoundRect(
          color = secondary.copy(alpha = 0.28f),
          topLeft = Offset(i * dripW + 2.dp.toPx(), -6.dp.toPx()),
          size = Size(dripW - 4.dp.toPx(), dripH),
          cornerRadius = CornerRadius(dripW / 2f)
        )
      }
      for (spot in 0 until 10) {
        val sx = ((spot * 73 + 21) % 88) / 100f * w
        val sy = ((spot * 53 + 29) % 85) / 100f * h
        drawCircle(
          color = primary.copy(alpha = 0.14f),
          radius = (8 + (spot % 3) * 4).dp.toPx(),
          center = Offset(sx, sy)
        )
      }
    }

    // 188. Sweet Candy Sprinkles & Frosting Waves
    Pin3DStyle.CANDY_DONUT_SPRINKLE_TOON -> {
      val sprinkleColors = listOf(
        Color(0xFFFF6B9D),
        Color(0xFF38BDF8),
        Color(0xFFFACC15),
        Color(0xFF4ADE80),
        Color(0xFFC084FC)
      )
      for (i in 0 until 22) {
        val sx = ((i * 53 + 11) % 92) / 100f * w
        val sy = ((i * 41 + 7) % 92) / 100f * h
        val ang = (i * 37f) * (PI / 180f).toFloat()
        val len = 6.dp.toPx()
        drawLine(
          color = sprinkleColors[i % sprinkleColors.size].copy(alpha = 0.42f),
          start = Offset(sx - cos(ang) * len, sy - sin(ang) * len),
          end = Offset(sx + cos(ang) * len, sy + sin(ang) * len),
          strokeWidth = 3.dp.toPx(),
          cap = StrokeCap.Round
        )
      }
    }

    // 189. UFO Alien Tractor Beam Cone Shining Down From Top Center
    Pin3DStyle.CARTOON_UFO_ALIEN_ABDUCTION_TOON -> {
      val beamPath = Path().apply {
        moveTo(w * 0.36f, h * 0.14f)
        lineTo(w * 0.64f, h * 0.14f)
        lineTo(w * 0.96f, h * 0.96f)
        lineTo(w * 0.04f, h * 0.96f)
        close()
      }
      drawPath(
        path = beamPath,
        brush = Brush.verticalGradient(
          listOf(
            primary.copy(alpha = 0.30f),
            secondary.copy(alpha = 0.14f),
            Color.Transparent
          )
        )
      )
      // Tractor beam rings
      for (r in 1..4) {
        val ry = h * (0.25f + r * 0.16f)
        val rw = w * (0.32f + r * 0.12f)
        drawOval(
          color = primary.copy(alpha = 0.25f),
          topLeft = Offset((w - rw) / 2f, ry - 8.dp.toPx()),
          size = Size(rw, 16.dp.toPx()),
          style = Stroke(width = 1.5.dp.toPx())
        )
      }
    }

    // 190. Notebook Doodle Sketchpad Rules, Red Margin Line & Spiral Rings
    Pin3DStyle.DOODLE_SKETCHBOOK_PAPER_TOON -> {
      val lineStep = 24.dp.toPx()
      var ly = lineStep
      while (ly < h) {
        drawLine(
          color = Color(0xFF38BDF8).copy(alpha = 0.16f),
          start = Offset(0f, ly),
          end = Offset(w, ly),
          strokeWidth = 1.dp.toPx()
        )
        ly += lineStep
      }
      // Vertical notebook red margin line on left
      val marginX = 24.dp.toPx()
      drawLine(
        color = Color(0xFFF43F5E).copy(alpha = 0.45f),
        start = Offset(marginX, 0f),
        end = Offset(marginX, h),
        strokeWidth = 1.5.dp.toPx()
      )
      // Spiral binder holes along left edge
      var hy = 18.dp.toPx()
      while (hy < h - 14.dp.toPx()) {
        drawCircle(
          color = Color(0xFF090C10),
          radius = 4.dp.toPx(),
          center = Offset(10.dp.toPx(), hy)
        )
        drawCircle(
          color = primary.copy(alpha = 0.55f),
          radius = 4.dp.toPx(),
          center = Offset(10.dp.toPx(), hy),
          style = Stroke(width = 1.2.dp.toPx())
        )
        hy += 28.dp.toPx()
      }
    }

    else -> {}
  }
}

/**
 * Renders the interactive Cartoon Mascot Header + Comic/Toon Speech Bubble + Animated Cartoon PIN Indicators
 * for all 10 Cartoon Lock Styles (IDs 181..190).
 */
@Composable
fun CartoonLockHeroHeader(
  style: Pin3DStyle,
  enteredPin: String,
  expectedPinLength: Int,
  isError: Boolean,
  isSuccess: Boolean,
  unlockKeyProgress: Float,
  onCycleStyle: (() -> Unit)?,
  modifier: Modifier = Modifier
) {
  val primary = Color(style.accentColorHex)
  val secondary = Color(style.secondaryAccentHex)
  val totalSlots = expectedPinLength.coerceAtLeast(enteredPin.length).coerceIn(4, 8)

  val isRobolectric = remember { Build.FINGERPRINT.equals("robolectric", ignoreCase = true) }
  val bobOffset: Float = if (isRobolectric) {
    0f
  } else {
    val infinite = rememberInfiniteTransition(label = "cartoon_mascot_idle")
    val animBob by infinite.animateFloat(
      initialValue = -3f,
      targetValue = 3f,
      animationSpec = infiniteRepeatable(
        animation = tween(1100, easing = FastOutSlowInEasing),
        repeatMode = RepeatMode.Reverse
      ),
      label = "mascot_bob"
    )
    animBob
  }

  val comicCallout = when (style) {
    Pin3DStyle.COMIC_BOOM_POP_ART_TOON -> if (isError) "ZAP!! WRONG CODE!" else if (isSuccess) "POW!! UNLOCKED!" else "BAM! ENTER SECRET PIN!"
    Pin3DStyle.KAWAII_CAT_PAW_BOBA_TOON -> if (isError) "Mew?! Wrong Paw Code~" else if (isSuccess) "Purr-fect! Unlocked~" else "Nyaa~ Tap Cat Paws!"
    Pin3DStyle.RETRO_8BIT_PIXEL_ARCADE_TOON -> if (isError) "GAME OVER! TRY AGAIN" else if (isSuccess) "STAGE CLEAR! +9999 XP" else "INSERT 4-DIGIT COIN!"
    Pin3DStyle.RUBBER_HOSE_1930_VINTAGE_TOON -> if (isError) "Golly! Wrong Combo!" else if (isSuccess) "Hot Dog! Open Sesame!" else "1930s Toon Safe Co."
    Pin3DStyle.SPONGE_BUBBLE_OCEAN_TOON -> if (isError) "Barnacles! Pop Again!" else if (isSuccess) "Bubble Party Unlocked!" else "Pop the Secret Bubbles!"
    Pin3DStyle.ANIME_MECHA_CHIBI_ROBOT_TOON -> if (isError) "ALERT! PILOTS REJECTED" else if (isSuccess) "MECHA CORE LAUNCH!" else "CHIBI-01 • SYNC PIN"
    Pin3DStyle.GRAVITY_MONSTER_MUNCH_TOON -> if (isError) "BLEGH! SOUR NUMBERS!" else if (isSuccess) "YUM! BELLY FULL!" else "FEED ME ${expectedPinLength} NUMBERS! NOM!"
    Pin3DStyle.CANDY_DONUT_SPRINKLE_TOON -> if (isError) "Oops! Burnt Frosting!" else if (isSuccess) "Sweet! Sugar Vault Open!" else "Sprinkle Your Secret PIN!"
    Pin3DStyle.CARTOON_UFO_ALIEN_ABDUCTION_TOON -> if (isError) "BEEP! BEAM INTERRUPTED" else if (isSuccess) "ABDUCTION COMPLETE!" else "BEAM UP YOUR SECRET PIN!"
    Pin3DStyle.DOODLE_SKETCHBOOK_PAPER_TOON -> if (isError) "Scribble Error! Erase!" else if (isSuccess) "A+ Top Secret Verified!" else "Sketchbook Secret Code ✏️"
    else -> "Cartoon PIN Lock"
  }

  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 8.dp, vertical = 4.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    // Top Cartoon Style Pill + Change Style button
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier
          .clip(RoundedCornerShape(50))
          .background(Color.Black.copy(alpha = 0.78f))
          .border(2.dp, primary, RoundedCornerShape(50))
          .then(if (onCycleStyle != null) Modifier.clickable { onCycleStyle() } else Modifier)
          .padding(horizontal = 12.dp, vertical = 4.dp)
      ) {
        Text(
          text = style.studioCardLabel,
          style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Black,
            fontSize = 10.5.sp,
            letterSpacing = 0.6.sp
          ),
          color = primary
        )
      }

      if (onCycleStyle != null) {
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(secondary.copy(alpha = 0.22f))
            .border(1.5.dp, secondary, RoundedCornerShape(50))
            .clickable { onCycleStyle() }
            .padding(horizontal = 10.dp, vertical = 4.dp)
            .testTag("btn_cycle_3d_pin_style")
        ) {
          Text(
            text = "NEXT TOON ★",
            style = MaterialTheme.typography.labelSmall.copy(
              fontWeight = FontWeight.Black,
              fontSize = 10.sp
            ),
            color = Color.White
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(6.dp))

    // Custom Illustrated Cartoon Mascot Stage + Speech Bubble
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(104.dp),
      contentAlignment = Alignment.Center
    ) {
      Canvas(
        modifier = Modifier
          .size(116.dp, 98.dp)
          .graphicsLayer { translationY = bobOffset }
          .testTag("canvas_3d_pin_stage_${style.storageKey}")
      ) {
        drawCartoonMascotCharacter(
          style = style,
          primary = primary,
          secondary = secondary,
          enteredCount = enteredPin.length,
          expectedLength = expectedPinLength,
          isError = isError,
          isSuccess = isSuccess
        )
      }

      if (isSuccess && unlockKeyProgress > 0f) {
        Canvas(
          modifier = Modifier
            .fillMaxSize()
            .testTag("canvas_pin_unlock_key_animation")
        ) {
          drawCircle(
            color = primary.copy(alpha = (1f - unlockKeyProgress) * 0.45f),
            radius = size.minDimension * 0.45f * unlockKeyProgress,
            style = Stroke(width = 4.dp.toPx())
          )
        }
      }
    }

    // Comic Speech Bubble Banner
    Box(
      modifier = Modifier
        .clip(RoundedCornerShape(14.dp))
        .background(
          when {
            isError -> StatusAlert.copy(alpha = 0.28f)
            isSuccess -> StatusArmed.copy(alpha = 0.28f)
            else -> Color(0xFF0E1320).copy(alpha = 0.92f)
          }
        )
        .border(
          width = 2.2.dp,
          color = when {
            isError -> StatusAlert
            isSuccess -> StatusArmed
            else -> primary
          },
          shape = RoundedCornerShape(14.dp)
        )
        .padding(horizontal = 14.dp, vertical = 4.dp)
    ) {
      Text(
        text = comicCallout,
        style = MaterialTheme.typography.labelMedium.copy(
          fontWeight = FontWeight.Black,
          fontSize = 11.5.sp,
          letterSpacing = 0.6.sp,
          fontFamily = if (style == Pin3DStyle.RETRO_8BIT_PIXEL_ARCADE_TOON || style == Pin3DStyle.DOODLE_SKETCHBOOK_PAPER_TOON) {
            FontFamily.Monospace
          } else {
            FontFamily.SansSerif
          }
        ),
        color = Color.White,
        textAlign = TextAlign.Center
      )
    }

    Spacer(modifier = Modifier.height(8.dp))

    // Cartoon Style-Specific PIN Indicator Tokens
    Row(
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.testTag("pin_indicator_3d_slots")
    ) {
      for (i in 0 until totalSlots) {
        val isFilled = i < enteredPin.length
        CartoonPinSlotToken(
          style = style,
          slotIndex = i,
          isFilled = isFilled,
          primary = primary,
          secondary = secondary
        )
      }
    }
  }
}

/**
 * Draws the 10 distinct Cartoon Mascots on the Hero Stage Canvas!
 */
fun DrawScope.drawCartoonMascotCharacter(
  style: Pin3DStyle,
  primary: Color,
  secondary: Color,
  enteredCount: Int,
  expectedLength: Int,
  isError: Boolean,
  isSuccess: Boolean
) {
  val cx = size.width / 2f
  val cy = size.height / 2f
  val r = size.minDimension * 0.42f

  when (style) {
    // 181. Comic Superhero Starburst Shield & Masked Hero Eyes
    Pin3DStyle.COMIC_BOOM_POP_ART_TOON -> {
      // 12-point jagged comic explosion polygon
      val burst = Path()
      val pts = 16
      for (i in 0 until pts) {
        val ang = (i * 360f / pts) * (PI / 180f).toFloat()
        val rad = if (i % 2 == 0) r * 1.15f else r * 0.74f
        val px = cx + cos(ang) * rad
        val py = cy + sin(ang) * rad
        if (i == 0) burst.moveTo(px, py) else burst.lineTo(px, py)
      }
      burst.close()
      drawPath(burst, color = Color.Black)
      drawPath(burst, color = secondary)
      drawPath(burst, color = Color.Black, style = Stroke(width = 3.dp.toPx(), join = StrokeJoin.Round))

      // Superhero mask domino
      val maskW = r * 1.25f
      val maskH = r * 0.56f
      drawRoundRect(
        color = Color(0xFF111827),
        topLeft = Offset(cx - maskW / 2f, cy - maskH / 2f),
        size = Size(maskW, maskH),
        cornerRadius = CornerRadius(maskH / 2f)
      )
      drawRoundRect(
        color = primary,
        topLeft = Offset(cx - maskW / 2f, cy - maskH / 2f),
        size = Size(maskW, maskH),
        cornerRadius = CornerRadius(maskH / 2f),
        style = Stroke(width = 2.5.dp.toPx())
      )
      // Expressive angular comic hero eyes
      val eyeOffset = r * 0.30f
      drawCircle(Color.White, radius = r * 0.16f, center = Offset(cx - eyeOffset, cy))
      drawCircle(Color.White, radius = r * 0.16f, center = Offset(cx + eyeOffset, cy))
    }

    // 182. Cute Kawaii Neko Cat Face with Pointy Ears, Whiskers & Paws
    Pin3DStyle.KAWAII_CAT_PAW_BOBA_TOON -> {
      // Left & Right pointy cat ears
      val leftEar = Path().apply {
        moveTo(cx - r * 0.78f, cy - r * 0.15f)
        lineTo(cx - r * 0.92f, cy - r * 0.95f)
        lineTo(cx - r * 0.22f, cy - r * 0.65f)
        close()
      }
      val rightEar = Path().apply {
        moveTo(cx + r * 0.78f, cy - r * 0.15f)
        lineTo(cx + r * 0.92f, cy - r * 0.95f)
        lineTo(cx + r * 0.22f, cy - r * 0.65f)
        close()
      }
      drawPath(leftEar, Color(0xFFFFF1F5))
      drawPath(leftEar, Color.Black, style = Stroke(width = 2.8.dp.toPx()))
      drawPath(rightEar, Color(0xFFFFF1F5))
      drawPath(rightEar, Color.Black, style = Stroke(width = 2.8.dp.toPx()))

      // Main chubby cat head
      drawOval(
        color = Color(0xFFFFF1F5),
        topLeft = Offset(cx - r * 0.90f, cy - r * 0.68f),
        size = Size(r * 1.80f, r * 1.42f)
      )
      drawOval(
        color = Color.Black,
        topLeft = Offset(cx - r * 0.90f, cy - r * 0.68f),
        size = Size(r * 1.80f, r * 1.42f),
        style = Stroke(width = 2.8.dp.toPx())
      )
      // Rosy pink cheeks
      drawOval(
        color = primary.copy(alpha = 0.65f),
        topLeft = Offset(cx - r * 0.72f, cy + r * 0.02f),
        size = Size(r * 0.32f, r * 0.18f)
      )
      drawOval(
        color = primary.copy(alpha = 0.65f),
        topLeft = Offset(cx + r * 0.40f, cy + r * 0.02f),
        size = Size(r * 0.32f, r * 0.18f)
      )
      // Eyes (wink when typing!)
      if (enteredCount > 0 && !isError) {
        // Happy curved anime arc eyes ^ ^
        drawArc(
          color = Color(0xFF1F122B),
          startAngle = 200f,
          sweepAngle = 140f,
          useCenter = false,
          topLeft = Offset(cx - r * 0.56f, cy - r * 0.25f),
          size = Size(r * 0.34f, r * 0.28f),
          style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
        )
        drawArc(
          color = Color(0xFF1F122B),
          startAngle = 200f,
          sweepAngle = 140f,
          useCenter = false,
          topLeft = Offset(cx + r * 0.22f, cy - r * 0.25f),
          size = Size(r * 0.34f, r * 0.28f),
          style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
        )
      } else {
        drawCircle(Color(0xFF1F122B), radius = r * 0.14f, center = Offset(cx - r * 0.38f, cy - r * 0.10f))
        drawCircle(Color.White, radius = r * 0.05f, center = Offset(cx - r * 0.42f, cy - r * 0.14f))
        drawCircle(Color(0xFF1F122B), radius = r * 0.14f, center = Offset(cx + r * 0.38f, cy - r * 0.10f))
        drawCircle(Color.White, radius = r * 0.05f, center = Offset(cx + r * 0.34f, cy - r * 0.14f))
      }
      // Cute 'w' cat mouth
      drawCircle(primary, radius = 3.dp.toPx(), center = Offset(cx, cy + r * 0.05f))
    }

    // 183. 8-Bit Retro Pixel Arcade Monster / Invader Sprite
    Pin3DStyle.RETRO_8BIT_PIXEL_ARCADE_TOON -> {
      val rows = listOf(
        "  █     █  ",
        "   █   █   ",
        "  ███████  ",
        " ██ ███ ██ ",
        "███████████",
        "█ ███████ █",
        "█ █     █ █",
        "   ██ ██   "
      )
      val pxSize = (r * 0.19f)
      val startX = cx - (11 * pxSize) / 2f
      val startY = cy - (8 * pxSize) / 2f
      rows.forEachIndexed { rIdx, line ->
        line.forEachIndexed { cIdx, ch ->
          if (ch == '█') {
            drawRect(
              color = if (isError) StatusAlert else if (rIdx < 3) secondary else primary,
              topLeft = Offset(startX + cIdx * pxSize, startY + rIdx * pxSize),
              size = Size(pxSize * 0.95f, pxSize * 0.95f)
            )
          }
        }
      }
    }

    // 184. 1930s Vintage Pie-Eyed Smiling Cartoon Safe Character
    Pin3DStyle.RUBBER_HOSE_1930_VINTAGE_TOON -> {
      val boxW = r * 1.65f
      val boxH = r * 1.45f
      drawRoundRect(
        color = primary,
        topLeft = Offset(cx - boxW / 2f, cy - boxH / 2f),
        size = Size(boxW, boxH),
        cornerRadius = CornerRadius(14.dp.toPx())
      )
      drawRoundRect(
        color = Color.Black,
        topLeft = Offset(cx - boxW / 2f, cy - boxH / 2f),
        size = Size(boxW, boxH),
        cornerRadius = CornerRadius(14.dp.toPx()),
        style = Stroke(width = 3.dp.toPx())
      )
      // Classic 1930s tall oval eyes with pie-cut triangles
      listOf(-0.28f, 0.28f).forEach { xMul ->
        val ex = cx + r * xMul
        val ey = cy - r * 0.14f
        drawOval(
          color = Color.White,
          topLeft = Offset(ex - r * 0.18f, ey - r * 0.28f),
          size = Size(r * 0.36f, r * 0.52f)
        )
        drawOval(
          color = Color.Black,
          topLeft = Offset(ex - r * 0.18f, ey - r * 0.28f),
          size = Size(r * 0.36f, r * 0.52f),
          style = Stroke(width = 2.dp.toPx())
        )
        drawArc(
          color = Color.Black,
          startAngle = 35f,
          sweepAngle = 290f,
          useCenter = true,
          topLeft = Offset(ex - r * 0.10f, ey - r * 0.16f),
          size = Size(r * 0.20f, r * 0.32f)
        )
      }
      // Big vintage cartoon smile
      drawArc(
        color = Color.Black,
        startAngle = 15f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(cx - r * 0.45f, cy + r * 0.05f),
        size = Size(r * 0.90f, r * 0.45f),
        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
      )
    }

    // 185. Sponge Ocean Glossy Cartoon Jellyfish / Sea Buddy
    Pin3DStyle.SPONGE_BUBBLE_OCEAN_TOON -> {
      // Wavy tentacles
      for (t in -2..2) {
        val tx = cx + t * (r * 0.28f)
        drawLine(
          color = secondary,
          start = Offset(tx, cy + r * 0.1f),
          end = Offset(tx + (t * 4).dp.toPx(), cy + r * 0.85f),
          strokeWidth = 3.5.dp.toPx(),
          cap = StrokeCap.Round
        )
      }
      // Jellyfish dome
      drawArc(
        color = primary,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(cx - r * 0.95f, cy - r * 0.78f),
        size = Size(r * 1.90f, r * 1.50f)
      )
      drawArc(
        color = Color.Black,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(cx - r * 0.95f, cy - r * 0.78f),
        size = Size(r * 1.90f, r * 1.50f),
        style = Stroke(width = 2.8.dp.toPx())
      )
      // Big bubbly cartoon eyes
      drawCircle(Color.White, radius = r * 0.22f, center = Offset(cx - r * 0.26f, cy - r * 0.22f))
      drawCircle(Color.White, radius = r * 0.22f, center = Offset(cx + r * 0.26f, cy - r * 0.22f))
      drawCircle(Color(0xFF05263B), radius = r * 0.10f, center = Offset(cx - r * 0.24f, cy - r * 0.22f))
      drawCircle(Color(0xFF05263B), radius = r * 0.10f, center = Offset(cx + r * 0.24f, cy - r * 0.22f))
    }

    // 186. Chibi Anime Mecha Gundam Head with Golden V-Fin Antenna
    Pin3DStyle.ANIME_MECHA_CHIBI_ROBOT_TOON -> {
      // Helmet dome
      drawRoundRect(
        color = Color(0xFFE2E8F0),
        topLeft = Offset(cx - r * 0.85f, cy - r * 0.65f),
        size = Size(r * 1.70f, r * 1.35f),
        cornerRadius = CornerRadius(16.dp.toPx())
      )
      drawRoundRect(
        color = Color.Black,
        topLeft = Offset(cx - r * 0.85f, cy - r * 0.65f),
        size = Size(r * 1.70f, r * 1.35f),
        cornerRadius = CornerRadius(16.dp.toPx()),
        style = Stroke(width = 2.8.dp.toPx())
      )
      // Dark visor slit with glowing chibi eyes
      drawRoundRect(
        color = Color(0xFF090D16),
        topLeft = Offset(cx - r * 0.68f, cy - r * 0.24f),
        size = Size(r * 1.36f, r * 0.50f),
        cornerRadius = CornerRadius(8.dp.toPx())
      )
      drawCircle(primary, radius = r * 0.14f, center = Offset(cx - r * 0.32f, cy))
      drawCircle(primary, radius = r * 0.14f, center = Offset(cx + r * 0.32f, cy))
      // Iconic Golden V-Fin Crest on Forehead
      val vFin = Path().apply {
        moveTo(cx, cy - r * 0.32f)
        lineTo(cx - r * 0.95f, cy - r * 0.95f)
        lineTo(cx - r * 0.55f, cy - r * 0.45f)
        lineTo(cx, cy - r * 0.56f)
        lineTo(cx + r * 0.55f, cy - r * 0.45f)
        lineTo(cx + r * 0.95f, cy - r * 0.95f)
        close()
      }
      drawPath(vFin, secondary)
      drawPath(vFin, Color.Black, style = Stroke(width = 2.dp.toPx()))
    }

    // 187. Goofy Cartoon Monster That Chomps Numbers
    Pin3DStyle.GRAVITY_MONSTER_MUNCH_TOON -> {
      // Left & Right curved monster horns
      drawCircle(secondary, radius = r * 0.26f, center = Offset(cx - r * 0.68f, cy - r * 0.68f))
      drawCircle(secondary, radius = r * 0.26f, center = Offset(cx + r * 0.68f, cy - r * 0.68f))
      // Fuzzy purple-lime monster body
      drawRoundRect(
        color = primary,
        topLeft = Offset(cx - r * 0.92f, cy - r * 0.65f),
        size = Size(r * 1.84f, r * 1.45f),
        cornerRadius = CornerRadius(22.dp.toPx())
      )
      drawRoundRect(
        color = Color.Black,
        topLeft = Offset(cx - r * 0.92f, cy - r * 0.65f),
        size = Size(r * 1.84f, r * 1.45f),
        cornerRadius = CornerRadius(22.dp.toPx()),
        style = Stroke(width = 3.dp.toPx())
      )
      // Giant central cyclops eye
      drawCircle(Color.White, radius = r * 0.32f, center = Offset(cx, cy - r * 0.24f))
      drawCircle(Color.Black, radius = r * 0.32f, center = Offset(cx, cy - r * 0.24f), style = Stroke(width = 2.2.dp.toPx()))
      drawCircle(Color(0xFF10B981), radius = r * 0.15f, center = Offset(cx, cy - r * 0.24f))
      drawCircle(Color.Black, radius = r * 0.07f, center = Offset(cx, cy - r * 0.24f))
      // Big chomping mouth with triangular cartoon teeth
      val mouthH = if (enteredCount % 2 == 1) r * 0.44f else r * 0.30f
      drawRoundRect(
        color = Color(0xFF1F091D),
        topLeft = Offset(cx - r * 0.62f, cy + r * 0.18f),
        size = Size(r * 1.24f, mouthH),
        cornerRadius = CornerRadius(8.dp.toPx())
      )
      for (tooth in -2..2) {
        val tx = cx + tooth * (r * 0.22f)
        drawRect(
          color = Color.White,
          topLeft = Offset(tx - 4.dp.toPx(), cy + r * 0.18f),
          size = Size(8.dp.toPx(), 7.dp.toPx())
        )
      }
    }

    // 188. Smiling Pink Frosted Donut Mascot with Sprinkles
    Pin3DStyle.CANDY_DONUT_SPRINKLE_TOON -> {
      // Golden dough ring
      drawCircle(Color(0xFFFBBF24), radius = r * 0.88f, center = Offset(cx, cy))
      // Pink strawberry icing ring
      drawCircle(primary, radius = r * 0.76f, center = Offset(cx, cy))
      drawCircle(Color.Black, radius = r * 0.88f, center = Offset(cx, cy), style = Stroke(width = 2.8.dp.toPx()))
      // Donut center hole
      drawCircle(Color(0xFF2B0E26), radius = r * 0.26f, center = Offset(cx, cy))
      drawCircle(Color.Black, radius = r * 0.26f, center = Offset(cx, cy), style = Stroke(width = 2.4.dp.toPx()))
      // Cute cartoon eyes on top icing
      drawCircle(Color.Black, radius = r * 0.09f, center = Offset(cx - r * 0.36f, cy - r * 0.36f))
      drawCircle(Color.Black, radius = r * 0.09f, center = Offset(cx + r * 0.36f, cy - r * 0.36f))
      drawCircle(Color.White, radius = r * 0.03f, center = Offset(cx - r * 0.38f, cy - r * 0.38f))
      drawCircle(Color.White, radius = r * 0.03f, center = Offset(cx + r * 0.34f, cy - r * 0.38f))
    }

    // 189. Cartoon Flying Saucer UFO & 3-Eyed Green Alien
    Pin3DStyle.CARTOON_UFO_ALIEN_ABDUCTION_TOON -> {
      // Glass dome
      drawArc(
        color = secondary.copy(alpha = 0.55f),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(cx - r * 0.62f, cy - r * 0.72f),
        size = Size(r * 1.24f, r * 1.10f)
      )
      drawArc(
        color = Color.White,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(cx - r * 0.62f, cy - r * 0.72f),
        size = Size(r * 1.24f, r * 1.10f),
        style = Stroke(width = 2.2.dp.toPx())
      )
      // Little green alien inside dome with 3 eyes
      drawCircle(primary, radius = r * 0.28f, center = Offset(cx, cy - r * 0.28f))
      listOf(-0.12f, 0f, 0.12f).forEach { eOff ->
        drawCircle(Color.White, radius = 3.2.dp.toPx(), center = Offset(cx + r * eOff, cy - r * 0.32f))
        drawCircle(Color.Black, radius = 1.5.dp.toPx(), center = Offset(cx + r * eOff, cy - r * 0.32f))
      }
      // Metallic UFO saucer disc
      drawOval(
        color = Color(0xFF94A3B8),
        topLeft = Offset(cx - r * 1.15f, cy - r * 0.22f),
        size = Size(r * 2.30f, r * 0.56f)
      )
      drawOval(
        color = Color.Black,
        topLeft = Offset(cx - r * 1.15f, cy - r * 0.22f),
        size = Size(r * 2.30f, r * 0.56f),
        style = Stroke(width = 2.8.dp.toPx())
      )
      // Saucer rim lights
      for (l in -2..2) {
        val lx = cx + l * (r * 0.38f)
        drawCircle(
          color = if ((l + enteredCount) % 2 == 0) primary else Color(0xFFFACC15),
          radius = 4.dp.toPx(),
          center = Offset(lx, cy + r * 0.06f)
        )
      }
    }

    // 190. Hand-Drawn Notebook Doodle Padlock Character with Stick-Arms
    Pin3DStyle.DOODLE_SKETCHBOOK_PAPER_TOON -> {
      // Shackle
      drawArc(
        color = primary,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(cx - r * 0.45f, cy - r * 0.85f),
        size = Size(r * 0.90f, r * 0.85f),
        style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
      )
      // Sketchy crooked lock body
      rotate(-3f, pivot = Offset(cx, cy)) {
        drawRoundRect(
          color = Color(0xFF1E2631),
          topLeft = Offset(cx - r * 0.68f, cy - r * 0.35f),
          size = Size(r * 1.36f, r * 1.05f),
          cornerRadius = CornerRadius(10.dp.toPx())
        )
        drawRoundRect(
          color = secondary,
          topLeft = Offset(cx - r * 0.68f, cy - r * 0.35f),
          size = Size(r * 1.36f, r * 1.05f),
          cornerRadius = CornerRadius(10.dp.toPx()),
          style = Stroke(width = 2.8.dp.toPx())
        )
        // Doodle googly eyes & grin
        drawCircle(Color.White, radius = r * 0.16f, center = Offset(cx - r * 0.24f, cy - r * 0.02f))
        drawCircle(Color.White, radius = r * 0.16f, center = Offset(cx + r * 0.24f, cy - r * 0.02f))
        drawCircle(Color.Black, radius = r * 0.07f, center = Offset(cx - r * 0.22f, cy - r * 0.02f))
        drawCircle(Color.Black, radius = r * 0.07f, center = Offset(cx + r * 0.26f, cy - r * 0.02f))
        drawArc(
          color = primary,
          startAngle = 20f,
          sweepAngle = 140f,
          useCenter = false,
          topLeft = Offset(cx - r * 0.30f, cy + r * 0.15f),
          size = Size(r * 0.60f, r * 0.32f),
          style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
        )
      }
    }

    else -> {}
  }
}

/**
 * Renders the custom Cartoon PIN Indicator Slot Token for each of the 10 Cartoon Styles.
 */
@Composable
private fun CartoonPinSlotToken(
  style: Pin3DStyle,
  slotIndex: Int,
  isFilled: Boolean,
  primary: Color,
  secondary: Color
) {
  val scale by animateFloatAsState(
    targetValue = if (isFilled) 1.18f else 1f,
    animationSpec = spring(dampingRatio = 0.45f, stiffness = 500f),
    label = "cartoon_slot_bounce"
  )

  val tokenSymbol = when (style) {
    Pin3DStyle.COMIC_BOOM_POP_ART_TOON -> if (isFilled) "★" else "☆"
    Pin3DStyle.KAWAII_CAT_PAW_BOBA_TOON -> if (isFilled) "🐾" else "○"
    Pin3DStyle.RETRO_8BIT_PIXEL_ARCADE_TOON -> if (isFilled) "♥" else "♡"
    Pin3DStyle.RUBBER_HOSE_1930_VINTAGE_TOON -> if (isFilled) "●" else "◌"
    Pin3DStyle.SPONGE_BUBBLE_OCEAN_TOON -> if (isFilled) "🫧" else "○"
    Pin3DStyle.ANIME_MECHA_CHIBI_ROBOT_TOON -> if (isFilled) "⚡" else "▫"
    Pin3DStyle.GRAVITY_MONSTER_MUNCH_TOON -> if (isFilled) "🍬" else "○"
    Pin3DStyle.CANDY_DONUT_SPRINKLE_TOON -> if (isFilled) "🍩" else "○"
    Pin3DStyle.CARTOON_UFO_ALIEN_ABDUCTION_TOON -> if (isFilled) "🪐" else "·"
    Pin3DStyle.DOODLE_SKETCHBOOK_PAPER_TOON -> if (isFilled) "✓" else "□"
    else -> if (isFilled) "●" else "○"
  }

  Box(
    modifier = Modifier
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      }
      .size(28.dp)
      .clip(
        if (style == Pin3DStyle.RETRO_8BIT_PIXEL_ARCADE_TOON || style == Pin3DStyle.DOODLE_SKETCHBOOK_PAPER_TOON) {
          RoundedCornerShape(6.dp)
        } else {
          CircleShape
        }
      )
      .background(
        if (isFilled) primary.copy(alpha = 0.30f) else Color.Black.copy(alpha = 0.45f)
      )
      .border(
        width = if (isFilled) 2.2.dp else 1.4.dp,
        color = if (isFilled) primary else secondary.copy(alpha = 0.55f),
        shape = if (style == Pin3DStyle.RETRO_8BIT_PIXEL_ARCADE_TOON || style == Pin3DStyle.DOODLE_SKETCHBOOK_PAPER_TOON) {
          RoundedCornerShape(6.dp)
        } else {
          CircleShape
        }
      ),
    contentAlignment = Alignment.Center
  ) {
    Text(
      text = tokenSymbol,
      style = MaterialTheme.typography.labelMedium.copy(
        fontWeight = FontWeight.Black,
        fontSize = 12.sp
      ),
      color = if (isFilled) Color.White else secondary.copy(alpha = 0.65f)
    )
  }
}

/**
 * Dispatches to 6 distinct, playful Cartoon Keypad Layouts so the 10 Cartoon Lock Styles
 * look and feel genuinely different!
 */
@Composable
fun CartoonPinKeypad(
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
  when (style) {
    // 1. Kawaii Cat Paw Pad Keypad (Each key has 3 cute toe-beans + central paw cushion!)
    Pin3DStyle.KAWAII_CAT_PAW_BOBA_TOON -> {
      CatPawCartoonKeypad(
        orderedDigits = orderedDigits,
        primary = accentColor,
        secondary = secondaryColor,
        enabled = enabled,
        onDigitPress = onDigitPress,
        onBackspace = onBackspace,
        confirmAction = confirmAction
      )
    }

    // 2. Retro 8-Bit Arcade 2x5 Cartridge & Gameboy Pad
    Pin3DStyle.RETRO_8BIT_PIXEL_ARCADE_TOON -> {
      Retro8BitArcadeCartoonKeypad(
        orderedDigits = orderedDigits,
        primary = accentColor,
        secondary = secondaryColor,
        enabled = enabled,
        onDigitPress = onDigitPress,
        onBackspace = onBackspace,
        confirmAction = confirmAction
      )
    }

    // 3. 1930s Vintage Rubber-Hose Circular Toon Wheel
    Pin3DStyle.RUBBER_HOSE_1930_VINTAGE_TOON -> {
      Vintage1930sToonWheelKeypad(
        orderedDigits = orderedDigits,
        primary = accentColor,
        secondary = secondaryColor,
        enabled = enabled,
        onDigitPress = onDigitPress,
        onBackspace = onBackspace,
        confirmAction = confirmAction
      )
    }

    // 4. Chibi Mecha Left/Right Split Wing Pods
    Pin3DStyle.ANIME_MECHA_CHIBI_ROBOT_TOON -> {
      ChibiMechaSplitWingKeypad(
        orderedDigits = orderedDigits,
        primary = accentColor,
        secondary = secondaryColor,
        enabled = enabled,
        onDigitPress = onDigitPress,
        onBackspace = onBackspace,
        confirmAction = confirmAction
      )
    }

    // 5. Alien UFO Tractor-Beam Pyramid Tiered Keypad (1, 2-3, 4-5-6, 7-8-9-0)
    Pin3DStyle.CARTOON_UFO_ALIEN_ABDUCTION_TOON -> {
      UfoTractorBeamPyramidKeypad(
        orderedDigits = orderedDigits,
        primary = accentColor,
        secondary = secondaryColor,
        enabled = enabled,
        onDigitPress = onDigitPress,
        onBackspace = onBackspace,
        confirmAction = confirmAction
      )
    }

    // 6. Expressive Comic Pop-Art, Ocean Bubble, Monster Teeth, Candy Donut & Notebook Sticky-Note Keypads
    else -> {
      ExpressiveThemedCartoonGridKeypad(
        style = style,
        orderedDigits = orderedDigits,
        primary = accentColor,
        secondary = secondaryColor,
        enabled = enabled,
        onDigitPress = onDigitPress,
        onBackspace = onBackspace,
        confirmAction = confirmAction
      )
    }
  }
}

/**
 * Layout 1: Kawaii Cat Paw Pad Keypad (ID 182)
 */
@Composable
private fun CatPawCartoonKeypad(
  orderedDigits: List<String>,
  primary: Color,
  secondary: Color,
  enabled: Boolean,
  onDigitPress: (String) -> Unit,
  onBackspace: () -> Unit,
  confirmAction: () -> Unit
) {
  val rows = listOf(
    orderedDigits.subList(0, 3),
    orderedDigits.subList(3, 6),
    orderedDigits.subList(6, 9)
  )
  Column(
    modifier = Modifier.fillMaxWidth(),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(9.dp)
  ) {
    rows.forEach { rDigits ->
      Row(
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        rDigits.forEach { d ->
          CatPawDigitKey(
            digit = d,
            primary = primary,
            secondary = secondary,
            enabled = enabled,
            onClick = { onDigitPress(d) }
          )
        }
      }
    }
    Row(
      horizontalArrangement = Arrangement.spacedBy(14.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      CartoonActionButton(
        label = "⌫",
        contentDesc = "Backspace",
        testTag = "keypad_backspace",
        primary = secondary,
        isConfirm = false,
        enabled = enabled,
        onClick = onBackspace
      )
      CatPawDigitKey(
        digit = orderedDigits[9],
        primary = primary,
        secondary = secondary,
        enabled = enabled,
        onClick = { onDigitPress(orderedDigits[9]) }
      )
      CartoonActionButton(
        label = "OK",
        contentDesc = "Confirm PIN",
        testTag = "keypad_clear",
        primary = primary,
        isConfirm = true,
        enabled = enabled,
        onClick = confirmAction
      )
    }
  }
}

@Composable
private fun CatPawDigitKey(
  digit: String,
  primary: Color,
  secondary: Color,
  enabled: Boolean,
  onClick: () -> Unit
) {
  var pressed by remember { mutableStateOf(false) }
  val (soundEngine, view) = rememberAppSoundPlayer()
  val scale by animateFloatAsState(
    targetValue = if (pressed) 0.88f else 1f,
    animationSpec = spring(dampingRatio = 0.45f, stiffness = 600f),
    label = "paw_press"
  )

  Box(
    modifier = Modifier
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      }
      .size(width = 76.dp, height = 58.dp)
      .testTag("keypad_digit_$digit")
      .semantics {
        role = Role.Button
        contentDescription = "Digit $digit"
      }
      .pointerInput(enabled) {
        if (!enabled) return@pointerInput
        detectTapGestures(
          onPress = {
            pressed = true
            soundEngine.playKeypad(view, digit.toIntOrNull() ?: 0)
            tryAwaitRelease()
            pressed = false
          },
          onTap = { onClick() }
        )
      },
    contentAlignment = Alignment.Center
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val cx = size.width / 2f
      val cy = size.height / 2f
      // Outer white fluffy cat paw silhouette
      drawRoundRect(
        color = Color(0xFF1F122B),
        topLeft = Offset(4.dp.toPx(), 4.dp.toPx()),
        size = Size(size.width - 8.dp.toPx(), size.height - 4.dp.toPx()),
        cornerRadius = CornerRadius(26.dp.toPx())
      )
      drawRoundRect(
        color = Color(0xFF2D193C),
        topLeft = Offset(2.dp.toPx(), 2.dp.toPx()),
        size = Size(size.width - 4.dp.toPx(), size.height - 4.dp.toPx()),
        cornerRadius = CornerRadius(26.dp.toPx())
      )
      drawRoundRect(
        color = primary,
        topLeft = Offset(2.dp.toPx(), 2.dp.toPx()),
        size = Size(size.width - 4.dp.toPx(), size.height - 4.dp.toPx()),
        cornerRadius = CornerRadius(26.dp.toPx()),
        style = Stroke(width = 2.2.dp.toPx())
      )
      // 3 Cute Pink Toe Beans at top of key
      listOf(-18.dp.toPx(), 0f, 18.dp.toPx()).forEachIndexed { idx, xOff ->
        val yOff = if (idx == 1) 11.dp.toPx() else 14.dp.toPx()
        drawCircle(
          color = primary.copy(alpha = 0.85f),
          radius = 5.5.dp.toPx(),
          center = Offset(cx + xOff, yOff)
        )
      }
      // Main central pink paw cushion
      drawOval(
        color = primary.copy(alpha = 0.38f),
        topLeft = Offset(cx - 22.dp.toPx(), cy - 6.dp.toPx()),
        size = Size(44.dp.toPx(), 30.dp.toPx())
      )
    }
    Text(
      text = digit,
      style = MaterialTheme.typography.titleLarge.copy(
        fontWeight = FontWeight.Black,
        fontSize = 21.sp
      ),
      color = Color.White,
      modifier = Modifier.offset(y = 5.dp)
    )
  }
}

/**
 * Layout 2: Retro 8-Bit Pixel Arcade 2x5 Gameboy Pad (ID 183)
 */
@Composable
private fun Retro8BitArcadeCartoonKeypad(
  orderedDigits: List<String>,
  primary: Color,
  secondary: Color,
  enabled: Boolean,
  onDigitPress: (String) -> Unit,
  onBackspace: () -> Unit,
  confirmAction: () -> Unit
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(CutCornerShape(10.dp))
      .background(Color(0xFF0A0820))
      .border(3.dp, primary, CutCornerShape(10.dp))
      .padding(10.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Text(
        text = "1UP • PIXEL PAD",
        style = MaterialTheme.typography.labelSmall.copy(
          fontFamily = FontFamily.Monospace,
          fontWeight = FontWeight.Black,
          fontSize = 9.5.sp
        ),
        color = secondary
      )
      Text(
        text = "HI-SCORE 99990",
        style = MaterialTheme.typography.labelSmall.copy(
          fontFamily = FontFamily.Monospace,
          fontWeight = FontWeight.Black,
          fontSize = 9.5.sp
        ),
        color = primary
      )
    }

    listOf(orderedDigits.subList(0, 5), orderedDigits.subList(5, 10)).forEach { rowDigits ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        rowDigits.forEach { d ->
          Box(
            modifier = Modifier
              .weight(1f)
              .height(52.dp)
              .clip(CutCornerShape(6.dp))
              .background(Color(0xFF19143E))
              .border(2.2.dp, primary, CutCornerShape(6.dp))
              .clickable(enabled = enabled) { onDigitPress(d) }
              .testTag("keypad_digit_$d")
              .semantics {
                role = Role.Button
                contentDescription = "Digit $d"
              },
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = d,
              style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Black,
                fontSize = 19.sp
              ),
              color = Color.White
            )
          }
        }
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Box(
        modifier = Modifier
          .weight(1f)
          .height(44.dp)
          .clip(CutCornerShape(6.dp))
          .background(Color(0xFF2B1230))
          .border(2.dp, StatusAlert, CutCornerShape(6.dp))
          .clickable(enabled = enabled) { onBackspace() }
          .testTag("keypad_backspace")
          .semantics {
            role = Role.Button
            contentDescription = "Backspace"
          },
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = "[B] DEL ⌫",
          style = MaterialTheme.typography.labelMedium.copy(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Black
          ),
          color = Color.White
        )
      }
      Box(
        modifier = Modifier
          .weight(1f)
          .height(44.dp)
          .clip(CutCornerShape(6.dp))
          .background(primary.copy(alpha = 0.28f))
          .border(2.dp, secondary, CutCornerShape(6.dp))
          .clickable(enabled = enabled) { confirmAction() }
          .testTag("keypad_clear")
          .semantics {
            role = Role.Button
            contentDescription = "Confirm PIN"
          },
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = "[A] START ★",
          style = MaterialTheme.typography.labelMedium.copy(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Black
          ),
          color = Color.White
        )
      }
    }
  }
}

/**
 * Layout 3: 1930s Vintage Rubber-Hose Circular Toon Wheel (ID 184)
 */
@Composable
private fun Vintage1930sToonWheelKeypad(
  orderedDigits: List<String>,
  primary: Color,
  secondary: Color,
  enabled: Boolean,
  onDigitPress: (String) -> Unit,
  onBackspace: () -> Unit,
  confirmAction: () -> Unit
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    Box(
      modifier = Modifier.size(236.dp),
      contentAlignment = Alignment.Center
    ) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val outerR = size.minDimension * 0.44f
        drawCircle(Color(0xFF1F1912), radius = outerR, center = c)
        drawCircle(primary, radius = outerR, center = c, style = Stroke(width = 4.dp.toPx()))
        drawCircle(Color.Black, radius = outerR * 0.50f, center = c)
        drawCircle(secondary, radius = outerR * 0.50f, center = c, style = Stroke(width = 2.5.dp.toPx()))
      }

      // Center vintage badge
      Text(
        text = "TOON\nSAFE",
        style = MaterialTheme.typography.labelSmall.copy(
          fontWeight = FontWeight.Black,
          fontSize = 10.sp
        ),
        color = primary,
        textAlign = TextAlign.Center
      )

      val ringRadius = 82.dp
      orderedDigits.forEachIndexed { idx, d ->
        val angleRad = ((idx * 36f - 90f) * PI / 180.0)
        val xOff = (cos(angleRad) * ringRadius.value).dp
        val yOff = (sin(angleRad) * ringRadius.value).dp
        Box(
          modifier = Modifier
            .offset(x = xOff, y = yOff)
            .size(44.dp)
            .clip(CircleShape)
            .background(primary)
            .border(2.5.dp, Color.Black, CircleShape)
            .clickable(enabled = enabled) { onDigitPress(d) }
            .testTag("keypad_digit_$d")
            .semantics {
              role = Role.Button
              contentDescription = "Digit $d"
            },
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = d,
            style = MaterialTheme.typography.titleMedium.copy(
              fontWeight = FontWeight.Black,
              fontSize = 17.sp
            ),
            color = Color(0xFF14100A)
          )
        }
      }
    }

    Row(
      horizontalArrangement = Arrangement.spacedBy(16.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      CartoonActionButton(
        label = "⌫ ERASE",
        contentDesc = "Backspace",
        testTag = "keypad_backspace",
        primary = secondary,
        isConfirm = false,
        enabled = enabled,
        onClick = onBackspace
      )
      CartoonActionButton(
        label = "OPEN ★",
        contentDesc = "Confirm PIN",
        testTag = "keypad_clear",
        primary = primary,
        isConfirm = true,
        enabled = enabled,
        onClick = confirmAction
      )
    }
  }
}

/**
 * Layout 4: Chibi Mecha Split-Wing Pods (ID 186)
 */
@Composable
private fun ChibiMechaSplitWingKeypad(
  orderedDigits: List<String>,
  primary: Color,
  secondary: Color,
  enabled: Boolean,
  onDigitPress: (String) -> Unit,
  onBackspace: () -> Unit,
  confirmAction: () -> Unit
) {
  val leftWing = orderedDigits.subList(0, 5)
  val rightWing = orderedDigits.subList(5, 10)

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 4.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    // Left Mecha Wing (1..5)
    Column(
      verticalArrangement = Arrangement.spacedBy(6.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier
        .weight(1f)
        .clip(CutCornerShape(topStart = 18.dp, bottomStart = 18.dp, topEnd = 6.dp, bottomEnd = 6.dp))
        .background(Color(0xFF131D3B))
        .border(
          2.2.dp,
          primary,
          CutCornerShape(topStart = 18.dp, bottomStart = 18.dp, topEnd = 6.dp, bottomEnd = 6.dp)
        )
        .padding(vertical = 8.dp, horizontal = 8.dp)
    ) {
      leftWing.forEach { d ->
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(38.dp)
            .clip(CutCornerShape(8.dp))
            .background(Color(0xFF1D2B56))
            .border(1.8.dp, primary, CutCornerShape(8.dp))
            .clickable(enabled = enabled) { onDigitPress(d) }
            .testTag("keypad_digit_$d")
            .semantics {
              role = Role.Button
              contentDescription = "Digit $d"
            },
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = "0$d // WING-L",
            style = MaterialTheme.typography.labelLarge.copy(
              fontWeight = FontWeight.Black,
              fontSize = 13.sp
            ),
            color = Color.White
          )
        }
      }
    }

    // Center Chibi Mecha Core Actions
    Column(
      modifier = Modifier.padding(horizontal = 8.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Box(
        modifier = Modifier
          .size(56.dp)
          .clip(CircleShape)
          .background(Color(0xFF28153B))
          .border(2.4.dp, secondary, CircleShape)
          .clickable(enabled = enabled) { onBackspace() }
          .testTag("keypad_backspace")
          .semantics {
            role = Role.Button
            contentDescription = "Backspace"
          },
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.Backspace,
          contentDescription = null,
          tint = Color.White,
          modifier = Modifier.size(20.dp)
        )
      }

      Box(
        modifier = Modifier
          .size(56.dp)
          .clip(CircleShape)
          .background(Brush.radialGradient(listOf(secondary, primary)))
          .border(2.4.dp, Color.White, CircleShape)
          .clickable(enabled = enabled) { confirmAction() }
          .testTag("keypad_clear")
          .semantics {
            role = Role.Button
            contentDescription = "Confirm PIN"
          },
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = Icons.Default.Check,
          contentDescription = null,
          tint = Color.Black,
          modifier = Modifier.size(22.dp)
        )
      }
    }

    // Right Mecha Wing (6..0)
    Column(
      verticalArrangement = Arrangement.spacedBy(6.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier
        .weight(1f)
        .clip(CutCornerShape(topEnd = 18.dp, bottomEnd = 18.dp, topStart = 6.dp, bottomStart = 6.dp))
        .background(Color(0xFF131D3B))
        .border(
          2.2.dp,
          secondary,
          CutCornerShape(topEnd = 18.dp, bottomEnd = 18.dp, topStart = 6.dp, bottomStart = 6.dp)
        )
        .padding(vertical = 8.dp, horizontal = 8.dp)
    ) {
      rightWing.forEach { d ->
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(38.dp)
            .clip(CutCornerShape(8.dp))
            .background(Color(0xFF1D2B56))
            .border(1.8.dp, secondary, CutCornerShape(8.dp))
            .clickable(enabled = enabled) { onDigitPress(d) }
            .testTag("keypad_digit_$d")
            .semantics {
              role = Role.Button
              contentDescription = "Digit $d"
            },
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = "WING-R // 0$d",
            style = MaterialTheme.typography.labelLarge.copy(
              fontWeight = FontWeight.Black,
              fontSize = 13.sp
            ),
            color = Color.White
          )
        }
      }
    }
  }
}

/**
 * Layout 5: Alien UFO Tractor-Beam Pyramid Tiered Keypad (ID 189)
 */
@Composable
private fun UfoTractorBeamPyramidKeypad(
  orderedDigits: List<String>,
  primary: Color,
  secondary: Color,
  enabled: Boolean,
  onDigitPress: (String) -> Unit,
  onBackspace: () -> Unit,
  confirmAction: () -> Unit
) {
  val tiers = listOf(
    listOf(orderedDigits[0]),
    listOf(orderedDigits[1], orderedDigits[2]),
    listOf(orderedDigits[3], orderedDigits[4], orderedDigits[5]),
    listOf(orderedDigits[6], orderedDigits[7], orderedDigits[8], orderedDigits[9])
  )

  Column(
    modifier = Modifier.fillMaxWidth(),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    tiers.forEachIndexed { tierIdx, digits ->
      Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        digits.forEach { d ->
          Box(
            modifier = Modifier
              .size(width = 62.dp, height = 46.dp)
              .clip(RoundedCornerShape(50))
              .background(
                Brush.radialGradient(
                  listOf(primary.copy(alpha = 0.42f), Color(0xFF0A1D28))
                )
              )
              .border(2.2.dp, if (tierIdx % 2 == 0) primary else secondary, RoundedCornerShape(50))
              .clickable(enabled = enabled) { onDigitPress(d) }
              .testTag("keypad_digit_$d")
              .semantics {
                role = Role.Button
                contentDescription = "Digit $d"
              },
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = d,
              style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Black,
                fontSize = 18.sp
              ),
              color = Color.White
            )
          }
        }
      }
    }

    Row(
      horizontalArrangement = Arrangement.spacedBy(16.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      CartoonActionButton(
        label = "⌫ BEAM BACK",
        contentDesc = "Backspace",
        testTag = "keypad_backspace",
        primary = secondary,
        isConfirm = false,
        enabled = enabled,
        onClick = onBackspace
      )
      CartoonActionButton(
        label = "ABDUCT 🛸",
        contentDesc = "Confirm PIN",
        testTag = "keypad_clear",
        primary = primary,
        isConfirm = true,
        enabled = enabled,
        onClick = confirmAction
      )
    }
  }
}

/**
 * Layout 6: Expressive Cartoon 3x4 Keypads with style-specific cartoon silhouettes:
 * - 181 COMIC_BOOM_POP_ART_TOON: Tilted comic boxes with hard black offset shadow & "POW!" tags
 * - 185 SPONGE_BUBBLE_OCEAN_TOON: Glossy floating soap bubbles with specular highlight dots
 * - 187 GRAVITY_MONSTER_MUNCH_TOON: Monster tooth blocks with bite notches
 * - 188 CANDY_DONUT_SPRINKLE_TOON: Frosted ring donuts with colorful sprinkles
 * - 190 DOODLE_SKETCHBOOK_PAPER_TOON: Crooked hand-drawn sticky notes with top masking tape
 */
@Composable
private fun ExpressiveThemedCartoonGridKeypad(
  style: Pin3DStyle,
  orderedDigits: List<String>,
  primary: Color,
  secondary: Color,
  enabled: Boolean,
  onDigitPress: (String) -> Unit,
  onBackspace: () -> Unit,
  confirmAction: () -> Unit
) {
  val rows = listOf(
    orderedDigits.subList(0, 3),
    orderedDigits.subList(3, 6),
    orderedDigits.subList(6, 9)
  )

  Column(
    modifier = Modifier.fillMaxWidth(),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    rows.forEachIndexed { rowIdx, rDigits ->
      Row(
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        rDigits.forEachIndexed { colIdx, d ->
          ThemedCartoonKeyCap(
            style = style,
            digit = d,
            index = rowIdx * 3 + colIdx,
            primary = primary,
            secondary = secondary,
            enabled = enabled,
            onClick = { onDigitPress(d) }
          )
        }
      }
    }

    Row(
      horizontalArrangement = Arrangement.spacedBy(14.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      CartoonActionButton(
        label = "⌫",
        contentDesc = "Backspace",
        testTag = "keypad_backspace",
        primary = secondary,
        isConfirm = false,
        enabled = enabled,
        onClick = onBackspace
      )
      ThemedCartoonKeyCap(
        style = style,
        digit = orderedDigits[9],
        index = 9,
        primary = primary,
        secondary = secondary,
        enabled = enabled,
        onClick = { onDigitPress(orderedDigits[9]) }
      )
      CartoonActionButton(
        label = "OK ★",
        contentDesc = "Confirm PIN",
        testTag = "keypad_clear",
        primary = primary,
        isConfirm = true,
        enabled = enabled,
        onClick = confirmAction
      )
    }
  }
}

@Composable
private fun ThemedCartoonKeyCap(
  style: Pin3DStyle,
  digit: String,
  index: Int,
  primary: Color,
  secondary: Color,
  enabled: Boolean,
  onClick: () -> Unit
) {
  var pressed by remember { mutableStateOf(false) }
  val scale by animateFloatAsState(
    targetValue = if (pressed) 0.88f else 1f,
    animationSpec = spring(dampingRatio = 0.45f, stiffness = 600f),
    label = "cartoon_key_bounce"
  )

  val tiltDeg = when (style) {
    Pin3DStyle.COMIC_BOOM_POP_ART_TOON -> if (index % 2 == 0) -2.5f else 2.5f
    Pin3DStyle.DOODLE_SKETCHBOOK_PAPER_TOON -> if (index % 2 == 0) 2f else -2f
    else -> 0f
  }

  val keyShape = when (style) {
    Pin3DStyle.SPONGE_BUBBLE_OCEAN_TOON,
    Pin3DStyle.CANDY_DONUT_SPRINKLE_TOON -> CircleShape
    Pin3DStyle.COMIC_BOOM_POP_ART_TOON -> CutCornerShape(8.dp)
    Pin3DStyle.GRAVITY_MONSTER_MUNCH_TOON -> RoundedCornerShape(
      topStart = 6.dp,
      topEnd = 6.dp,
      bottomStart = 20.dp,
      bottomEnd = 20.dp
    )
    else -> RoundedCornerShape(10.dp)
  }

  val width = if (keyShape == CircleShape) 64.dp else 76.dp
  val height = if (keyShape == CircleShape) 64.dp else 56.dp
  val (soundEngine, view) = rememberAppSoundPlayer()

  Box(
    modifier = Modifier
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
        rotationZ = tiltDeg
      }
      .size(width = width, height = height)
      .testTag("keypad_digit_$digit")
      .semantics {
        role = Role.Button
        contentDescription = "Digit $digit"
      }
      .pointerInput(enabled) {
        if (!enabled) return@pointerInput
        detectTapGestures(
          onPress = {
            pressed = true
            soundEngine.playKeypad(view, digit.toIntOrNull() ?: 0)
            tryAwaitRelease()
            pressed = false
          },
          onTap = { onClick() }
        )
      },
    contentAlignment = Alignment.Center
  ) {
    // Hard cartoon offset drop-shadow
    Box(
      modifier = Modifier
        .matchParentSize()
        .offset(x = 3.dp, y = 4.dp)
        .clip(keyShape)
        .background(Color.Black.copy(alpha = 0.85f))
    )

    Box(
      modifier = Modifier
        .matchParentSize()
        .clip(keyShape)
        .background(
          when (style) {
            Pin3DStyle.COMIC_BOOM_POP_ART_TOON -> Brush.linearGradient(
              listOf(primary.copy(alpha = 0.90f), secondary.copy(alpha = 0.85f))
            )
            Pin3DStyle.SPONGE_BUBBLE_OCEAN_TOON -> Brush.radialGradient(
              listOf(primary.copy(alpha = 0.45f), Color(0xFF062C44), secondary.copy(alpha = 0.55f))
            )
            Pin3DStyle.CANDY_DONUT_SPRINKLE_TOON -> Brush.radialGradient(
              listOf(Color(0xFF2B0E26), primary, Color(0xFFFBBF24))
            )
            Pin3DStyle.GRAVITY_MONSTER_MUNCH_TOON -> Brush.verticalGradient(
              listOf(Color.White.copy(alpha = 0.92f), primary.copy(alpha = 0.55f))
            )
            else -> Brush.verticalGradient(
              listOf(Color(0xFF242B35), Color(0xFF171C24))
            )
          }
        )
        .border(
          width = 2.6.dp,
          color = if (style == Pin3DStyle.COMIC_BOOM_POP_ART_TOON) Color.Black else primary,
          shape = keyShape
        ),
      contentAlignment = Alignment.Center
    ) {
      // Style-specific cartoon decoration inside key
      Canvas(modifier = Modifier.fillMaxSize()) {
        when (style) {
          Pin3DStyle.SPONGE_BUBBLE_OCEAN_TOON -> {
            // Glossy bubble highlight oval
            drawCircle(
              color = Color.White.copy(alpha = 0.65f),
              radius = 5.dp.toPx(),
              center = Offset(size.width * 0.30f, size.height * 0.28f)
            )
          }
          Pin3DStyle.DOODLE_SKETCHBOOK_PAPER_TOON -> {
            // Top masking tape strip on sticky note
            drawRect(
              color = secondary.copy(alpha = 0.55f),
              topLeft = Offset(size.width * 0.30f, 0f),
              size = Size(size.width * 0.40f, 6.dp.toPx())
            )
          }
          else -> {}
        }
      }

      val textColor = if (style == Pin3DStyle.COMIC_BOOM_POP_ART_TOON || style == Pin3DStyle.GRAVITY_MONSTER_MUNCH_TOON) {
        Color(0xFF111827)
      } else {
        Color.White
      }

      Text(
        text = digit,
        style = MaterialTheme.typography.headlineSmall.copy(
          fontWeight = FontWeight.Black,
          fontSize = 22.sp
        ),
        color = textColor
      )
    }
  }
}

@Composable
private fun CartoonActionButton(
  label: String,
  contentDesc: String,
  testTag: String,
  primary: Color,
  isConfirm: Boolean,
  enabled: Boolean,
  onClick: () -> Unit
) {
  Box(
    modifier = Modifier
      .size(width = 76.dp, height = 52.dp)
      .clip(RoundedCornerShape(16.dp))
      .background(if (isConfirm) primary else Color(0xFF1E2433))
      .border(2.4.dp, Color.Black, RoundedCornerShape(16.dp))
      .clickable(enabled = enabled) { onClick() }
      .testTag(testTag)
      .semantics {
        role = Role.Button
        this.contentDescription = contentDesc
      },
    contentAlignment = Alignment.Center
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelLarge.copy(
        fontWeight = FontWeight.Black,
        fontSize = 13.sp
      ),
      color = if (isConfirm) Color(0xFF111827) else Color.White,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis
    )
  }
}

/**
 * Renders the miniature Cartoon Preview inside the Studio Selection Grid Cards.
 */
@Composable
fun MiniCartoonLockPreview(
  style: Pin3DStyle,
  primary: Color,
  secondary: Color
) {
  Column(
    modifier = Modifier.fillMaxWidth(),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(3.dp)
  ) {
    val rows = listOf(
      listOf("1", "2", "3"),
      listOf("4", "5", "6"),
      listOf("7", "8", "9"),
      listOf("⌫", "0", "★")
    )
    rows.forEach { rDigits ->
      Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        rDigits.forEachIndexed { idx, d ->
          val isCircle = style == Pin3DStyle.KAWAII_CAT_PAW_BOBA_TOON ||
            style == Pin3DStyle.SPONGE_BUBBLE_OCEAN_TOON ||
            style == Pin3DStyle.CANDY_DONUT_SPRINKLE_TOON ||
            style == Pin3DStyle.RUBBER_HOSE_1930_VINTAGE_TOON
          val shape = if (isCircle) CircleShape else RoundedCornerShape(5.dp)
          Box(
            modifier = Modifier
              .size(width = if (isCircle) 21.dp else 25.dp, height = 18.dp)
              .clip(shape)
              .background(if (d == "★") primary else primary.copy(alpha = 0.28f))
              .border(1.2.dp, if (idx % 2 == 0) primary else secondary, shape),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = d,
              style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 7.5.sp,
                fontWeight = FontWeight.Black
              ),
              color = if (d == "★") Color.Black else Color.White
            )
          }
        }
      }
    }
  }
}
