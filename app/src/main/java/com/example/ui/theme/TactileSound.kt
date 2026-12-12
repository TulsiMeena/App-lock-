package com.example.ui.theme

import android.view.View
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DelegatingNode
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import com.example.audio.AppSoundEngine
import kotlinx.coroutines.launch

val LocalAppSoundEngine = staticCompositionLocalOf<AppSoundEngine?> { null }

@Composable
fun rememberAppSoundPlayer(): Pair<AppSoundEngine, View> {
  val context = LocalContext.current
  val view = LocalView.current
  val engine = LocalAppSoundEngine.current ?: remember(context) { AppSoundEngine.getInstance(context) }
  return engine to view
}

/**
 * Wraps Material 3's ripple IndicationNodeFactory so any Button, Card, Chip, or clickable
 * surface using LocalIndication automatically plays a crisp tactile click sound + haptic feedback on press.
 */
class TactileSoundIndicationFactory(
  private val delegate: IndicationNodeFactory,
  private val soundEngine: AppSoundEngine,
  private val view: View
) : IndicationNodeFactory {

  override fun create(interactionSource: InteractionSource): DelegatableNode {
    val rippleNode = delegate.create(interactionSource)
    return TactileSoundIndicationNode(
      interactionSource = interactionSource,
      rippleNode = rippleNode,
      soundEngine = soundEngine,
      view = view
    )
  }

  override fun equals(other: Any?): Boolean {
    if (this === other) return true
    if (other !is TactileSoundIndicationFactory) return false
    return delegate == other.delegate && soundEngine === other.soundEngine && view === other.view
  }

  override fun hashCode(): Int {
    var result = delegate.hashCode()
    result = 31 * result + soundEngine.hashCode()
    result = 31 * result + view.hashCode()
    return result
  }
}

private class TactileSoundIndicationNode(
  private val interactionSource: InteractionSource,
  rippleNode: DelegatableNode,
  private val soundEngine: AppSoundEngine,
  private val view: View
) : DelegatingNode() {

  init {
    delegate(rippleNode)
  }

  override fun onAttach() {
    coroutineScope.launch {
      interactionSource.interactions.collect { interaction ->
        if (interaction is PressInteraction.Press) {
          soundEngine.playClick(view)
        }
      }
    }
  }
}
