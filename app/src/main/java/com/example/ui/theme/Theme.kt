package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val SketchColorScheme = lightColorScheme(
  primary = InkBlack,
  onPrimary = PaperCream,
  primaryContainer = InkCharcoal,
  onPrimaryContainer = PaperCream,
  secondary = PencilMedium,
  onSecondary = PaperCream,
  secondaryContainer = PaperSurface,
  onSecondaryContainer = InkBlack,
  tertiary = InkCharcoal,
  onTertiary = PaperCream,
  background = PaperCream,
  onBackground = InkBlack,
  surface = PaperCard,
  onSurface = InkBlack,
  surfaceVariant = PaperSurface,
  onSurfaceVariant = PencilMedium,
  outline = InkBlack,
  outlineVariant = PencilLight,
)

@Composable
fun ChordSketchTheme(
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = SketchColorScheme,
    typography = SketchTypography,
    content = content,
  )
}
