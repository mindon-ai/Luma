package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.model.AppThemeMode

private fun lumaColorScheme(themeMode: AppThemeMode) =
  darkColorScheme(
    primary = LumaAmberPrimary,
    onPrimary = Color(0xFF1F1406),
    primaryContainer = LumaAmberContainer,
    onPrimaryContainer = Color(0xFFFFDFB8),
    secondary = LumaCoralSecondary,
    onSecondary = Color(0xFF280C12),
    secondaryContainer = LumaCoralContainer,
    onSecondaryContainer = Color(0xFFFFD9DF),
    tertiary = LumaVioletTertiary,
    onTertiary = Color(0xFF1A0F3B),
    tertiaryContainer = LumaVioletContainer,
    onTertiaryContainer = Color(0xFFE7DCFF),
    background =
      when (themeMode) {
        AppThemeMode.PURE_PITCH -> LumaPitchBg
        AppThemeMode.WARM_OBSIDIAN -> LumaObsidianBg
        AppThemeMode.SYSTEM_DARK -> Color(0xFF111016)
      },
    onBackground = LumaTextPrimary,
    surface =
      when (themeMode) {
        AppThemeMode.PURE_PITCH -> Color(0xFF0A0A0E)
        AppThemeMode.WARM_OBSIDIAN -> LumaSurface
        AppThemeMode.SYSTEM_DARK -> Color(0xFF181620)
      },
    onSurface = LumaTextPrimary,
    surfaceVariant = LumaSurfaceElevated,
    onSurfaceVariant = LumaTextSecondary,
    surfaceContainerLow = LumaSurface,
    surfaceContainer = LumaSurfaceElevated,
    surfaceContainerHigh = LumaSurfaceHighest,
    outline = LumaOutline,
    outlineVariant = LumaOutlineSubtle,
    error = LumaError,
    onError = Color(0xFF2A090A),
    errorContainer = LumaErrorContainer,
    onErrorContainer = Color(0xFFFFDAD9),
  )

val LumaShapes =
  Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp),
  )

@Composable
fun LumaTheme(
  themeMode: AppThemeMode = AppThemeMode.WARM_OBSIDIAN,
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = lumaColorScheme(themeMode),
    typography = LumaTypography,
    shapes = LumaShapes,
    content = content,
  )
}
