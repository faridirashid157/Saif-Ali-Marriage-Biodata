package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val BiodataLightColorScheme =
  lightColorScheme(
    primary = Emerald,
    onPrimary = Ivory,
    primaryContainer = DeepEmerald,
    onPrimaryContainer = GoldBright,
    secondary = Gold,
    onSecondary = DarkestEmerald,
    secondaryContainer = IvoryTinted,
    onSecondaryContainer = Emerald,
    tertiary = WhatsAppGreen,
    onTertiary = Ivory,
    background = Ivory,
    onBackground = Ink,
    surface = IvoryCard,
    onSurface = Ink,
    surfaceVariant = IvoryTinted,
    onSurfaceVariant = SoftText,
    outline = GoldMuted,
    outlineVariant = GoldSubtle,
  )

private val BiodataDarkColorScheme =
  darkColorScheme(
    primary = Gold,
    onPrimary = DarkestEmerald,
    primaryContainer = DeepEmerald,
    onPrimaryContainer = Ivory,
    secondary = GoldBright,
    onSecondary = DarkestEmerald,
    secondaryContainer = DarkCardSurface,
    onSecondaryContainer = Ivory,
    tertiary = WhatsAppGreen,
    onTertiary = Ivory,
    background = DeepEmerald,
    onBackground = Ivory,
    surface = DarkCardSurface,
    onSurface = Ivory,
    surfaceVariant = Emerald,
    onSurfaceVariant = GoldBright,
    outline = GoldMuted,
    outlineVariant = GoldSubtle,
  )

val BiodataShapes =
  Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
  )

@Composable
fun SaifBiodataTheme(
  darkTheme: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) BiodataDarkColorScheme else BiodataLightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = SaifTypography,
    shapes = BiodataShapes,
    content = content,
  )
}
