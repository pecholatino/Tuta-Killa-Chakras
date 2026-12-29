package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MoonGoldWarm

private val UnifiedCardBg = Color(0xFF141933)

@Composable
fun ChakraTopBar(
  backLabel: String = "Atrás",
  backTestTag: String,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier =
      modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Surface(
      modifier =
        Modifier
          .minimumInteractiveComponentSize()
          .clip(RoundedCornerShape(14.dp))
          .clickable(onClick = onBack)
          .testTag(backTestTag),
      shape = RoundedCornerShape(14.dp),
      color = UnifiedCardBg,
      border = BorderStroke(1.1.dp, MoonGoldWarm.copy(alpha = 0.65f)),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
          contentDescription = backLabel,
          tint = MoonGoldWarm,
          modifier = Modifier.size(16.dp),
        )
        Text(
          text = backLabel,
          color = MoonGoldWarm,
          fontSize = 13.sp,
          fontWeight = FontWeight.Bold,
        )
      }
    }

    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
      TutaKillaCompactHeader()
    }

    Spacer(modifier = Modifier.width(6.dp))
  }
}

@Composable
fun rememberActiveTabFlash(label: String): Float {
  val transition = rememberInfiniteTransition(label = label)
  val alpha by
    transition.animateFloat(
      initialValue = 0.35f,
      targetValue = 1.0f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 620, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "${label}_alpha",
    )
  return alpha
}

@Composable
fun FlashingActiveDot(
  color: Color,
  flash: Float,
  size: Dp = 6.dp,
) {
  Box(
    modifier =
      Modifier
        .size(size)
        .alpha(flash)
        .clip(CircleShape)
        .background(color)
  )
}
