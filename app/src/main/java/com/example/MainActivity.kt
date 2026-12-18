package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        Surface(
          modifier = Modifier.fillMaxSize(),
          color = MaterialTheme.colorScheme.background,
        ) {
          HiScreen()
        }
      }
    }
  }
}

@Composable
fun HiScreen(modifier: Modifier = Modifier) {
  val primaryColor = MaterialTheme.colorScheme.primary
  val backgroundColor = MaterialTheme.colorScheme.background
  val onBackgroundColor = MaterialTheme.colorScheme.onBackground
  val haptic = LocalHapticFeedback.current
  val scope = rememberCoroutineScope()

  var waveCount by rememberSaveable { mutableIntStateOf(0) }
  var appeared by remember { mutableIntStateOf(0) }

  val scale = remember { Animatable(1f) }
  val rotation = remember { Animatable(0f) }
  val rippleProgress = remember { Animatable(1f) }

  val breathingTransition = rememberInfiniteTransition(label = "glow_breath")
  val glowScale by
    breathingTransition.animateFloat(
      initialValue = 0.92f,
      targetValue = 1.08f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "glow_scale",
    )

  LaunchedEffect(Unit) { appeared = 1 }

  val hiDescription = stringResource(R.string.greeting_content_description)
  val hiText = stringResource(R.string.greeting_hi)
  val interactionSource = remember { MutableInteractionSource() }

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .drawBehind {
          val center = Offset(size.width / 2f, size.height / 2f)
          val maxRadius = size.minDimension * 0.62f * glowScale
          drawCircle(
            brush =
              Brush.radialGradient(
                colors =
                  listOf(
                    primaryColor.copy(alpha = 0.14f),
                    primaryColor.copy(alpha = 0.04f),
                    backgroundColor.copy(alpha = 0f),
                  ),
                center = center,
                radius = maxRadius,
              ),
            radius = maxRadius,
            center = center,
          )
        }
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.Center,
  ) {
    // Subtle expanding ripple ring on tap
    Canvas(modifier = Modifier.fillMaxSize()) {
      val progress = rippleProgress.value
      if (progress < 1f) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension * (0.14f + 0.38f * progress)
        drawCircle(
          color = primaryColor.copy(alpha = (1f - progress) * 0.35f),
          radius = radius,
          center = center,
          style = Stroke(width = (3.dp.toPx()) * (1f - progress * 0.5f)),
        )
      }
    }

    AnimatedVisibility(
      visible = appeared == 1,
      enter = fadeIn(animationSpec = tween(durationMillis = 600)),
    ) {
      Row(
        modifier =
          Modifier.testTag("hi_greeting_button")
            .semantics(mergeDescendants = true) { contentDescription = hiDescription }
            .clickable(
              interactionSource = interactionSource,
              indication = null,
              role = Role.Button,
            ) {
              waveCount += 1
              haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              scope.launch {
                rippleProgress.snapTo(0f)
                rippleProgress.animateTo(
                  targetValue = 1f,
                  animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
                )
              }
              scope.launch {
                scale.snapTo(0.92f)
                scale.animateTo(
                  targetValue = 1f,
                  animationSpec =
                    spring(
                      dampingRatio = Spring.DampingRatioMediumBouncy,
                      stiffness = Spring.StiffnessMediumLow,
                    ),
                )
              }
              scope.launch {
                val direction = if (waveCount % 2 == 0) 6f else -6f
                rotation.snapTo(direction)
                rotation.animateTo(
                  targetValue = 0f,
                  animationSpec =
                    spring(
                      dampingRatio = Spring.DampingRatioMediumBouncy,
                      stiffness = Spring.StiffnessLow,
                    ),
                )
              }
            }
            .graphicsLayer {
              scaleX = scale.value
              scaleY = scale.value
              rotationZ = rotation.value
            }
            .padding(horizontal = 32.dp, vertical = 24.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.Bottom,
      ) {
        Text(
          text = hiText,
          style = MaterialTheme.typography.displayLarge,
          color = onBackgroundColor,
          modifier = Modifier.testTag("hi_greeting_text"),
        )
        Text(
          text = ".",
          style = MaterialTheme.typography.displayLarge,
          color = primaryColor,
        )
      }
    }
  }
}

@Preview(showBackground = true, name = "Light")
@Composable
fun HiScreenPreviewLight() {
  MyApplicationTheme(darkTheme = false) {
    Surface(color = MaterialTheme.colorScheme.background) { HiScreen() }
  }
}

@Preview(showBackground = true, name = "Dark")
@Composable
fun HiScreenPreviewDark() {
  MyApplicationTheme(darkTheme = true) {
    Surface(color = MaterialTheme.colorScheme.background) { HiScreen() }
  }
}
