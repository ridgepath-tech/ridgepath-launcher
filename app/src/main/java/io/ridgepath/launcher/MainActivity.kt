package io.ridgepath.launcher

import android.app.role.RoleManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import io.ridgepath.launcher.ui.LauncherScreen
import io.ridgepath.launcher.ui.LauncherTheme
import io.ridgepath.launcher.ui.LauncherViewModel

class MainActivity : ComponentActivity() {
  private val viewModel: LauncherViewModel by viewModels()

  private val requestHomeRole =
    registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { viewModel.refresh() }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    setContent {
      LauncherTheme {
        LauncherScreen(
          viewModel = viewModel,
          onRequestHomeRole = ::requestHomeRole,
        )
      }
    }
  }

  override fun onResume() {
    super.onResume()
    viewModel.refresh()
  }

  private fun requestHomeRole() {
    val roleManager = getSystemService(RoleManager::class.java)
    if (roleManager.isRoleAvailable(RoleManager.ROLE_HOME) && !roleManager.isRoleHeld(RoleManager.ROLE_HOME)) {
      requestHomeRole.launch(roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME))
    }
  }
}
