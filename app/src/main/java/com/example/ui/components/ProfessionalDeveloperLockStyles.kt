package com.example.ui.components

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.StatusAlert
import com.example.ui.theme.StatusArmed

/**
 * Returns true if the style belongs to the 20 Professional Developer & Flagship Minimalist UI Lock Styles (IDs 161..180).
 * These 20 styles intentionally avoid heavy 3D bevels/gears in favor of ultra-clean, production-grade
 * Software Engineer, IDE, Terminal, Fintech, Swiss Grid, Nothing OS, Material You, and Braun Industrial UI design.
 */
fun Pin3DStyle.isProDeveloper20Style(): Boolean =
  this.category == PinStyleCategory.PRO_DEVELOPER_AND_TERMINAL_UI ||
    this.category == PinStyleCategory.FLAGSHIP_OS_AND_SWISS_MINIMAL_UI

/**
 * Clean, flat, architectural surface brush for each of the 20 Professional Developer & Flagship UI styles (161..180).
 */
fun getProDeveloperSurfaceBrush(style: Pin3DStyle): Brush {
  return when (style) {
    // Category 16: Pro Developer, IDE, Terminal & Enterprise Security UI (161..170)
    Pin3DStyle.JETBRAINS_DARCULA_IDE_PRO -> Brush.verticalGradient(
      listOf(Color(0xFF1E1F22), Color(0xFF181A1F))
    )
    Pin3DStyle.GITHUB_DARK_DIMMED_PRO -> Brush.verticalGradient(
      listOf(Color(0xFF0D1117), Color(0xFF161B22))
    )
    Pin3DStyle.LINUX_SUDO_TERMINAL_PRO -> Brush.verticalGradient(
      listOf(Color(0xFF050805), Color(0xFF0A100A))
    )
    Pin3DStyle.VSCODE_MONOKAI_PALETTE_PRO -> Brush.verticalGradient(
      listOf(Color(0xFF272822), Color(0xFF1E1F1C))
    )
    Pin3DStyle.VERCEL_GEIST_MONO_PRO -> Brush.verticalGradient(
      listOf(Color(0xFF000000), Color(0xFF09090B))
    )
    Pin3DStyle.LINEAR_PRECISION_DARK_PRO -> Brush.verticalGradient(
      listOf(Color(0xFF0F1016), Color(0xFF08090C))
    )
    Pin3DStyle.STRIPE_FINTECH_VAULT_PRO -> Brush.verticalGradient(
      listOf(Color(0xFF0A2540), Color(0xFF061626))
    )
    Pin3DStyle.KUBERNETES_CLUSTER_NODE_PRO -> Brush.verticalGradient(
      listOf(Color(0xFF0B1324), Color(0xFF070C18))
    )
    Pin3DStyle.VIM_MODAL_STATUSLINE_PRO -> Brush.verticalGradient(
      listOf(Color(0xFF16161E), Color(0xFF101016))
    )
    Pin3DStyle.CLOUDFLARE_ZEROTRUST_EDGE_PRO -> Brush.verticalGradient(
      listOf(Color(0xFF12151C), Color(0xFF0B0D12))
    )

    // Category 17: Flagship OS, Swiss Typographic & Industrial Minimal UI (171..180)
    Pin3DStyle.NOTHING_OS_DOT_MATRIX_PRO -> Brush.verticalGradient(
      listOf(Color(0xFF08080A), Color(0xFF000000))
    )
    Pin3DStyle.PIXEL_MATERIAL_YOU_TONAL_PRO -> Brush.verticalGradient(
      listOf(Color(0xFF11131A), Color(0xFF191C26))
    )
    Pin3DStyle.IOS_FROSTED_BLUR_SHEET_PRO -> Brush.verticalGradient(
      listOf(Color(0xFF141C2B), Color(0xFF0C111C))
    )
    Pin3DStyle.BRAUN_DIETER_RAMS_MINIMAL_PRO -> Brush.verticalGradient(
      listOf(Color(0xFF18181B), Color(0xFF111113))
    )
    Pin3DStyle.SWISS_TYPOGRAPHIC_GRID_PRO -> Brush.verticalGradient(
      listOf(Color(0xFF0B0B0D), Color(0xFF121216))
    )
    Pin3DStyle.OP1_FIELD_SYNTH_TECH_PRO -> Brush.verticalGradient(
      listOf(Color(0xFF191B1F), Color(0xFF111316))
    )
    Pin3DStyle.BLOOMBERG_INSTITUTIONAL_PRO -> Brush.verticalGradient(
      listOf(Color(0xFF06080C), Color(0xFF0C1018))
    )
    Pin3DStyle.NOTION_ARC_WORKSPACE_PRO -> Brush.verticalGradient(
      listOf(Color(0xFF191919), Color(0xFF121212))
    )
    Pin3DStyle.CYBER_BRUTALIST_MONO_PRO -> Brush.verticalGradient(
      listOf(Color(0xFF0E0F12), Color(0xFF07080A))
    )
    Pin3DStyle.ONE_UI_ERGONOMIC_SPLIT_PRO -> Brush.verticalGradient(
      listOf(Color(0xFF0B0E17), Color(0xFF121724))
    )
    else -> Brush.verticalGradient(listOf(Color(0xFF0D1117), Color(0xFF090D16)))
  }
}

/**
 * Draws clean, restrained, professional developer background patterns (IDE line gutters,
 * 24dp blueprint dot grids, Swiss typographic rule lines, Nothing OS dot matrices, or subtle top spotlight).
 */
fun DrawScope.drawProDeveloperBackground(style: Pin3DStyle) {
  val w = size.width
  val h = size.height
  val primary = Color(style.accentColorHex)
  val secondary = Color(style.secondaryAccentHex)

  when (style) {
    // IDE & Code Editor Gutter Line Rule (JetBrains Darcula, VS Code Monokai, Vim Modal)
    Pin3DStyle.JETBRAINS_DARCULA_IDE_PRO,
    Pin3DStyle.VSCODE_MONOKAI_PALETTE_PRO,
    Pin3DStyle.VIM_MODAL_STATUSLINE_PRO -> {
      val gutterX = 36.dp.toPx()
      drawRect(
        color = Color.White.copy(alpha = 0.02f),
        topLeft = Offset(0f, 0f),
        size = Size(gutterX, h)
      )
      drawLine(
        color = Color.White.copy(alpha = 0.08f),
        start = Offset(gutterX, 0f),
        end = Offset(gutterX, h),
        strokeWidth = 1.dp.toPx()
      )
      for (line in 1..26) {
        val y = line * 28.dp.toPx()
        if (y < h) {
          drawLine(
            color = Color.White.copy(alpha = if (line == 5) 0.06f else 0.015f),
            start = Offset(gutterX, y),
            end = Offset(w, y),
            strokeWidth = if (line == 5) 22.dp.toPx() else 1.dp.toPx()
          )
        }
      }
    }

    // Precision Dot-Matrix / Technical Grid (Nothing OS, Vercel Geist, Linear, Kubernetes)
    Pin3DStyle.NOTHING_OS_DOT_MATRIX_PRO,
    Pin3DStyle.VERCEL_GEIST_MONO_PRO,
    Pin3DStyle.LINEAR_PRECISION_DARK_PRO,
    Pin3DStyle.KUBERNETES_CLUSTER_NODE_PRO -> {
      val step = 22.dp.toPx()
      val cols = (w / step).toInt()
      val rows = (h / step).toInt()
      for (r in 1..rows) {
        for (c in 1..cols) {
          drawCircle(
            color = Color.White.copy(alpha = if (style == Pin3DStyle.NOTHING_OS_DOT_MATRIX_PRO) 0.11f else 0.06f),
            radius = 1.1.dp.toPx(),
            center = Offset(c * step, r * step)
          )
        }
      }
      // Subtle top linear spotlight
      drawRect(
        brush = Brush.radialGradient(
          listOf(primary.copy(alpha = 0.12f), Color.Transparent),
          center = Offset(w * 0.5f, 0f),
          radius = w * 0.75f
        )
      )
    }

    // Swiss International Typographic Rule Lines & Technical Blueprint (Swiss Grid, OP-1, Brutalist, Bloomberg)
    Pin3DStyle.SWISS_TYPOGRAPHIC_GRID_PRO,
    Pin3DStyle.OP1_FIELD_SYNTH_TECH_PRO,
    Pin3DStyle.CYBER_BRUTALIST_MONO_PRO,
    Pin3DStyle.BLOOMBERG_INSTITUTIONAL_PRO -> {
      val ruleColor = primary.copy(alpha = 0.16f)
      // Vertical structural columns
      listOf(0.08f, 0.5f, 0.92f).forEach { frac ->
        drawLine(
          color = ruleColor,
          start = Offset(w * frac, 0f),
          end = Offset(w * frac, h),
          strokeWidth = 1.dp.toPx()
        )
      }
      // Horizontal baseline rules
      listOf(0.12f, 0.34f, 0.88f).forEach { frac ->
        drawLine(
          color = ruleColor,
          start = Offset(0f, h * frac),
          end = Offset(w, h * frac),
          strokeWidth = 1.dp.toPx()
        )
      }
    }

    // Terminal Scanline & Enterprise Zero-Trust Hairline Frame (Linux Sudo, GitHub Dark, Stripe, Cloudflare)
    else -> {
      val pad = 12.dp.toPx()
      drawRoundRect(
        color = Color.White.copy(alpha = 0.07f),
        topLeft = Offset(pad, pad),
        size = Size(w - pad * 2, h - pad * 2),
        cornerRadius = CornerRadius(16.dp.toPx()),
        style = Stroke(width = 1.dp.toPx())
      )
      drawRect(
        brush = Brush.verticalGradient(
          listOf(primary.copy(alpha = 0.09f), Color.Transparent, secondary.copy(alpha = 0.05f))
        )
      )
    }
  }
}

/**
 * Professional Developer & Flagship OS Hero Header for styles 161..180.
 * Displays IDE code breadcrumbs, Terminal `sudo` prompts, Segmented OTP boxes `[ • ] [ • ] [ _ ] [ _ ]`,
 * or Swiss typographic headers, plus the Special Successful PIN Unlock Key-Moving-Into-Lock animation.
 */
@Composable
fun ProDeveloperLockHeroHeader(
  style: Pin3DStyle,
  enteredPin: String,
  expectedPinLength: Int,
  isError: Boolean,
  isSuccess: Boolean,
  unlockKeyProgress: Float,
  onCycleStyle: (() -> Unit)? = null,
  modifier: Modifier = Modifier
) {
  val primary = when {
    isError -> StatusAlert
    isSuccess -> StatusArmed
    else -> Color(style.accentColorHex)
  }
  val secondary = Color(style.secondaryAccentHex)
  val pinSlots = expectedPinLength.coerceIn(4, 8)
  val isMonospaceStyle = style.category == PinStyleCategory.PRO_DEVELOPER_AND_TERMINAL_UI ||
    style == Pin3DStyle.NOTHING_OS_DOT_MATRIX_PRO ||
    style == Pin3DStyle.OP1_FIELD_SYNTH_TECH_PRO ||
    style == Pin3DStyle.BLOOMBERG_INSTITUTIONAL_PRO ||
    style == Pin3DStyle.CYBER_BRUTALIST_MONO_PRO

  val fontFamily = if (isMonospaceStyle) FontFamily.Monospace else FontFamily.SansSerif

  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(vertical = 4.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    // 1. Top Developer Status Bar / Breadcrumb / OS Pill + Style Switcher
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(10.dp))
        .background(Color.White.copy(alpha = 0.04f))
        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(10.dp))
        .padding(horizontal = 12.dp, vertical = 6.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
          modifier = Modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(primary)
        )
        Text(
          text = when (style) {
            Pin3DStyle.JETBRAINS_DARCULA_IDE_PRO -> "src/security/AuthGuard.kt : 42"
            Pin3DStyle.GITHUB_DARK_DIMMED_PRO -> "main • Verified Commit #9f8a2d"
            Pin3DStyle.LINUX_SUDO_TERMINAL_PRO -> "root@vault:~# sudo auth --pin"
            Pin3DStyle.VSCODE_MONOKAI_PALETTE_PRO -> "> Security: Verify Master PIN"
            Pin3DStyle.VERCEL_GEIST_MONO_PRO -> "PRODUCTION // EDGE AUTH GATE"
            Pin3DStyle.LINEAR_PRECISION_DARK_PRO -> "SEC-101 • Priority High • Auth"
            Pin3DStyle.STRIPE_FINTECH_VAULT_PRO -> "PCI-DSS LEVEL 1 • AES-256-GCM"
            Pin3DStyle.KUBERNETES_CLUSTER_NODE_PRO -> "ns/security-vault • READY 4/4"
            Pin3DStyle.VIM_MODAL_STATUSLINE_PRO -> "NORMAL • +auth.lock • utf-8"
            Pin3DStyle.CLOUDFLARE_ZEROTRUST_EDGE_PRO -> "ZERO TRUST EDGE • TLS 1.3"
            Pin3DStyle.NOTHING_OS_DOT_MATRIX_PRO -> "GLYPH_OS // SECURE_LOCK_2.5"
            Pin3DStyle.BLOOMBERG_INSTITUTIONAL_PRO -> "BLBG <GO> • AUTH DESK TERMINAL"
            else -> style.title.uppercase()
          },
          style = MaterialTheme.typography.labelSmall.copy(
            fontFamily = fontFamily,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
          ),
          color = Color.White.copy(alpha = 0.88f),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }

      if (onCycleStyle != null) {
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(primary.copy(alpha = 0.15f))
            .border(1.dp, primary.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
            .clickable { onCycleStyle() }
            .padding(horizontal = 8.dp, vertical = 2.dp)
            .testTag("btn_cycle_pro_dev_style")
        ) {
          Text(
            text = style.codeNumber,
            style = MaterialTheme.typography.labelSmall.copy(
              fontFamily = fontFamily,
              fontSize = 9.sp,
              fontWeight = FontWeight.ExtraBold
            ),
            color = primary
          )
        }
      }
    }

    // 2. Clean Minimalist Lock Header + Unlock Key Transition
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Box(
        modifier = Modifier
          .size(34.dp)
          .clip(RoundedCornerShape(8.dp))
          .background(primary.copy(alpha = 0.14f))
          .border(1.dp, primary.copy(alpha = 0.55f), RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center
      ) {
        if (unlockKeyProgress > 0.01f) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            drawCircle(color = StatusArmed, radius = 6.dp.toPx(), center = Offset(cx, cy))
            drawLine(
              color = Color.White,
              start = Offset(cx - 4.dp.toPx(), cy),
              end = Offset(cx + 5.dp.toPx(), cy),
              strokeWidth = 2.dp.toPx(),
              cap = StrokeCap.Round
            )
          }
        } else {
          Icon(
            imageVector = Icons.Default.Lock,
            contentDescription = "Lock Status",
            tint = primary,
            modifier = Modifier.size(17.dp)
          )
        }
      }

      Column {
        Text(
          text = style.title,
          style = MaterialTheme.typography.titleSmall.copy(
            fontFamily = fontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 14.sp
          ),
          color = Color.White
        )
        Text(
          text = if (isSuccess) "AUTHENTICATED • UNLOCKING" else "Enter ${expectedPinLength}-digit security PIN",
          style = MaterialTheme.typography.labelSmall.copy(
            fontFamily = fontFamily,
            fontSize = 10.sp
          ),
          color = if (isSuccess) StatusArmed else Color(0xFF94A3B8)
        )
      }
    }

    // 3. Architecture-Specific PIN Indicator (IDE Code Token | Terminal Prompt | Segmented OTP Boxes | Minimal Pills)
    when (style) {
      // A. IDE Code / Terminal Command Buffer Readout
      Pin3DStyle.JETBRAINS_DARCULA_IDE_PRO,
      Pin3DStyle.LINUX_SUDO_TERMINAL_PRO,
      Pin3DStyle.VSCODE_MONOKAI_PALETTE_PRO,
      Pin3DStyle.VIM_MODAL_STATUSLINE_PRO -> {
        val masked = "•".repeat(enteredPin.length) + "_".repeat((pinSlots - enteredPin.length).coerceAtLeast(0))
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF090B10))
            .border(1.dp, primary.copy(alpha = 0.65f), RoundedCornerShape(8.dp))
            .padding(horizontal = 14.dp, vertical = 8.dp),
          contentAlignment = Alignment.CenterStart
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = when (style) {
                Pin3DStyle.LINUX_SUDO_TERMINAL_PRO -> "[sudo] password: $masked█"
                Pin3DStyle.VIM_MODAL_STATUSLINE_PRO -> ":auth verify $masked"
                else -> "const PIN_TOKEN = \"$masked\";"
              },
              style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp
              ),
              color = primary
            )
            Text(
              text = "${enteredPin.length}/$pinSlots",
              style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
              color = secondary
            )
          }
        }
      }

      // B. Segmented Enterprise OTP Input Cells ([ • ] [ • ] [ _ ] [ _ ])
      Pin3DStyle.GITHUB_DARK_DIMMED_PRO,
      Pin3DStyle.STRIPE_FINTECH_VAULT_PRO,
      Pin3DStyle.CLOUDFLARE_ZEROTRUST_EDGE_PRO,
      Pin3DStyle.NOTION_ARC_WORKSPACE_PRO,
      Pin3DStyle.VERCEL_GEIST_MONO_PRO,
      Pin3DStyle.CYBER_BRUTALIST_MONO_PRO -> {
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          for (i in 0 until pinSlots) {
            val isFilled = i < enteredPin.length
            val isCurrentCursor = i == enteredPin.length
            Box(
              modifier = Modifier
                .size(width = 36.dp, height = 38.dp)
                .clip(RoundedCornerShape(if (style == Pin3DStyle.VERCEL_GEIST_MONO_PRO) 2.dp else 8.dp))
                .background(
                  if (isFilled) primary.copy(alpha = 0.16f) else Color(0xFF0D1117)
                )
                .border(
                  width = if (isCurrentCursor || isFilled) 1.5.dp else 1.dp,
                  color = when {
                    isFilled -> primary
                    isCurrentCursor -> Color.White.copy(alpha = 0.85f)
                    else -> Color.White.copy(alpha = 0.18f)
                  },
                  shape = RoundedCornerShape(if (style == Pin3DStyle.VERCEL_GEIST_MONO_PRO) 2.dp else 8.dp)
                ),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = if (isFilled) "●" else if (isCurrentCursor) "—" else "",
                style = MaterialTheme.typography.titleSmall.copy(
                  fontFamily = fontFamily,
                  fontWeight = FontWeight.ExtraBold
                ),
                color = if (isFilled) Color.White else primary
              )
            }
          }
        }
      }

      // C. Flagship OS Pill & Glyph Progress Indicators
      else -> {
        Row(
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          for (i in 0 until pinSlots) {
            val isFilled = i < enteredPin.length
            Box(
              modifier = Modifier
                .size(width = if (isFilled) 24.dp else 12.dp, height = 12.dp)
                .clip(CircleShape)
                .background(if (isFilled) primary else Color.White.copy(alpha = 0.14f))
                .border(1.dp, if (isFilled) primary else Color.White.copy(alpha = 0.32f), CircleShape)
            )
          }
        }
      }
    }
  }
}

/**
 * Multi-Layout Professional Developer & Flagship Minimalist Keypad Dispatcher for styles 161..180.
 * Implements 6 distinct non-3D, flat architectural layouts:
 * 1) IDE & Terminal Code-Gutter Keycaps (161, 163, 169)
 * 2) Swiss Exposed-Hairline Architectural Table Grid (165, 175, 179)
 * 3) Command-Palette & Institutional 2×5 Shortcut Bar (164, 166, 168, 177)
 * 4) Industrial Braun & OP-1 Square Technical Deck (174, 176)
 * 5) One-Handed Ergonomic Split-Thumb Flagship Pad (180)
 * 6) Clean Fintech & Flagship OS Minimal Keypad with Sub-Labels (162, 167, 170, 171, 172, 173, 178)
 */
@Composable
fun ProDeveloperPinKeypad(
  style: Pin3DStyle,
  orderedDigits: List<String>,
  accentColor: Color,
  secondaryColor: Color,
  enabled: Boolean,
  onDigitPress: (String) -> Unit,
  onBackspace: () -> Unit,
  onConfirm: (() -> Unit)?,
  confirmAction: () -> Unit,
  modifier: Modifier = Modifier
) {
  val d = if (orderedDigits.size >= 10) orderedDigits else listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")

  when (style) {
    // 1. IDE & Terminal Code-Gutter Keycaps
    Pin3DStyle.JETBRAINS_DARCULA_IDE_PRO,
    Pin3DStyle.LINUX_SUDO_TERMINAL_PRO,
    Pin3DStyle.VIM_MODAL_STATUSLINE_PRO -> {
      IdeAndTerminalCodeKeypad(
        style = style,
        digits = d,
        accentColor = accentColor,
        secondaryColor = secondaryColor,
        enabled = enabled,
        onDigitPress = onDigitPress,
        onBackspace = onBackspace,
        onConfirm = onConfirm,
        confirmAction = confirmAction,
        modifier = modifier
      )
    }

    // 2. Swiss Exposed-Hairline & Brutalist Architectural Table Grid
    Pin3DStyle.VERCEL_GEIST_MONO_PRO,
    Pin3DStyle.SWISS_TYPOGRAPHIC_GRID_PRO,
    Pin3DStyle.CYBER_BRUTALIST_MONO_PRO -> {
      SwissArchitecturalGridKeypad(
        style = style,
        digits = d,
        accentColor = accentColor,
        secondaryColor = secondaryColor,
        enabled = enabled,
        onDigitPress = onDigitPress,
        onBackspace = onBackspace,
        onConfirm = onConfirm,
        confirmAction = confirmAction,
        modifier = modifier
      )
    }

    // 3. Command-Palette & Institutional 2×5 Developer Shortcut Bar
    Pin3DStyle.VSCODE_MONOKAI_PALETTE_PRO,
    Pin3DStyle.LINEAR_PRECISION_DARK_PRO,
    Pin3DStyle.KUBERNETES_CLUSTER_NODE_PRO,
    Pin3DStyle.BLOOMBERG_INSTITUTIONAL_PRO -> {
      DeveloperShortcutBar2x5Keypad(
        style = style,
        digits = d,
        accentColor = accentColor,
        secondaryColor = secondaryColor,
        enabled = enabled,
        onDigitPress = onDigitPress,
        onBackspace = onBackspace,
        onConfirm = onConfirm,
        confirmAction = confirmAction,
        modifier = modifier
      )
    }

    // 4. Industrial Braun & OP-1 Technical Square Calculator Deck
    Pin3DStyle.BRAUN_DIETER_RAMS_MINIMAL_PRO,
    Pin3DStyle.OP1_FIELD_SYNTH_TECH_PRO -> {
      IndustrialTechnicalSquareKeypad(
        style = style,
        digits = d,
        accentColor = accentColor,
        secondaryColor = secondaryColor,
        enabled = enabled,
        onDigitPress = onDigitPress,
        onBackspace = onBackspace,
        onConfirm = onConfirm,
        confirmAction = confirmAction,
        modifier = modifier
      )
    }

    // 5. One-UI Flagship Dual-Thumb Ergonomic Split Pad
    Pin3DStyle.ONE_UI_ERGONOMIC_SPLIT_PRO -> {
      FlagshipSplitThumbKeypad(
        digits = d,
        accentColor = accentColor,
        secondaryColor = secondaryColor,
        enabled = enabled,
        onDigitPress = onDigitPress,
        onBackspace = onBackspace,
        onConfirm = onConfirm,
        confirmAction = confirmAction,
        modifier = modifier
      )
    }

    // 6. Clean Fintech & Flagship OS Minimal Keypad (GitHub, Stripe, Cloudflare, Nothing OS, Material You, iOS, Notion)
    else -> {
      FlagshipAndFintechMinimalKeypad(
        style = style,
        digits = d,
        accentColor = accentColor,
        secondaryColor = secondaryColor,
        enabled = enabled,
        onDigitPress = onDigitPress,
        onBackspace = onBackspace,
        onConfirm = onConfirm,
        confirmAction = confirmAction,
        modifier = modifier
      )
    }
  }
}

@Composable
private fun IdeAndTerminalCodeKeypad(
  style: Pin3DStyle,
  digits: List<String>,
  accentColor: Color,
  secondaryColor: Color,
  enabled: Boolean,
  onDigitPress: (String) -> Unit,
  onBackspace: () -> Unit,
  onConfirm: (() -> Unit)?,
  confirmAction: () -> Unit,
  modifier: Modifier = Modifier
) {
  val rows = listOf(
    listOf(digits[0], digits[1], digits[2]),
    listOf(digits[3], digits[4], digits[5]),
    listOf(digits[6], digits[7], digits[8])
  )
  Column(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(12.dp))
      .background(Color(0xFF111318))
      .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
      .padding(10.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    rows.forEachIndexed { rIdx, rDigits ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        rDigits.forEachIndexed { cIdx, digit ->
          val lineNum = "0${rIdx * 3 + cIdx + 1}"
          Box(
            modifier = Modifier
              .weight(1f)
              .height(52.dp)
              .clip(RoundedCornerShape(8.dp))
              .background(Color(0xFF1E222A))
              .border(1.dp, accentColor.copy(alpha = 0.38f), RoundedCornerShape(8.dp))
              .clickable(enabled = enabled) { onDigitPress(digit) }
              .padding(horizontal = 10.dp)
              .semantics {
                role = Role.Button
                contentDescription = "Digit $digit"
              }
              .testTag("keypad_digit_$digit"),
            contentAlignment = Alignment.CenterStart
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = lineNum,
                style = MaterialTheme.typography.labelSmall.copy(
                  fontFamily = FontFamily.Monospace,
                  fontSize = 10.sp
                ),
                color = secondaryColor.copy(alpha = 0.75f)
              )
              Text(
                text = digit,
                style = MaterialTheme.typography.titleLarge.copy(
                  fontFamily = FontFamily.Monospace,
                  fontWeight = FontWeight.ExtraBold,
                  fontSize = 21.sp
                ),
                color = Color.White
              )
            }
          }
        }
      }
    }

    // Bottom Row: Backspace | 0 | Execute/Unlock
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      ProActionKey(
        label = "DEL",
        isBackspace = true,
        accentColor = accentColor,
        enabled = enabled,
        onClick = onBackspace,
        testTag = "keypad_backspace",
        modifier = Modifier.weight(1f)
      )
      Box(
        modifier = Modifier
          .weight(1f)
          .height(52.dp)
          .clip(RoundedCornerShape(8.dp))
          .background(Color(0xFF1E222A))
          .border(1.dp, accentColor.copy(alpha = 0.38f), RoundedCornerShape(8.dp))
          .clickable(enabled = enabled) { onDigitPress(digits[9]) }
          .padding(horizontal = 10.dp)
          .semantics {
            role = Role.Button
            contentDescription = "Digit ${digits[9]}"
          }
          .testTag("keypad_digit_${digits[9]}"),
        contentAlignment = Alignment.Center
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "10",
            style = MaterialTheme.typography.labelSmall.copy(
              fontFamily = FontFamily.Monospace,
              fontSize = 10.sp
            ),
            color = secondaryColor.copy(alpha = 0.75f)
          )
          Text(
            text = digits[9],
            style = MaterialTheme.typography.titleLarge.copy(
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.ExtraBold,
              fontSize = 21.sp
            ),
            color = Color.White
          )
        }
      }
      ProActionKey(
        label = if (onConfirm != null) "RUN" else "CLR",
        isBackspace = false,
        accentColor = secondaryColor,
        enabled = enabled,
        onClick = confirmAction,
        testTag = "keypad_clear",
        modifier = Modifier.weight(1f)
      )
    }
  }
}

@Composable
private fun SwissArchitecturalGridKeypad(
  style: Pin3DStyle,
  digits: List<String>,
  accentColor: Color,
  secondaryColor: Color,
  enabled: Boolean,
  onDigitPress: (String) -> Unit,
  onBackspace: () -> Unit,
  onConfirm: (() -> Unit)?,
  confirmAction: () -> Unit,
  modifier: Modifier = Modifier
) {
  val isBrutalist = style == Pin3DStyle.CYBER_BRUTALIST_MONO_PRO
  val borderW = if (isBrutalist) 2.dp else 1.dp
  val rows = listOf(
    listOf(digits[0], digits[1], digits[2]),
    listOf(digits[3], digits[4], digits[5]),
    listOf(digits[6], digits[7], digits[8])
  )

  Column(
    modifier = modifier
      .fillMaxWidth()
      .border(borderW, accentColor.copy(alpha = 0.75f), RectangleShape)
      .background(Color(0xFF070709))
  ) {
    rows.forEachIndexed { rIdx, rDigits ->
      Row(modifier = Modifier.fillMaxWidth()) {
        rDigits.forEachIndexed { cIdx, digit ->
          Box(
            modifier = Modifier
              .weight(1f)
              .height(56.dp)
              .border(0.5.dp, Color.White.copy(alpha = 0.18f), RectangleShape)
              .clickable(enabled = enabled) { onDigitPress(digit) }
              .padding(horizontal = 10.dp, vertical = 6.dp)
              .semantics {
                role = Role.Button
                contentDescription = "Digit $digit"
              }
              .testTag("keypad_digit_$digit")
          ) {
            Text(
              text = "0${rIdx * 3 + cIdx + 1}",
              style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = FontFamily.Monospace,
                fontSize = 8.5.sp
              ),
              color = accentColor,
              modifier = Modifier.align(Alignment.TopStart)
            )
            Text(
              text = digit,
              style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Black,
                fontSize = 23.sp
              ),
              color = Color.White,
              modifier = Modifier.align(Alignment.BottomEnd)
            )
          }
        }
      }
    }

    Row(modifier = Modifier.fillMaxWidth()) {
      Box(
        modifier = Modifier
          .weight(1f)
          .height(54.dp)
          .border(0.5.dp, Color.White.copy(alpha = 0.18f), RectangleShape)
          .clickable(enabled = enabled) { onBackspace() }
          .semantics {
            role = Role.Button
            contentDescription = "Delete"
          }
          .testTag("keypad_backspace"),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = "← DEL",
          style = MaterialTheme.typography.labelMedium.copy(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold
          ),
          color = accentColor
        )
      }
      Box(
        modifier = Modifier
          .weight(1f)
          .height(54.dp)
          .border(0.5.dp, Color.White.copy(alpha = 0.18f), RectangleShape)
          .clickable(enabled = enabled) { onDigitPress(digits[9]) }
          .padding(horizontal = 10.dp, vertical = 6.dp)
          .semantics {
            role = Role.Button
            contentDescription = "Digit ${digits[9]}"
          }
          .testTag("keypad_digit_${digits[9]}")
      ) {
        Text(
          text = "10",
          style = MaterialTheme.typography.labelSmall.copy(
            fontFamily = FontFamily.Monospace,
            fontSize = 8.5.sp
          ),
          color = accentColor,
          modifier = Modifier.align(Alignment.TopStart)
        )
        Text(
          text = digits[9],
          style = MaterialTheme.typography.headlineSmall.copy(
            fontWeight = FontWeight.Black,
            fontSize = 23.sp
          ),
          color = Color.White,
          modifier = Modifier.align(Alignment.BottomEnd)
        )
      }
      Box(
        modifier = Modifier
          .weight(1f)
          .height(54.dp)
          .background(accentColor)
          .clickable(enabled = enabled) { confirmAction() }
          .semantics {
            role = Role.Button
            contentDescription = if (onConfirm != null) "Unlock" else "Clear"
          }
          .testTag("keypad_clear"),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = if (onConfirm != null) "ENTER ↵" else "CLEAR",
          style = MaterialTheme.typography.labelMedium.copy(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Black
          ),
          color = Color.Black
        )
      }
    }
  }
}

@Composable
private fun DeveloperShortcutBar2x5Keypad(
  style: Pin3DStyle,
  digits: List<String>,
  accentColor: Color,
  secondaryColor: Color,
  enabled: Boolean,
  onDigitPress: (String) -> Unit,
  onBackspace: () -> Unit,
  onConfirm: (() -> Unit)?,
  confirmAction: () -> Unit,
  modifier: Modifier = Modifier
) {
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    listOf(
      digits.subList(0, 5),
      digits.subList(5, 10)
    ).forEach { row5 ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        row5.forEach { digit ->
          Column(
            modifier = Modifier
              .weight(1f)
              .height(60.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(Color(0xFF161922))
              .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(10.dp))
              .clickable(enabled = enabled) { onDigitPress(digit) }
              .padding(vertical = 6.dp)
              .semantics {
                role = Role.Button
                contentDescription = "Digit $digit"
              }
              .testTag("keypad_digit_$digit"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
          ) {
            Text(
              text = "⌘$digit",
              style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = FontFamily.Monospace,
                fontSize = 8.5.sp
              ),
              color = accentColor
            )
            Text(
              text = digit,
              style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp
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
      ProActionKey(
        label = "BACKSPACE",
        isBackspace = true,
        accentColor = accentColor,
        enabled = enabled,
        onClick = onBackspace,
        testTag = "keypad_backspace",
        modifier = Modifier.weight(1f)
      )
      ProActionKey(
        label = if (onConfirm != null) "VERIFY ↵" else "CLEAR",
        isBackspace = false,
        accentColor = secondaryColor,
        enabled = enabled,
        onClick = confirmAction,
        testTag = "keypad_clear",
        modifier = Modifier.weight(1f)
      )
    }
  }
}

@Composable
private fun IndustrialTechnicalSquareKeypad(
  style: Pin3DStyle,
  digits: List<String>,
  accentColor: Color,
  secondaryColor: Color,
  enabled: Boolean,
  onDigitPress: (String) -> Unit,
  onBackspace: () -> Unit,
  onConfirm: (() -> Unit)?,
  confirmAction: () -> Unit,
  modifier: Modifier = Modifier
) {
  val rows = listOf(
    listOf(digits[0], digits[1], digits[2]),
    listOf(digits[3], digits[4], digits[5]),
    listOf(digits[6], digits[7], digits[8])
  )
  Column(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .background(Color(0xFF202227))
      .border(1.5.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(16.dp))
      .padding(12.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    rows.forEach { rDigits ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        rDigits.forEach { digit ->
          Box(
            modifier = Modifier
              .weight(1f)
              .height(50.dp)
              .clip(RoundedCornerShape(6.dp))
              .background(Color(0xFF141518))
              .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
              .clickable(enabled = enabled) { onDigitPress(digit) }
              .semantics {
                role = Role.Button
                contentDescription = "Digit $digit"
              }
              .testTag("keypad_digit_$digit"),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = digit,
              style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
              ),
              color = Color(0xFFF4F4F5)
            )
          }
        }
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      ProActionKey(
        label = "DEL",
        isBackspace = true,
        accentColor = secondaryColor,
        enabled = enabled,
        onClick = onBackspace,
        testTag = "keypad_backspace",
        modifier = Modifier.weight(1f)
      )
      Box(
        modifier = Modifier
          .weight(1f)
          .height(50.dp)
          .clip(RoundedCornerShape(6.dp))
          .background(Color(0xFF141518))
          .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
          .clickable(enabled = enabled) { onDigitPress(digits[9]) }
          .semantics {
            role = Role.Button
            contentDescription = "Digit ${digits[9]}"
          }
          .testTag("keypad_digit_${digits[9]}"),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = digits[9],
          style = MaterialTheme.typography.titleLarge.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp
          ),
          color = Color(0xFFF4F4F5)
        )
      }
      // Signature Braun / OP-1 Orange-Vermilion Action Key
      Box(
        modifier = Modifier
          .weight(1f)
          .height(50.dp)
          .clip(RoundedCornerShape(6.dp))
          .background(accentColor)
          .clickable(enabled = enabled) { confirmAction() }
          .semantics {
            role = Role.Button
            contentDescription = if (onConfirm != null) "Unlock" else "Clear"
          }
          .testTag("keypad_clear"),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = if (onConfirm != null) "OK" else "CLR",
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
          color = Color.White
        )
      }
    }
  }
}

@Composable
private fun FlagshipSplitThumbKeypad(
  digits: List<String>,
  accentColor: Color,
  secondaryColor: Color,
  enabled: Boolean,
  onDigitPress: (String) -> Unit,
  onBackspace: () -> Unit,
  onConfirm: (() -> Unit)?,
  confirmAction: () -> Unit,
  modifier: Modifier = Modifier
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    // Left Thumb Zone (1..5)
    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(6.dp),
      horizontalAlignment = Alignment.Start
    ) {
      digits.subList(0, 5).forEach { digit ->
        Box(
          modifier = Modifier
            .fillMaxWidth(0.9f)
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF171E2E))
            .border(1.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
            .clickable(enabled = enabled) { onDigitPress(digit) }
            .semantics {
              role = Role.Button
              contentDescription = "Digit $digit"
            }
            .testTag("keypad_digit_$digit"),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = digit,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold, fontSize = 19.sp),
            color = Color.White
          )
        }
      }
    }

    // Center Action Column
    Column(
      modifier = Modifier.padding(horizontal = 8.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      ProActionKey(
        label = "DEL",
        isBackspace = true,
        accentColor = accentColor,
        enabled = enabled,
        onClick = onBackspace,
        testTag = "keypad_backspace",
        modifier = Modifier.width(74.dp)
      )
      ProActionKey(
        label = if (onConfirm != null) "OK" else "CLR",
        isBackspace = false,
        accentColor = secondaryColor,
        enabled = enabled,
        onClick = confirmAction,
        testTag = "keypad_clear",
        modifier = Modifier.width(74.dp)
      )
    }

    // Right Thumb Zone (6..0)
    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(6.dp),
      horizontalAlignment = Alignment.End
    ) {
      digits.subList(5, 10).forEach { digit ->
        Box(
          modifier = Modifier
            .fillMaxWidth(0.9f)
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF171E2E))
            .border(1.dp, secondaryColor.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
            .clickable(enabled = enabled) { onDigitPress(digit) }
            .semantics {
              role = Role.Button
              contentDescription = "Digit $digit"
            }
            .testTag("keypad_digit_$digit"),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = digit,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold, fontSize = 19.sp),
            color = Color.White
          )
        }
      }
    }
  }
}

@Composable
private fun FlagshipAndFintechMinimalKeypad(
  style: Pin3DStyle,
  digits: List<String>,
  accentColor: Color,
  secondaryColor: Color,
  enabled: Boolean,
  onDigitPress: (String) -> Unit,
  onBackspace: () -> Unit,
  onConfirm: (() -> Unit)?,
  confirmAction: () -> Unit,
  modifier: Modifier = Modifier
) {
  val isCircleOs = style == Pin3DStyle.IOS_FROSTED_BLUR_SHEET_PRO ||
    style == Pin3DStyle.NOTHING_OS_DOT_MATRIX_PRO
  val keyShape: Shape = when {
    isCircleOs -> CircleShape
    style == Pin3DStyle.PIXEL_MATERIAL_YOU_TONAL_PRO -> RoundedCornerShape(24.dp)
    else -> RoundedCornerShape(10.dp)
  }

  val abcMap = mapOf(
    "2" to "ABC",
    "3" to "DEF",
    "4" to "GHI",
    "5" to "JKL",
    "6" to "MNO",
    "7" to "PQRS",
    "8" to "TUV",
    "9" to "WXYZ"
  )

  val rows = listOf(
    listOf(digits[0], digits[1], digits[2]),
    listOf(digits[3], digits[4], digits[5]),
    listOf(digits[6], digits[7], digits[8])
  )

  Column(
    modifier = modifier.fillMaxWidth(),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    rows.forEach { rDigits ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally)
      ) {
        rDigits.forEach { digit ->
          FlagshipKeyButton(
            digit = digit,
            subLabel = abcMap[digit],
            style = style,
            shape = keyShape,
            accentColor = accentColor,
            enabled = enabled,
            onClick = { onDigitPress(digit) }
          )
        }
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
      verticalAlignment = Alignment.CenterVertically
    ) {
      ProActionKey(
        label = "Delete",
        isBackspace = true,
        accentColor = accentColor,
        enabled = enabled,
        onClick = onBackspace,
        testTag = "keypad_backspace",
        modifier = Modifier.width(84.dp)
      )
      FlagshipKeyButton(
        digit = digits[9],
        subLabel = "+",
        style = style,
        shape = keyShape,
        accentColor = accentColor,
        enabled = enabled,
        onClick = { onDigitPress(digits[9]) }
      )
      ProActionKey(
        label = if (onConfirm != null) "Unlock" else "Clear",
        isBackspace = false,
        accentColor = secondaryColor,
        enabled = enabled,
        onClick = confirmAction,
        testTag = "keypad_clear",
        modifier = Modifier.width(84.dp)
      )
    }
  }
}

@Composable
private fun FlagshipKeyButton(
  digit: String,
  subLabel: String?,
  style: Pin3DStyle,
  shape: Shape,
  accentColor: Color,
  enabled: Boolean,
  onClick: () -> Unit
) {
  val isNothingOs = style == Pin3DStyle.NOTHING_OS_DOT_MATRIX_PRO
  val bgColor = when (style) {
    Pin3DStyle.PIXEL_MATERIAL_YOU_TONAL_PRO -> accentColor.copy(alpha = 0.16f)
    Pin3DStyle.IOS_FROSTED_BLUR_SHEET_PRO -> Color.White.copy(alpha = 0.12f)
    Pin3DStyle.GITHUB_DARK_DIMMED_PRO -> Color(0xFF21262D)
    Pin3DStyle.STRIPE_FINTECH_VAULT_PRO -> Color(0xFF132F4C)
    else -> Color(0xFF181B22)
  }

  Box(
    modifier = Modifier
      .size(width = 84.dp, height = 54.dp)
      .clip(shape)
      .background(bgColor)
      .border(
        width = 1.dp,
        color = if (isNothingOs) Color.White.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.14f),
        shape = shape
      )
      .clickable(enabled = enabled) { onClick() }
      .semantics {
        role = Role.Button
        contentDescription = "Digit $digit"
      }
      .testTag("keypad_digit_$digit"),
    contentAlignment = Alignment.Center
  ) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text(
        text = digit,
        style = MaterialTheme.typography.titleLarge.copy(
          fontFamily = if (isNothingOs) FontFamily.Monospace else FontFamily.SansSerif,
          fontWeight = FontWeight.Bold,
          fontSize = 21.sp
        ),
        color = Color.White
      )
      if (!subLabel.isNullOrBlank() && style == Pin3DStyle.IOS_FROSTED_BLUR_SHEET_PRO) {
        Text(
          text = subLabel,
          style = MaterialTheme.typography.labelSmall.copy(
            fontSize = 7.5.sp,
            letterSpacing = 1.sp
          ),
          color = Color.White.copy(alpha = 0.65f)
        )
      }
    }
  }
}

@Composable
private fun ProActionKey(
  label: String,
  isBackspace: Boolean,
  accentColor: Color,
  enabled: Boolean,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier
) {
  Row(
    modifier = modifier
      .height(50.dp)
      .clip(RoundedCornerShape(10.dp))
      .background(Color(0xFF161B22))
      .border(1.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
      .clickable(enabled = enabled) { onClick() }
      .padding(horizontal = 10.dp)
      .semantics {
        role = Role.Button
        contentDescription = label
      }
      .testTag(testTag),
    horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Icon(
      imageVector = if (isBackspace) Icons.AutoMirrored.Filled.Backspace else Icons.Default.Check,
      contentDescription = label,
      tint = accentColor,
      modifier = Modifier.size(15.dp)
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        fontSize = 10.sp
      ),
      color = Color.White
    )
  }
}

/**
 * Miniature preview card renderer for the 20 Professional Developer & Flagship Minimalist UI Styles (161..180)
 * inside the PIN Lock Studio grid.
 */
@Composable
fun MiniProDeveloperPreview(
  style: Pin3DStyle,
  primary: Color,
  secondary: Color,
  modifier: Modifier = Modifier
) {
  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 4.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(5.dp)
  ) {
    // Mini IDE / Terminal / OTP Header Bar
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(5.dp))
        .background(Color(0xFF0D1117))
        .border(0.8.dp, primary.copy(alpha = 0.6f), RoundedCornerShape(5.dp))
        .padding(horizontal = 6.dp, vertical = 3.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = if (style.category == PinStyleCategory.PRO_DEVELOPER_AND_TERMINAL_UI) "DEV // IDE" else "PRO // OS",
        fontSize = 5.5.sp,
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.ExtraBold,
        color = primary
      )
      Text(
        text = "• • • _",
        fontSize = 6.sp,
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        color = Color.White
      )
    }

    // Clean Flat Developer Grid Preview
    Column(
      verticalArrangement = Arrangement.spacedBy(3.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf("⌫", "0", "↵")
      ).forEach { r ->
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          r.forEach { k ->
            val isAction = k == "↵"
            Box(
              modifier = Modifier
                .size(width = 25.dp, height = 16.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(if (isAction) primary else Color(0xFF161B22))
                .border(
                  width = 0.7.dp,
                  color = if (isAction) primary else Color.White.copy(alpha = 0.22f),
                  shape = RoundedCornerShape(4.dp)
                ),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = k,
                fontSize = 6.5.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = if (isAction) Color.Black else Color.White
              )
            }
          }
        }
      }
    }
  }
}
