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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
import com.example.ui.theme.SuccessEmerald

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
        .padding(horizontal = 12.dp, vertical = 6.dp),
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
 * Shared smooth pulsing flash value (0f..1f) matching CustomFrequencyScreen.
 */
@Composable
fun rememberSelectionFlash(label: String = "active_tab_flash"): Float {
  val transition = rememberInfiniteTransition(label = label)
  val progress by
    transition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 550, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "${label}_progress",
    )
  return progress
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
 * Unified pill selector matching CustomFrequencyScreen's SelectablePill,
 * with automatic flashing glow when selected.
 */
@Composable
fun TutaOptionPill(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  testTag: String? = null,
  leadingDotColor: Color? = null,
  flashProgress: Float? = null,
) {
  val flash =
    if (selected) flashProgress ?: rememberSelectionFlash("pill_flash")
    else 0f
  val brightGold = lerp(MoonGold, Color.White, 0.36f)
  val bgColor =
    if (selected) lerp(MoonAmber, brightGold, flash)
    else NightIndigoBg
  val borderColor =
    if (selected) lerp(MoonGold, Color.White, flash)
    else Color.White.copy(alpha = 0.20f)

  Surface(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .clip(CircleShape)
        .clickable(onClick = onClick)
        .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
    shape = CircleShape,
    color = bgColor,
    shadowElevation = if (selected) (2f + 4f * flash).dp else 0.dp,
    border =
      BorderStroke(
        width = if (selected) (1.5f + 0.7f * flash).dp else 1.dp,
        color = borderColor,
      ),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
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
 * CustomFrequencyScreen section 2, with automatic flashing highlight when selected.
 */
@Composable
fun TutaSelectableRowCard(
  title: String,
  subtitle: String,
  selected: Boolean,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
  flashProgress: Float? = null,
  leading: (@Composable () -> Unit)? = null,
) {
  val flash =
    if (selected) flashProgress ?: rememberSelectionFlash("row_flash")
    else 0f
  val brightGold = lerp(MoonGold, Color.White, 0.36f)
  val bgColor =
    if (selected) lerp(SlateCardSurface, MoonAmber.copy(alpha = 0.28f), flash)
    else NightIndigoBg
  val borderColor =
    if (selected) lerp(MoonGold, Color.White, flash)
    else Color.White.copy(alpha = 0.14f)

  Surface(
    modifier =
      modifier
        .fillMaxWidth()
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(14.dp))
        .clickable(onClick = onClick)
        .testTag(testTag),
    shape = RoundedCornerShape(14.dp),
    color = bgColor,
    border =
      BorderStroke(
        width = if (selected) (1.5f + 0.8f * flash).dp else 1.dp,
        color = borderColor,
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
        Surface(
          shape = CircleShape,
          color = lerp(MoonAmber, brightGold, flash),
        ) {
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

/**
 * Compact step bar for guided wizards (Voz -> Sonido -> Tiempo -> Listo).
 * Active step flashes smoothly so the user always sees where they are.
 */
@Composable
fun TutaWizardStepBar(
  steps: List<String>,
  currentStep: Int,
  flashProgress: Float,
  onStepClick: ((Int) -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val brightGold = lerp(MoonGold, Color.White, 0.36f)
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(6.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    steps.forEachIndexed { idx, label ->
      val isActive = idx == currentStep
      val isDone = idx < currentStep
      val bg =
        when {
          isActive -> lerp(MoonAmber, brightGold, flashProgress)
          isDone -> DeepNightCard
          else -> DeepNightCard.copy(alpha = 0.65f)
        }
      val border =
        when {
          isActive -> lerp(MoonGold, Color.White, flashProgress)
          isDone -> SuccessEmerald.copy(alpha = 0.65f)
          else -> Color.White.copy(alpha = 0.14f)
        }
      Surface(
        modifier =
          Modifier
            .weight(1f)
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .then(
              if (onStepClick != null && idx <= currentStep) {
                Modifier.clickable { onStepClick(idx) }
              } else Modifier
            ),
        shape = CircleShape,
        color = bg,
        border = BorderStroke(if (isActive) 1.5.dp else 1.dp, border),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 6.dp, vertical = 7.dp),
          horizontalArrangement = Arrangement.Center,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          if (isDone) {
            Icon(
              imageVector = Icons.Rounded.Check,
              contentDescription = null,
              tint = Color(0xFF6EE7B7),
              modifier = Modifier.size(12.dp),
            )
            Spacer(modifier = Modifier.width(3.dp))
          }
          Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (isActive || isDone) FontWeight.Bold else FontWeight.Medium,
            color =
              when {
                isActive -> NightIndigoBg
                isDone -> Color(0xFFA7F3D0)
                else -> MutedLavender
              },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
          )
        }
      }
    }
  }
}

/**
 * Compact dual navigation row for wizard steps: Retornar | Siguiente/Continuar.
 */
@Composable
fun TutaWizardNavRow(
  onBack: () -> Unit,
  onNext: () -> Unit,
  nextLabel: String = "Siguiente",
  backLabel: String = "Retornar",
  backTestTag: String = "btn_wizard_retornar",
  nextTestTag: String = "btn_wizard_siguiente",
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    OutlinedButton(
      onClick = onBack,
      modifier =
        Modifier
          .weight(1f)
          .minimumInteractiveComponentSize()
          .height(48.dp)
          .testTag(backTestTag),
      shape = RoundedCornerShape(14.dp),
      border = BorderStroke(1.dp, MoonAmber.copy(alpha = 0.6f)),
      contentPadding = PaddingValues(horizontal = 8.dp),
    ) {
      Icon(
        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
        contentDescription = null,
        tint = MoonGoldWarm,
        modifier = Modifier.size(16.dp),
      )
      Spacer(modifier = Modifier.width(5.dp))
      Text(
        text = backLabel,
        color = MoonGoldWarm,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
      )
    }

    Button(
      onClick = onNext,
      modifier =
        Modifier
          .weight(1f)
          .minimumInteractiveComponentSize()
          .height(48.dp)
          .testTag(nextTestTag),
      shape = RoundedCornerShape(14.dp),
      colors =
        ButtonDefaults.buttonColors(
          containerColor = MoonGold,
          contentColor = NightIndigoBg,
        ),
      contentPadding = PaddingValues(horizontal = 8.dp),
    ) {
      Text(
        text = nextLabel,
        fontSize = 13.sp,
        fontWeight = FontWeight.Black,
        maxLines = 1,
      )
      Spacer(modifier = Modifier.width(5.dp))
      Icon(
        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
        contentDescription = null,
        tint = NightIndigoBg,
        modifier = Modifier.size(16.dp),
      )
    }
  }
}

/**
 * Compact parameter summary line for the final confirmation step.
 */
@Composable
fun TutaSummaryRow(
  label: String,
  value: String,
  valueColor: Color = Color.White,
  dotColor: Color? = null,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      fontSize = 12.sp,
      color = MutedLavender,
    )
    Spacer(modifier = Modifier.width(12.dp))
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      if (dotColor != null) {
        Box(
          modifier =
            Modifier
              .size(8.dp)
              .clip(CircleShape)
              .background(dotColor)
        )
      }
      Text(
        text = value,
        fontSize = 12.5.sp,
        fontWeight = FontWeight.Bold,
        color = valueColor,
        textAlign = TextAlign.End,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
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
