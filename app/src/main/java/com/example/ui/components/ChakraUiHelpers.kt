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
import androidx.compose.foundation.layout.Column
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
import com.example.ui.theme.CreamText
import com.example.ui.theme.DeepNightCard
import com.example.ui.theme.MoonAmber
import com.example.ui.theme.MoonGold
import com.example.ui.theme.MoonGoldWarm
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.NightIndigoBg
import com.example.ui.theme.SlateCardSurface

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
      color = DeepNightCard,
      border = BorderStroke(1.dp, MoonGoldWarm.copy(alpha = 0.65f)),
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

/**
 * Unified dark section card matching CustomFrequencyScreen.
 */
@Composable
fun TutaSectionCard(
  title: String,
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    color = DeepNightCard,
    border = BorderStroke(1.dp, MoonAmber.copy(alpha = 0.28f)),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Text(
        text = title,
        fontSize = 14.sp,
        fontWeight = FontWeight.ExtraBold,
        color = MoonGold,
      )
      content()
    }
  }
}

/**
 * Unified pill selector matching CustomFrequencyScreen's SelectablePill.
 */
@Composable
fun TutaOptionPill(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  testTag: String? = null,
  leadingDotColor: Color? = null,
) {
  Surface(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .clip(CircleShape)
        .clickable(onClick = onClick)
        .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
    shape = CircleShape,
    color = if (selected) MoonGold else NightIndigoBg,
    border =
      BorderStroke(
        width = if (selected) 1.5.dp else 1.dp,
        color = if (selected) MoonGold else Color.White.copy(alpha = 0.20f),
      ),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
    ) {
      if (leadingDotColor != null) {
        Box(
          modifier =
            Modifier
              .size(8.dp)
              .clip(CircleShape)
              .background(if (selected) NightIndigoBg else leadingDotColor)
        )
      }
      Text(
        text = label,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = if (selected) NightIndigoBg else CreamText,
        maxLines = 1,
      )
    }
  }
}

/**
 * Unified stacked option row (used for Sound Mode and Journey Mode) matching
 * CustomFrequencyScreen section 2.
 */
@Composable
fun TutaSelectableRowCard(
  title: String,
  subtitle: String,
  selected: Boolean,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
  leading: (@Composable () -> Unit)? = null,
) {
  Surface(
    modifier =
      modifier
        .fillMaxWidth()
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(14.dp))
        .clickable(onClick = onClick)
        .testTag(testTag),
    shape = RoundedCornerShape(14.dp),
    color = if (selected) SlateCardSurface else NightIndigoBg,
    border =
      BorderStroke(
        width = if (selected) 1.5.dp else 1.dp,
        color = if (selected) MoonGold else Color.White.copy(alpha = 0.14f),
      ),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      if (leading != null) {
        leading()
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          fontSize = 13.5.sp,
          fontWeight = FontWeight.Bold,
          color = if (selected) MoonGold else Color.White,
        )
        Text(
          text = subtitle,
          fontSize = 11.5.sp,
          lineHeight = 15.sp,
          color = if (selected) CreamText else MutedLavender,
        )
      }
      if (selected) {
        Surface(shape = CircleShape, color = MoonGold) {
          Text(
            text = "Activo",
            color = NightIndigoBg,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Black,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
      }
    }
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
