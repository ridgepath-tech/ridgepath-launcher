package io.ridgepath.launcher.model

import android.content.ComponentName
import android.graphics.drawable.Drawable

data class InstalledApp(
  val label: String,
  val component: ComponentName,
  val icon: Drawable,
)

data class HomeItem(
  val app: InstalledApp,
  val swipeUp: InstalledApp?,
  val swipeDown: InstalledApp?,
)

enum class GestureDirection {
  UP,
  DOWN,
}

enum class IconGesture {
  TAP,
  LONG_PRESS,
  SWIPE_UP,
  SWIPE_DOWN,
}

fun classifyIconGesture(
  deltaY: Float,
  durationMillis: Long,
  swipeThresholdPx: Float,
  longPressMillis: Long = 500L,
): IconGesture =
  when {
    deltaY <= -swipeThresholdPx -> IconGesture.SWIPE_UP
    deltaY >= swipeThresholdPx -> IconGesture.SWIPE_DOWN
    durationMillis >= longPressMillis -> IconGesture.LONG_PRESS
    else -> IconGesture.TAP
  }
