package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalCyberThemeTokens
import com.example.ui.theme.rememberAppSoundPlayer
import kotlin.math.hypot

@Composable
fun CyberPatternGrid(
  selectedNodes: List<Int>,
  onPatternChanged: (List<Int>) -> Unit,
  onPatternComplete: (List<Int>) -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  isError: Boolean = false
) {
  val tokens = LocalCyberThemeTokens.current
  val (soundEngine, view) = rememberAppSoundPlayer()
  var currentTouchPoint by remember { mutableStateOf<Offset?>(null) }

  val currentSelectedNodes by rememberUpdatedState(selectedNodes)
  val currentOnPatternChanged by rememberUpdatedState(onPatternChanged)
  val currentOnPatternComplete by rememberUpdatedState(onPatternComplete)

  Box(
    modifier = modifier
      .fillMaxWidth(0.85f)
      .aspectRatio(1f)
      .padding(16.dp)
      .testTag("pattern_grid_canvas")
      .pointerInput(enabled) {
        if (!enabled) return@pointerInput

        var activeDragNodes = listOf<Int>()

        detectDragGestures(
          onDragStart = { startOffset ->
            val w = size.width.toFloat()
            val h = size.height.toFloat()
            val startNode = findNodeNear(startOffset, w, h)
            currentTouchPoint = startOffset
            if (startNode != null) {
              activeDragNodes = listOf(startNode)
              soundEngine.playPatternNode(view, activeDragNodes.size)
              currentOnPatternChanged(activeDragNodes)
            } else {
              activeDragNodes = emptyList()
            }
          },
          onDrag = { change, _ ->
            change.consume()
            val currentOffset = change.position
            currentTouchPoint = currentOffset
            val w = size.width.toFloat()
            val h = size.height.toFloat()
            val node = findNodeNear(currentOffset, w, h)
            if (node != null && !activeDragNodes.contains(node)) {
              activeDragNodes = appendNodeWithIntermediate(activeDragNodes, node)
              soundEngine.playPatternNode(view, activeDragNodes.size)
              currentOnPatternChanged(activeDragNodes)
            }
          },
          onDragEnd = {
            currentTouchPoint = null
            val finalNodes = if (activeDragNodes.isNotEmpty()) activeDragNodes else currentSelectedNodes
            activeDragNodes = emptyList()
            currentOnPatternComplete(finalNodes)
          },
          onDragCancel = {
            currentTouchPoint = null
            val finalNodes = if (activeDragNodes.isNotEmpty()) activeDragNodes else currentSelectedNodes
            activeDragNodes = emptyList()
            currentOnPatternComplete(finalNodes)
          }
        )
      }
      .pointerInput(enabled) {
        if (!enabled) return@pointerInput
        detectTapGestures { tapOffset ->
          val w = size.width.toFloat()
          val h = size.height.toFloat()
          val node = findNodeNear(tapOffset, w, h)
          if (node != null) {
            val existing = currentSelectedNodes
            if (!existing.contains(node)) {
              val updated = appendNodeWithIntermediate(existing, node)
              soundEngine.playPatternNode(view, updated.size)
              currentOnPatternChanged(updated)
            }
          }
        }
      }
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height
      val stepX = w / 4f
      val stepY = h / 4f

      fun getNodeCenter(nodeIndex: Int): Offset {
        val col = nodeIndex % 3
        val row = nodeIndex / 3
        return Offset(stepX * (col + 1), stepY * (row + 1))
      }

      val lineColor = when {
        isError -> com.example.ui.theme.StatusAlert
        else -> tokens.primary
      }

      val glowColor = when {
        isError -> com.example.ui.theme.StatusAlert.copy(alpha = 0.25f)
        else -> tokens.accentGlow
      }

      // Draw connecting lines between visited nodes
      for (i in 0 until selectedNodes.size - 1) {
        val start = getNodeCenter(selectedNodes[i])
        val end = getNodeCenter(selectedNodes[i + 1])

        // Subtle outer halo line
        drawLine(
          color = glowColor,
          start = start,
          end = end,
          strokeWidth = 8.dp.toPx(),
          cap = StrokeCap.Round
        )

        // Core line
        drawLine(
          color = lineColor,
          start = start,
          end = end,
          strokeWidth = 3.dp.toPx(),
          cap = StrokeCap.Round
        )
      }

      // Draw line from last node to current touch point
      if (currentTouchPoint != null && selectedNodes.isNotEmpty()) {
        val lastNodeCenter = getNodeCenter(selectedNodes.last())
        drawLine(
          color = lineColor.copy(alpha = 0.6f),
          start = lastNodeCenter,
          end = currentTouchPoint!!,
          strokeWidth = 2.5.dp.toPx(),
          cap = StrokeCap.Round
        )
      }

      // Draw all 9 nodes
      for (node in 0..8) {
        val center = getNodeCenter(node)
        val isVisited = selectedNodes.contains(node)

        // Outer ring
        drawCircle(
          color = if (isVisited) lineColor.copy(alpha = 0.5f) else tokens.surfaceBorder,
          radius = 22.dp.toPx(),
          center = center,
          style = Stroke(width = if (isVisited) 1.8.dp.toPx() else 1.2.dp.toPx())
        )

        // Node core
        if (isVisited) {
          drawCircle(
            brush = Brush.radialGradient(
              colors = listOf(lineColor, glowColor),
              center = center,
              radius = 10.dp.toPx()
            ),
            radius = 8.dp.toPx(),
            center = center
          )
        } else {
          drawCircle(
            color = tokens.textMuted.copy(alpha = 0.7f),
            radius = 4.5.dp.toPx(),
            center = center
          )
        }
      }
    }
  }
}

private fun appendNodeWithIntermediate(existing: List<Int>, nextNode: Int): List<Int> {
  if (existing.contains(nextNode)) return existing
  if (existing.isEmpty()) return listOf(nextNode)

  val lastNode = existing.last()
  val r1 = lastNode / 3
  val c1 = lastNode % 3
  val r2 = nextNode / 3
  val c2 = nextNode % 3

  val result = existing.toMutableList()
  // If jumping across a collinear midpoint on the 3x3 grid, automatically include the midpoint
  if ((r1 + r2) % 2 == 0 && (c1 + c2) % 2 == 0) {
    val midRow = (r1 + r2) / 2
    val midCol = (c1 + c2) / 2
    val midNode = midRow * 3 + midCol
    if (midNode != lastNode && midNode != nextNode && !result.contains(midNode)) {
      result.add(midNode)
    }
  }
  result.add(nextNode)
  return result
}

private fun findNodeNear(offset: Offset, width: Float, height: Float): Int? {
  val stepX = width / 4f
  val stepY = height / 4f
  val hitRadius = (width.coerceAtMost(height) / 6.2f)

  var closestNode: Int? = null
  var closestDist = Float.MAX_VALUE

  for (node in 0..8) {
    val col = node % 3
    val row = node / 3
    val center = Offset(stepX * (col + 1), stepY * (row + 1))
    val dist = hypot(offset.x - center.x, offset.y - center.y)
    if (dist <= hitRadius && dist < closestDist) {
      closestDist = dist
      closestNode = node
    }
  }
  return closestNode
}
