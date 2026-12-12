package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.ui.theme.rememberAppSoundPlayer
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalCyberThemeTokens
import com.example.ui.theme.StatusAlert
import com.example.ui.theme.StatusArmed
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Interactive 3x3 Realistic 3D Pattern Lock Grid that adapts its 3D node geometry,
 * extruded base plinths, bevel depth, and glowing 3D laser/mechanical connector beams
 * to the active [Pin3DStyle].
 *
 * Supports both continuous finger drag and individual node taps while preserving
 * `pattern_grid` and `pattern_node_0`..`8` testTags for automated verification.
 */
@Composable
fun Realistic3DPatternGrid(
  style: Pin3DStyle,
  selectedNodes: List<Int>,
  onPatternChanged: (List<Int>) -> Unit,
  onPatternComplete: (List<Int>) -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  isError: Boolean = false,
  gridSize: Dp = 268.dp
) {
  val tokens = LocalCyberThemeTokens.current
  val (soundEngine, view) = rememberAppSoundPlayer()
  val accentColor = Color(style.accentColorHex)
  var currentDragOffset by remember { mutableStateOf<Offset?>(null) }

  val activeColor = when {
    isError -> StatusAlert
    selectedNodes.size >= 4 -> StatusArmed
    else -> accentColor
  }

  val boardShape = when (style) {
    Pin3DStyle.HONEYCOMB_ARMOR,
    Pin3DStyle.ARC_REACTOR_CORE,
    Pin3DStyle.CYBER_HUD_COCKPIT,
    Pin3DStyle.CYBER_CORE_3D,
    Pin3DStyle.CRYSTAL_DIAMOND_3D -> CutCornerShape(22.dp)
    else -> RoundedCornerShape(24.dp)
  }

  val boardSurfaceBrush = when (style) {
    Pin3DStyle.TITANIUM_METALLIC_3D,
    Pin3DStyle.LIQUID_GLASS_3D,
    Pin3DStyle.HOLOGRAPHIC_PRISM_3D,
    Pin3DStyle.CRYSTAL_DIAMOND_3D,
    Pin3DStyle.FLOATING_ORB_3D,
    Pin3DStyle.AURORA_GRADIENT_3D,
    Pin3DStyle.NEON_GLASS_3D,
    Pin3DStyle.CYBER_CORE_3D,
    Pin3DStyle.SPATIAL_DEPTH_3D -> getPinStudioSurfaceBrush(style)
    else -> Brush.radialGradient(
      colors = listOf(
        Color(0xFF1F222D),
        Color(0xFF101218),
        Color(0xFF08090C)
      )
    )
  }

  val currentSelectedNodes by rememberUpdatedState(selectedNodes)
  val currentOnPatternChanged by rememberUpdatedState(onPatternChanged)
  val currentOnPatternComplete by rememberUpdatedState(onPatternComplete)

  Column(
    modifier = modifier.fillMaxWidth(),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    // 3D Pattern Chamber Frame with physical bottom extrusion
    Box(
      modifier = Modifier
        .size(width = gridSize + 12.dp, height = gridSize + 18.dp),
      contentAlignment = Alignment.TopCenter
    ) {
      // 3D Extruded Bottom Plinth
      Box(
        modifier = Modifier
          .offset(y = 8.dp)
          .size(gridSize + 8.dp)
          .clip(boardShape)
          .background(
            Brush.verticalGradient(
              listOf(
                activeColor.copy(alpha = 0.45f),
                Color(0xFF06070A)
              )
            )
          )
          .border(1.dp, activeColor.copy(alpha = 0.4f), boardShape)
      )

      // 3D Recessed Tactical Pattern Stage
      Box(
        modifier = Modifier
          .size(gridSize + 8.dp)
          .graphicsLayer {
            rotationX = if (style == Pin3DStyle.SPATIAL_DEPTH_3D) 14f else 6f
            rotationZ = if (style == Pin3DStyle.SPATIAL_DEPTH_3D) -3f else 0f
            cameraDistance = 14f * density
          }
          .shadow(
            elevation = 14.dp,
            shape = boardShape,
            ambientColor = activeColor,
            spotColor = activeColor
          )
          .clip(boardShape)
          .background(boardSurfaceBrush)
          .border(
            width = 1.5.dp,
            brush = Brush.verticalGradient(
              listOf(
                Color(0xFFFFF4D2).copy(alpha = 0.65f),
                activeColor.copy(alpha = 0.85f),
                activeColor.copy(alpha = 0.25f)
              )
            ),
            shape = boardShape
          )
          .padding(14.dp)
          .testTag("pattern_grid")
          .pointerInput(enabled) {
            if (!enabled) return@pointerInput
            detectDragGestures(
              onDragStart = { offset ->
                val hit = findHit3DNode(offset, size.width.toFloat(), size.height.toFloat())
                val initial = if (hit != null) listOf(hit) else emptyList()
                if (initial.isNotEmpty()) {
                  soundEngine.playPatternNode(view, initial.size)
                }
                currentOnPatternChanged(initial)
                currentDragOffset = offset
              },
              onDrag = { change, _ ->
                change.consume()
                val pos = change.position
                currentDragOffset = pos
                val hit = findHit3DNode(pos, size.width.toFloat(), size.height.toFloat())
                val activeList = currentSelectedNodes
                if (hit != null && !activeList.contains(hit)) {
                  val updated = activeList.toMutableList()
                  val lastNode = updated.lastOrNull()
                  if (lastNode != null) {
                    val mid = findIntermediate3DNode(lastNode, hit)
                    if (mid != null && !updated.contains(mid)) {
                      updated.add(mid)
                    }
                  }
                  updated.add(hit)
                  soundEngine.playPatternNode(view, updated.size)
                  currentOnPatternChanged(updated)
                }
              },
              onDragEnd = {
                currentDragOffset = null
                val finalNodes = currentSelectedNodes
                if (finalNodes.isNotEmpty()) {
                  currentOnPatternComplete(finalNodes)
                }
              },
              onDragCancel = {
                currentDragOffset = null
              }
            )
          }
      ) {
        // 1. 3D Laser / Mechanical Energy Beams Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
          val cellW = size.width / 3f
          val cellH = size.height / 3f

          fun centerOf(node: Int): Offset {
            val row = node / 3
            val col = node % 3
            return Offset(col * cellW + cellW / 2f, row * cellH + cellH / 2f)
          }

          // Subtle 3D blueprint grid lines
          for (i in 1..2) {
            drawLine(
              color = activeColor.copy(alpha = 0.08f),
              start = Offset(cellW * i, 8.dp.toPx()),
              end = Offset(cellW * i, size.height - 8.dp.toPx()),
              strokeWidth = 1.dp.toPx()
            )
            drawLine(
              color = activeColor.copy(alpha = 0.08f),
              start = Offset(8.dp.toPx(), cellH * i),
              end = Offset(size.width - 8.dp.toPx(), cellH * i),
              strokeWidth = 1.dp.toPx()
            )
          }

          // Connected 3D energy beams with drop shadow + glowing core
          if (selectedNodes.size > 1) {
            for (i in 0 until selectedNodes.size - 1) {
              val start = centerOf(selectedNodes[i])
              val end = centerOf(selectedNodes[i + 1])

              // 3D depth shadow beam
              drawLine(
                color = Color.Black.copy(alpha = 0.65f),
                start = start + Offset(3.dp.toPx(), 5.dp.toPx()),
                end = end + Offset(3.dp.toPx(), 5.dp.toPx()),
                strokeWidth = 10.dp.toPx(),
                cap = StrokeCap.Round
              )
              // Outer neon/gold aura beam
              drawLine(
                color = activeColor.copy(alpha = 0.38f),
                start = start,
                end = end,
                strokeWidth = 12.dp.toPx(),
                cap = StrokeCap.Round
              )
              // Inner high-intensity 3D beam
              drawLine(
                brush = Brush.linearGradient(
                  listOf(Color(0xFFFFF8DC), activeColor, Color(0xFFFFF8DC)),
                  start = start,
                  end = end
                ),
                start = start,
                end = end,
                strokeWidth = 5.dp.toPx(),
                cap = StrokeCap.Round
              )
            }
          }

          // In-flight drag beam
          val dragPos = currentDragOffset
          if (selectedNodes.isNotEmpty() && dragPos != null) {
            val lastCenter = centerOf(selectedNodes.last())
            drawLine(
              color = activeColor.copy(alpha = 0.45f),
              start = lastCenter,
              end = dragPos,
              strokeWidth = 4.dp.toPx(),
              cap = StrokeCap.Round
            )
          }
        }

        // 2. 3x3 Interactive 3D Sculpted Nodes
        Column(
          modifier = Modifier.fillMaxSize(),
          verticalArrangement = Arrangement.SpaceEvenly
        ) {
          for (row in 0 until 3) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceEvenly
            ) {
              for (col in 0 until 3) {
                val nodeIndex = row * 3 + col
                val orderIndex = selectedNodes.indexOf(nodeIndex)
                val isSelected = orderIndex >= 0

                val nodeScale = 1f

                val nodeShape = when (style) {
                  Pin3DStyle.HONEYCOMB_ARMOR,
                  Pin3DStyle.ARC_REACTOR_CORE,
                  Pin3DStyle.CYBER_HUD_COCKPIT -> CutCornerShape(14.dp)
                  Pin3DStyle.FLOATING_GLASS_CUBES,
                  Pin3DStyle.CRYPTEX_CYLINDER,
                  Pin3DStyle.SCRAMBLED_3D_MATRIX -> RoundedCornerShape(14.dp)
                  else -> CircleShape
                }

                Box(
                  modifier = Modifier
                    .size(64.dp)
                    .testTag("pattern_node_$nodeIndex")
                    .semantics {
                      role = Role.Button
                      contentDescription = "Pattern node ${nodeIndex + 1}"
                    }
                    .clickable(enabled = enabled) {
                      if (!selectedNodes.contains(nodeIndex)) {
                        val updated = selectedNodes.toMutableList()
                        val lastNode = updated.lastOrNull()
                        if (lastNode != null) {
                          val mid = findIntermediate3DNode(lastNode, nodeIndex)
                          if (mid != null && !updated.contains(mid)) {
                            updated.add(mid)
                          }
                        }
                        updated.add(nodeIndex)
                        onPatternChanged(updated)
                        if (updated.size >= 4) {
                          onPatternComplete(updated)
                        }
                      }
                    },
                  contentAlignment = Alignment.Center
                ) {
                  // 3D Node Plinth Shadow
                  Box(
                    modifier = Modifier
                      .offset(y = 4.dp)
                      .size(46.dp)
                      .clip(nodeShape)
                      .background(
                        if (isSelected) activeColor.copy(alpha = 0.55f) else Color(0xFF07080C)
                      )
                  )

                  // 3D Node Top Cap
                  Box(
                    modifier = Modifier
                      .offset(y = if (isSelected) 2.dp else 0.dp)
                      .graphicsLayer {
                        scaleX = nodeScale
                        scaleY = nodeScale
                      }
                      .size(46.dp)
                      .clip(nodeShape)
                      .background(
                        Brush.linearGradient(
                          colors = if (isSelected) {
                            listOf(
                              activeColor.copy(alpha = 0.55f),
                              Color(0xFF1A1D26),
                              activeColor.copy(alpha = 0.35f)
                            )
                          } else {
                            listOf(
                              Color(0xFF2B2F3C),
                              Color(0xFF151821),
                              Color(0xFF0C0E14)
                            )
                          }
                        )
                      )
                      .border(
                        width = if (isSelected) 2.dp else 1.2.dp,
                        brush = Brush.verticalGradient(
                          listOf(
                            Color(0xFFFFF6D6).copy(alpha = if (isSelected) 0.95f else 0.45f),
                            if (isSelected) activeColor else activeColor.copy(alpha = 0.45f)
                          )
                        ),
                        shape = nodeShape
                      ),
                    contentAlignment = Alignment.Center
                  ) {
                    // Style-specific 3D node core ornament
                    Canvas(modifier = Modifier.fillMaxSize()) {
                      val c = Offset(size.width / 2f, size.height / 2f)
                      val r = size.minDimension * 0.34f
                      when (style) {
                        Pin3DStyle.TITAN_GEAR_KEYPAD,
                        Pin3DStyle.BANK_VAULT_DIAL,
                        Pin3DStyle.ROTARY_SAFE_LOCK -> {
                          for (t in 0 until 8) {
                            val a = (t * 45f) * (PI / 180f).toFloat()
                            drawLine(
                              color = if (isSelected) activeColor else activeColor.copy(alpha = 0.35f),
                              start = Offset(c.x + cos(a) * (r * 0.7f), c.y + sin(a) * (r * 0.7f)),
                              end = Offset(c.x + cos(a) * (r * 1.1f), c.y + sin(a) * (r * 1.1f)),
                              strokeWidth = 2.dp.toPx(),
                              cap = StrokeCap.Round
                            )
                          }
                        }
                        Pin3DStyle.HONEYCOMB_ARMOR,
                        Pin3DStyle.ARC_REACTOR_CORE -> {
                          val hex = Path().apply {
                            for (i in 0 until 6) {
                              val a = (i * 60f - 30f) * (PI / 180f).toFloat()
                              val px = c.x + cos(a) * r
                              val py = c.y + sin(a) * r
                              if (i == 0) moveTo(px, py) else lineTo(px, py)
                            }
                            close()
                          }
                          drawPath(
                            path = hex,
                            color = if (isSelected) activeColor else activeColor.copy(alpha = 0.3f),
                            style = Stroke(width = 1.5.dp.toPx())
                          )
                        }
                        else -> {
                          drawCircle(
                            color = if (isSelected) activeColor.copy(alpha = 0.4f) else activeColor.copy(alpha = 0.18f),
                            radius = r,
                            style = Stroke(width = 1.5.dp.toPx())
                          )
                        }
                      }
                    }

                    if (isSelected) {
                      Box(
                        modifier = Modifier
                          .size(18.dp)
                          .clip(CircleShape)
                          .background(activeColor),
                        contentAlignment = Alignment.Center
                      ) {
                        Text(
                          text = "${orderIndex + 1}",
                          style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold
                          ),
                          color = Color(0xFF090A0F)
                        )
                      }
                    } else {
                      Box(
                        modifier = Modifier
                          .size(10.dp)
                          .clip(CircleShape)
                          .background(activeColor.copy(alpha = 0.65f))
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

private fun findHit3DNode(pos: Offset, width: Float, height: Float): Int? {
  val cellW = width / 3f
  val cellH = height / 3f
  val hitRadius = minOf(cellW, cellH) * 0.42f
  for (node in 0 until 9) {
    val row = node / 3
    val col = node % 3
    val center = Offset(col * cellW + cellW / 2f, row * cellH + cellH / 2f)
    if (hypot(pos.x - center.x, pos.y - center.y) <= hitRadius) {
      return node
    }
  }
  return null
}

private fun findIntermediate3DNode(from: Int, to: Int): Int? {
  val r1 = from / 3
  val c1 = from % 3
  val r2 = to / 3
  val c2 = to % 3
  if ((r1 + r2) % 2 == 0 && (c1 + c2) % 2 == 0) {
    val midR = (r1 + r2) / 2
    val midC = (c1 + c2) / 2
    return midR * 3 + midC
  }
  return null
}

/**
 * Interactive 3D Alphanumeric Password Vault Chamber that adapts its 3D cipher tumblers,
 * metallic beveled input housing, and 3D physical extruded unlock key to the active [Pin3DStyle].
 *
 * Preserves `inputTestTag` and `submitButtonTestTag` for 100% compatibility with existing tests.
 */
@Composable
fun Realistic3DPasswordVaultBox(
  style: Pin3DStyle,
  enteredPassword: String,
  onPasswordChange: (String) -> Unit,
  passwordVisible: Boolean,
  onTogglePasswordVisibility: () -> Unit,
  onSubmit: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  isError: Boolean = false,
  inputTestTag: String = "intercept_input_password",
  submitButtonTestTag: String = "btn_intercept_submit_password",
  visibilityToggleTestTag: String = "btn_toggle_password_visibility",
  submitButtonLabel: String = "UNLOCK 3D VAULT"
) {
  val tokens = LocalCyberThemeTokens.current
  val (soundEngine, view) = rememberAppSoundPlayer()
  val focusManager = LocalFocusManager.current
  val accentColor = Color(style.accentColorHex)
  val activeColor = if (isError) StatusAlert else accentColor

  val chamberShape = when (style) {
    Pin3DStyle.HONEYCOMB_ARMOR,
    Pin3DStyle.ARC_REACTOR_CORE,
    Pin3DStyle.CYBER_HUD_COCKPIT -> CutCornerShape(18.dp)
    else -> RoundedCornerShape(20.dp)
  }

  Column(
    modifier = modifier.fillMaxWidth(),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    // 1. 3D Mechanical Cipher Tumbler Housing
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .clip(chamberShape)
        .background(
          Brush.verticalGradient(
            listOf(
              Color(0xFF1E212B),
              Color(0xFF0E1016),
              Color(0xFF08090D)
            )
          )
        )
        .border(
          width = 1.5.dp,
          brush = Brush.verticalGradient(
            listOf(
              Color(0xFFFFF5D6).copy(alpha = 0.7f),
              activeColor.copy(alpha = 0.85f),
              activeColor.copy(alpha = 0.25f)
            )
          ),
          shape = chamberShape
        )
        .padding(14.dp)
    ) {
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        // Live 3D Character Cipher Drums (visualizes up to 8 character slots in 3D)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "3D CIPHER TUMBLERS (${style.badge})",
            style = MaterialTheme.typography.labelSmall,
            color = activeColor
          )
          Text(
            text = "${enteredPassword.length} CHARS",
            style = MaterialTheme.typography.labelSmall,
            color = tokens.textSecondary
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          val slotCount = 8
          for (i in 0 until slotCount) {
            val hasChar = i < enteredPassword.length
            val charToShow = if (hasChar) {
              if (passwordVisible) enteredPassword[i].toString() else "✦"
            } else {
              "•"
            }
            Box(
              modifier = Modifier
                .weight(1f)
                .height(38.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(
                  Brush.verticalGradient(
                    if (hasChar) {
                      listOf(activeColor.copy(alpha = 0.32f), Color(0xFF141720), activeColor.copy(alpha = 0.22f))
                    } else {
                      listOf(Color(0xFF222530), Color(0xFF0E1015))
                    }
                  )
                )
                .border(
                  width = if (hasChar) 1.5.dp else 1.dp,
                  color = if (hasChar) activeColor else tokens.surfaceBorder,
                  shape = RoundedCornerShape(8.dp)
                ),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = charToShow,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = if (hasChar) Color(0xFFFFF8DC) else tokens.textMuted,
                textAlign = TextAlign.Center
              )
            }
          }
        }

        // 2. 3D Beveled Alphanumeric Input Field
        OutlinedTextField(
          value = enteredPassword,
          onValueChange = onPasswordChange,
          label = { Text("Enter Alphanumeric Vault Password") },
          leadingIcon = {
            Icon(Icons.Default.Security, contentDescription = null, tint = activeColor)
          },
          trailingIcon = {
            Row(verticalAlignment = Alignment.CenterVertically) {
              if (enteredPassword.isNotEmpty()) {
                IconButton(onClick = {
                  soundEngine.playClick(view)
                  onPasswordChange("")
                }) {
                  Icon(
                    imageVector = Icons.Default.Clear,
                    contentDescription = "Clear password",
                    tint = tokens.textMuted
                  )
                }
              }
              IconButton(
                onClick = {
                  soundEngine.playClick(view)
                  onTogglePasswordVisibility()
                },
                modifier = Modifier.testTag(visibilityToggleTestTag)
              ) {
                Icon(
                  imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                  contentDescription = "Toggle password visibility",
                  tint = activeColor
                )
              }
            }
          },
          visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
          singleLine = true,
          keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
          keyboardActions = KeyboardActions(onDone = {
            focusManager.clearFocus()
            onSubmit()
          }),
          enabled = enabled,
          colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = tokens.textPrimary,
            unfocusedTextColor = tokens.textPrimary,
            focusedContainerColor = Color(0xFF11131A),
            unfocusedContainerColor = Color(0xFF11131A),
            focusedBorderColor = activeColor,
            unfocusedBorderColor = activeColor.copy(alpha = 0.45f),
            focusedLabelColor = activeColor,
            unfocusedLabelColor = tokens.textSecondary,
            cursorColor = activeColor
          ),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag(inputTestTag)
        )
      }
    }

    // 3. 3D Physical Extruded Vault Unlock Key
    var isKeyPressed by remember { mutableStateOf(false) }
    val (soundEngine, view) = rememberAppSoundPlayer()
    val keyPressOffset = 0f
    val canSubmit = enabled && enteredPassword.isNotBlank()

    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(60.dp)
        .testTag(submitButtonTestTag)
        .semantics {
          role = Role.Button
          contentDescription = submitButtonLabel
        }
        .pointerInput(canSubmit) {
          if (!canSubmit) return@pointerInput
          detectTapGestures(
            onPress = {
              isKeyPressed = true
              soundEngine.playClick(view)
              tryAwaitRelease()
              isKeyPressed = false
            },
            onTap = {
              focusManager.clearFocus()
              onSubmit()
            }
          )
        },
      contentAlignment = Alignment.TopCenter
    ) {
      // 3D Extruded Bottom Sidewall
      Box(
        modifier = Modifier
          .offset(y = 6.dp)
          .fillMaxWidth()
          .height(54.dp)
          .clip(chamberShape)
          .background(
            if (canSubmit) activeColor.copy(alpha = 0.5f) else Color(0xFF0A0B0F)
          )
          .border(1.dp, activeColor.copy(alpha = 0.4f), chamberShape)
      )

      // 3D Top Beveled Key Cap
      Box(
        modifier = Modifier
          .offset { IntOffset(0, keyPressOffset.roundToInt()) }
          .fillMaxWidth()
          .height(54.dp)
          .clip(chamberShape)
          .background(
            Brush.linearGradient(
              colors = if (canSubmit) {
                listOf(
                  activeColor.copy(alpha = 0.38f),
                  Color(0xFF1A1D26),
                  activeColor.copy(alpha = 0.28f)
                )
              } else {
                listOf(Color(0xFF1C1E26), Color(0xFF101218))
              }
            )
          )
          .border(
            width = 1.5.dp,
            color = if (canSubmit) activeColor else tokens.surfaceBorder,
            shape = chamberShape
          ),
        contentAlignment = Alignment.Center
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Center
        ) {
          Icon(
            imageVector = Icons.Default.LockOpen,
            contentDescription = null,
            tint = if (canSubmit) activeColor else tokens.textMuted,
            modifier = Modifier.size(20.dp)
          )
          Spacer(modifier = Modifier.width(10.dp))
          Text(
            text = submitButtonLabel,
            style = MaterialTheme.typography.titleSmall.copy(
              fontWeight = FontWeight.ExtraBold,
              letterSpacing = 1.sp
            ),
            color = if (canSubmit) tokens.textPrimary else tokens.textMuted
          )
        }
      }
    }
  }
}
