package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = Color(0xFF8EDBB3),
    onPrimary = Color(0xFF0F3822),
    primaryContainer = Color(0xFF224A32),
    onPrimaryContainer = Color(0xFFD4E7DC),
    secondary = Color(0xFF8EDBB3),
    secondaryContainer = Color(0xFF2D4E3A),
    onSecondaryContainer = Color(0xFFE2ECE5),
    background = Color(0xFF111E15),
    surface = Color(0xFF17281D),
    onBackground = Color(0xFFE2ECE5),
    onSurface = Color(0xFFE2ECE5),
    surfaceVariant = Color(0xFF233529),
    onSurfaceVariant = Color(0xFFCCD6CE),
    outline = Color(0xFF425247)
  )

private val LightColorScheme =
  lightColorScheme(
    primary = SleekPrimary,
    onPrimary = SleekOnPrimary,
    primaryContainer = SleekPrimaryContainer,
    onPrimaryContainer = SleekOnPrimaryContainer,
    secondary = SleekPrimary,
    secondaryContainer = SleekSecondaryContainer,
    onSecondaryContainer = SleekOnSecondaryContainer,
    background = SleekBackground,
    surface = SleekSurface,
    onBackground = Color(0xFF13291B),
    onSurface = Color(0xFF13291B),
    surfaceVariant = SleekSurfaceVariant,
    onSurfaceVariant = SleekOnSurfaceVariant,
    error = SleekError,
    errorContainer = SleekErrorContainer,
    onErrorContainer = SleekOnErrorContainer,
    outline = SleekOutline
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = false,
  // Set to false by default to show our custom Sleek Interface style!
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }

      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
