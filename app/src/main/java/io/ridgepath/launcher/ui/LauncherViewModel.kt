package io.ridgepath.launcher.ui

import android.app.Application
import android.app.role.RoleManager
import android.content.ComponentName
import androidx.lifecycle.AndroidViewModel
import io.ridgepath.launcher.data.AndroidLauncherRepository
import io.ridgepath.launcher.data.LauncherRepository
import io.ridgepath.launcher.data.LauncherStore
import io.ridgepath.launcher.model.GestureDirection
import io.ridgepath.launcher.model.HomeItem
import io.ridgepath.launcher.model.InstalledApp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class LauncherUiState(
  val apps: List<InstalledApp> = emptyList(),
  val homeItems: List<HomeItem> = emptyList(),
  val hiddenApps: List<InstalledApp> = emptyList(),
  val drawerOpen: Boolean = false,
  val searchQuery: String = "",
  val isDefaultHome: Boolean = false,
)

class LauncherViewModel(application: Application) : AndroidViewModel(application) {
  private val repository: LauncherRepository = AndroidLauncherRepository(application)
  private val store = LauncherStore(application)
  private val roleManager = application.getSystemService(RoleManager::class.java)

  private val _uiState = MutableStateFlow(LauncherUiState())
  val uiState: StateFlow<LauncherUiState> = _uiState.asStateFlow()

  init {
    refresh()
  }

  fun refresh() {
    val apps = repository.installedApps()
    val byComponent = apps.associateBy(InstalledApp::component)
    val homeItems =
      store.pinnedComponents().mapNotNull { component ->
        byComponent[component]?.let { app ->
          HomeItem(
            app = app,
            swipeUp = store.gestureTarget(component, GestureDirection.UP)?.let(byComponent::get),
            swipeDown = store.gestureTarget(component, GestureDirection.DOWN)?.let(byComponent::get),
          )
        }
      }
    val hiddenComponents = store.hiddenComponents()

    _uiState.update { previous ->
      previous.copy(
        apps = apps.filterNot { it.component in hiddenComponents },
        homeItems = homeItems,
        hiddenApps = apps.filter { it.component in hiddenComponents },
        isDefaultHome = roleManager.isRoleAvailable(RoleManager.ROLE_HOME) && roleManager.isRoleHeld(RoleManager.ROLE_HOME),
      )
    }
  }

  fun openDrawer() {
    _uiState.update { it.copy(drawerOpen = true, searchQuery = "") }
  }

  fun closeDrawer() {
    _uiState.update { it.copy(drawerOpen = false, searchQuery = "") }
  }

  fun setSearchQuery(query: String) {
    _uiState.update { it.copy(searchQuery = query) }
  }

  fun launch(component: ComponentName) {
    repository.launch(component)
  }

  fun launchGesture(component: ComponentName, direction: GestureDirection) {
    store.gestureTarget(component, direction)?.let(repository::launch)
  }

  fun pin(component: ComponentName) {
    store.pin(component)
    refresh()
  }

  fun unpin(component: ComponentName) {
    store.unpin(component)
    refresh()
  }

  fun setHidden(component: ComponentName, hidden: Boolean) {
    store.setHidden(component, hidden)
    refresh()
  }

  fun setGestureTarget(component: ComponentName, direction: GestureDirection, target: ComponentName?) {
    store.setGestureTarget(component, direction, target)
    refresh()
  }
}
