package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.DarkestEmerald
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.Emerald
import com.example.ui.theme.Gold
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldMuted
import com.example.ui.theme.Ivory
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay

/** Signature matrimonial arch silhouette: domed circular top, softly rounded bottom corners. */
class ArchShape(private val bottomCornerRadius: Dp = 20.dp) : Shape {
  override fun createOutline(
    size: Size,
    layoutDirection: LayoutDirection,
    density: Density,
  ): Outline {
    val w = size.width
    val h = size.height
    val bottomR = with(density) { bottomCornerRadius.toPx().coerceAtMost(w * 0.25f) }
    val archRadius = (w / 2f).coerceAtMost(h * 0.55f)

    val path =
      Path().apply {
        moveTo(0f, archRadius)
        // Left shoulder up into circular crown
        cubicTo(
          0f,
          archRadius * 0.35f,
          w * 0.18f,
          0f,
          w / 2f,
          0f,
        )
        // Crown down to right shoulder
        cubicTo(
          w * 0.82f,
          0f,
          w,
          archRadius * 0.35f,
          w,
          archRadius,
        )
        lineTo(w, h - bottomR)
        quadraticTo(w, h, w - bottomR, h)
        lineTo(bottomR, h)
        quadraticTo(0f, h, 0f, h - bottomR)
        close()
      }
    return Outline.Generic(path)
  }
}

@Composable
fun GeometricPatternBackground(
  modifier: Modifier = Modifier,
  lineColor: Color = Gold.copy(alpha = 0.08f),
  showParticles: Boolean = true,
) {
  val infiniteTransition = rememberInfiniteTransition(label = "bg_pattern")
  val drift by
    infiniteTransition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 22000, easing = LinearEasing),
          repeatMode = RepeatMode.Restart,
        ),
      label = "pattern_drift",
    )
  val pulse by
    infiniteTransition.animateFloat(
      initialValue = 0.25f,
      targetValue = 0.85f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "particle_pulse",
    )

  Canvas(modifier = modifier) {
    val tile = 54.dp.toPx()
    val shiftX = drift * tile
    val shiftY = drift * tile * 0.5f
    val cols = (size.width / tile).toInt() + 3
    val rows = (size.height / tile).toInt() + 3

    for (r in -1..rows) {
      for (c in -1..cols) {
        val cx = c * tile + shiftX % tile
        val cy = r * tile + shiftY % tile
        val half = tile * 0.36f
        val diamond =
          Path().apply {
            moveTo(cx, cy - half)
            lineTo(cx + half, cy)
            lineTo(cx, cy + half)
            lineTo(cx - half, cy)
            close()
          }
        drawPath(diamond, color = lineColor, style = Stroke(width = 1.dp.toPx()))
        drawCircle(
          color = lineColor.copy(alpha = lineColor.alpha * 1.3f),
          radius = 1.6.dp.toPx(),
          center = Offset(cx, cy),
        )
      }
    }

    if (showParticles) {
      val particleSeeds =
        listOf(
          Triple(0.14f, 0.18f, 2.2f),
          Triple(0.84f, 0.22f, 2.6f),
          Triple(0.24f, 0.62f, 1.8f),
          Triple(0.76f, 0.70f, 2.4f),
          Triple(0.50f, 0.12f, 2.0f),
          Triple(0.90f, 0.86f, 1.9f),
          Triple(0.12f, 0.84f, 2.1f),
        )
      particleSeeds.forEachIndexed { idx, (fx, fy, radiusDp) ->
        val angle = (drift * 2f * Math.PI + idx * 0.9).toFloat()
        val px = size.width * fx + cos(angle) * 8.dp.toPx()
        val py = size.height * fy + sin(angle) * 12.dp.toPx()
        val alpha = (0.18f + 0.38f * pulse) * if (idx % 2 == 0) 1f else 0.7f
        drawCircle(
          color = GoldBright.copy(alpha = alpha),
          radius = radiusDp.dp.toPx(),
          center = Offset(px, py),
        )
      }
    }
  }
}

@Composable
fun OrnamentalDivider(
  modifier: Modifier = Modifier,
  lineColor: Color = Gold,
  diamondColor: Color = Gold,
  lineWidth: Dp = 56.dp,
) {
  val lineProgress = remember { Animatable(0f) }
  LaunchedEffect(Unit) {
    lineProgress.animateTo(
      targetValue = 1f,
      animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
    )
  }

  Row(
    modifier = modifier,
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.Center,
  ) {
    Box(
      modifier =
        Modifier.width(lineWidth * lineProgress.value)
          .height(1.5.dp)
          .background(
            Brush.horizontalGradient(
              colors = listOf(Color.Transparent, lineColor.copy(alpha = 0.85f))
            )
          )
    )
    Spacer(modifier = Modifier.width(10.dp))
    Box(
      modifier =
        Modifier.size(4.dp).clip(CircleShape).background(diamondColor.copy(alpha = 0.65f))
    )
    Spacer(modifier = Modifier.width(8.dp))
    Box(
      modifier =
        Modifier.size(9.dp)
          .rotate(45f)
          .background(diamondColor)
          .border(1.dp, GoldBright.copy(alpha = 0.7f))
    )
    Spacer(modifier = Modifier.width(8.dp))
    Box(
      modifier =
        Modifier.size(4.dp).clip(CircleShape).background(diamondColor.copy(alpha = 0.65f))
    )
    Spacer(modifier = Modifier.width(10.dp))
    Box(
      modifier =
        Modifier.width(lineWidth * lineProgress.value)
          .height(1.5.dp)
          .background(
            Brush.horizontalGradient(
              colors = listOf(lineColor.copy(alpha = 0.85f), Color.Transparent)
            )
          )
    )
  }
}

@Composable
fun BiodataSectionHeader(
  eyebrow: String,
  title: String,
  darkSurface: Boolean,
  modifier: Modifier = Modifier,
) {
  val titleColor = if (darkSurface) Ivory else Emerald
  val eyebrowColor = if (darkSurface) GoldBright else Gold

  Column(
    modifier = modifier.fillMaxWidth(),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      text = eyebrow,
      style = MaterialTheme.typography.labelMedium,
      color = eyebrowColor,
      textAlign = TextAlign.Center,
      letterSpacing = 2.6.sp,
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = title,
      style = MaterialTheme.typography.headlineLarge,
      color = titleColor,
      textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(12.dp))
    OrnamentalDivider(
      lineColor = if (darkSurface) GoldBright else Gold,
      diamondColor = if (darkSurface) GoldBright else Gold,
    )
  }
}

@Composable
fun ArchPhotoFrame(
  bitmap: Bitmap?,
  onPickPhoto: () -> Unit,
  onRemovePhoto: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val archShape = remember { ArchShape(20.dp) }
  val infiniteTransition = rememberInfiniteTransition(label = "photo_glow")
  val glowAlpha by
    infiniteTransition.animateFloat(
      initialValue = 0.35f,
      targetValue = 0.75f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "arch_glow",
    )

  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Box(
      modifier =
        Modifier.size(width = 232.dp, height = 286.dp)
          .border(width = 1.5.dp, color = Gold.copy(alpha = glowAlpha), shape = archShape)
          .padding(6.dp)
          .clip(archShape)
          .background(
            Brush.verticalGradient(
              colors = listOf(Emerald, DeepEmerald, DarkestEmerald)
            )
          )
          .border(width = 2.dp, color = GoldBright.copy(alpha = 0.85f), shape = archShape)
          .clickable(onClick = onPickPhoto)
          .testTag("groom_photo_frame"),
      contentAlignment = Alignment.Center,
    ) {
      if (bitmap != null) {
        Image(
          bitmap = bitmap.asImageBitmap(),
          contentDescription = stringResource(R.string.cd_groom_photo),
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
      } else {
        Column(
          modifier = Modifier.fillMaxSize().padding(20.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          Box(
            modifier =
              Modifier.size(72.dp)
                .clip(CircleShape)
                .background(Gold.copy(alpha = 0.14f))
                .border(1.5.dp, GoldBright.copy(alpha = 0.55f), CircleShape),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.Person,
              contentDescription = stringResource(R.string.cd_photo_placeholder),
              tint = GoldBright,
              modifier = Modifier.size(38.dp),
            )
          }
          Spacer(modifier = Modifier.height(16.dp))
          Text(
            text = stringResource(R.string.photo_placeholder_title),
            style = MaterialTheme.typography.titleMedium,
            color = Ivory,
            textAlign = TextAlign.Center,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = stringResource(R.string.photo_placeholder_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = GoldBright.copy(alpha = 0.85f),
            textAlign = TextAlign.Center,
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    Row(
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      OutlinedButton(
        onClick = onPickPhoto,
        modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("upload_photo_button"),
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, Gold.copy(alpha = 0.75f)),
        colors =
          ButtonDefaults.outlinedButtonColors(
            containerColor = DeepEmerald.copy(alpha = 0.65f),
            contentColor = GoldBright,
          ),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.AddAPhoto,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text =
            stringResource(
              if (bitmap == null) R.string.action_upload_photo else R.string.action_change_photo
            ),
          style = MaterialTheme.typography.labelLarge,
        )
      }

      if (bitmap != null) {
        OutlinedButton(
          onClick = onRemovePhoto,
          modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("remove_photo_button"),
          shape = RoundedCornerShape(50),
          border = BorderStroke(1.dp, Ivory.copy(alpha = 0.35f)),
          colors =
            ButtonDefaults.outlinedButtonColors(
              containerColor = DeepEmerald.copy(alpha = 0.5f),
              contentColor = Ivory.copy(alpha = 0.9f),
            ),
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.DeleteOutline,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.action_remove_photo),
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }
    }
  }
}

@Composable
fun BiodataDetailCard(
  label: String,
  value: String,
  icon: ImageVector,
  darkSurface: Boolean,
  delayMillis: Int = 0,
  modifier: Modifier = Modifier,
) {
  val visible = remember { androidx.compose.runtime.mutableStateOf(false) }
  LaunchedEffect(Unit) {
    delay(delayMillis.toLong())
    visible.value = true
  }

  val containerColor =
    if (darkSurface) Emerald.copy(alpha = 0.88f) else MaterialTheme.colorScheme.surface
  val borderColor = if (darkSurface) Gold.copy(alpha = 0.42f) else GoldMuted
  val labelColor = if (darkSurface) GoldBright.copy(alpha = 0.88f) else MaterialTheme.colorScheme.onSurfaceVariant
  val valueColor = if (darkSurface) Ivory else MaterialTheme.colorScheme.onSurface
  val iconBg = if (darkSurface) Gold.copy(alpha = 0.16f) else Gold.copy(alpha = 0.12f)
  val iconTint = if (darkSurface) GoldBright else Emerald

  AnimatedVisibility(
    visible = visible.value,
    enter =
      fadeIn(animationSpec = tween(durationMillis = 420)) +
        slideInVertically(
          initialOffsetY = { it / 4 },
          animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        ),
    modifier = modifier,
  ) {
    Surface(
      modifier = Modifier.fillMaxWidth(),
      shape = MaterialTheme.shapes.medium,
      color = containerColor,
      border = BorderStroke(1.dp, borderColor),
      shadowElevation = if (darkSurface) 2.dp else 4.dp,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier =
            Modifier.size(44.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(iconBg)
              .border(1.dp, Gold.copy(alpha = 0.35f), RoundedCornerShape(12.dp)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(22.dp),
          )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = labelColor,
            letterSpacing = 1.2.sp,
          )
          Spacer(modifier = Modifier.height(3.dp))
          Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = valueColor,
          )
        }
      }
    }
  }
}

@Composable
fun PillActionButton(
  text: String,
  icon: ImageVector?,
  onClick: () -> Unit,
  testTag: String,
  containerColor: Color,
  contentColor: Color,
  borderColor: Color? = null,
  modifier: Modifier = Modifier,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by
    animateFloatAsState(
      targetValue = if (isPressed) 0.96f else 1f,
      animationSpec = spring(stiffness = Spring.StiffnessMedium),
      label = "button_press_scale",
    )

  Button(
    onClick = onClick,
    interactionSource = interactionSource,
    modifier =
      modifier.scale(scale).defaultMinSize(minHeight = 50.dp).testTag(testTag),
    shape = RoundedCornerShape(50),
    colors =
      ButtonDefaults.buttonColors(
        containerColor = containerColor,
        contentColor = contentColor,
      ),
    border = borderColor?.let { BorderStroke(1.2.dp, it) },
    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp, pressedElevation = 1.dp),
    contentPadding = PaddingValues(horizontal = 22.dp, vertical = 12.dp),
  ) {
    if (icon != null) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        modifier = Modifier.size(19.dp),
      )
      Spacer(modifier = Modifier.width(9.dp))
    }
    Text(
      text = text,
      style = MaterialTheme.typography.labelLarge,
    )
  }
}

@Composable
fun BiodataSplashOverlay(
  visible: Boolean,
  modifier: Modifier = Modifier,
) {
  AnimatedVisibility(
    visible = visible,
    enter = fadeIn(tween(200)),
    exit = fadeOut(tween(550)),
    modifier = modifier,
  ) {
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(
            Brush.verticalGradient(colors = listOf(DarkestEmerald, Emerald, DeepEmerald))
          ),
      contentAlignment = Alignment.Center,
    ) {
      GeometricPatternBackground(
        modifier = Modifier.fillMaxSize(),
        lineColor = Gold.copy(alpha = 0.09f),
        showParticles = true,
      )
      Column(
        modifier = Modifier.padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Text(
          text = stringResource(R.string.bismillah_greeting),
          style = MaterialTheme.typography.titleLarge,
          color = GoldBright,
          textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
          text = stringResource(R.string.profile_full_name),
          style = MaterialTheme.typography.displayMedium,
          color = Ivory,
          textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = stringResource(R.string.hero_subtitle),
          style = MaterialTheme.typography.labelMedium,
          color = GoldBright.copy(alpha = 0.9f),
          letterSpacing = 2.8.sp,
          textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(18.dp))
        OrnamentalDivider(lineWidth = 72.dp, lineColor = GoldBright, diamondColor = GoldBright)
      }
    }
  }
}
