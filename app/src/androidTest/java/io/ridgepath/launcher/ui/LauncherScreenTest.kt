package io.ridgepath.launcher.ui

import androidx.compose.ui.test.assertExists
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test

class LauncherScreenTest {
  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun defaultHomeCard_explainsSafeEnrollment() {
    composeTestRule.setContent { DefaultHomeTestContent() }
    composeTestRule.onNodeWithText("Try it safely").assertExists()
    composeTestRule.onNodeWithText("Choose").assertExists()
  }
}

@androidx.compose.runtime.Composable
private fun DefaultHomeTestContent() {
  LauncherTheme { DefaultHomeCard(onRequestHomeRole = {}) }
}
