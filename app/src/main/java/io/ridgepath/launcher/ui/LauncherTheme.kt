package io.ridgepath.launcher.ui

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val LightColors =
  lightColorScheme(
    primary = Color(0xFF315D4B),
    secondary = Color(0xFF4F6359),
    tertiary = Color(0xFF3D6373),
  )

private val DarkColors =
  darkColorScheme(
    primary = Color(0xFF9ED1B8),
    secondary = Color(0xFFB6CCC0),
    tertiary = Color(0xFFA5CDDF),
  )

@Composable
fun LauncherTheme(content: @Composable () -> Unit) {
  val context = LocalContext.current
  val dark = isSystemInDarkTheme()
  val colors =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else if (dark) {
      DarkColors
    } else {
      LightColors
    }

  MaterialTheme(colorScheme = colors, content = content)
}
