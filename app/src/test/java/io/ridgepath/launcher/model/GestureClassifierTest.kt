package io.ridgepath.launcher.model

import org.junit.Assert.assertEquals
import org.junit.Test

class GestureClassifierTest {
  @Test
  fun upwardMotion_aboveThreshold_isSwipeUp() {
    assertEquals(IconGesture.SWIPE_UP, classifyIconGesture(-60f, 120L, 48f))
  }

  @Test
  fun downwardMotion_aboveThreshold_isSwipeDown() {
    assertEquals(IconGesture.SWIPE_DOWN, classifyIconGesture(60f, 120L, 48f))
  }

  @Test
  fun stationaryLongPress_isLongPress() {
    assertEquals(IconGesture.LONG_PRESS, classifyIconGesture(3f, 550L, 48f))
  }

  @Test
  fun shortSmallMotion_isTap() {
    assertEquals(IconGesture.TAP, classifyIconGesture(3f, 120L, 48f))
  }

  @Test
  fun swipe_takesPriorityOverLongPress() {
    assertEquals(IconGesture.SWIPE_UP, classifyIconGesture(-60f, 700L, 48f))
  }
}
