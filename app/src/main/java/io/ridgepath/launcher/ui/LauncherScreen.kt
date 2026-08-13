package io.ridgepath.launcher.ui

import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.ridgepath.launcher.model.GestureDirection
import io.ridgepath.launcher.model.HomeItem
import io.ridgepath.launcher.model.IconGesture
import io.ridgepath.launcher.model.InstalledApp
import io.ridgepath.launcher.model.classifyIconGesture
import kotlin.math.abs

@Composable
fun LauncherScreen(viewModel: LauncherViewModel, onRequestHomeRole: () -> Unit) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  var drawerApp by remember { mutableStateOf<InstalledApp?>(null) }
  var homeItem by remember { mutableStateOf<HomeItem?>(null) }
  var pickerRequest by remember { mutableStateOf<PickerRequest?>(null) }
  var showHiddenApps by remember { mutableStateOf(false) }

  if (state.drawerOpen) {
    AppDrawer(
      apps = state.apps,
      hiddenCount = state.hiddenApps.size,
      query = state.searchQuery,
      onQueryChange = viewModel::setSearchQuery,
      onBack = viewModel::closeDrawer,
      onLaunch = viewModel::launch,
      onConfigure = { drawerApp = it },
      onShowHidden = { showHiddenApps = true },
    )
  } else {
    HomeScreen(
      items = state.homeItems,
      isDefaultHome = state.isDefaultHome,
      onRequestHomeRole = onRequestHomeRole,
      onOpenDrawer = viewModel::openDrawer,
      onLaunch = viewModel::launch,
      onSwipe = viewModel::launchGesture,
      onConfigure = { homeItem = it },
    )
  }

  drawerApp?.let { app ->
    DrawerAppDialog(
      app = app,
      isPinned = state.homeItems.any { it.app.component == app.component },
      onDismiss = { drawerApp = null },
      onPin = {
        viewModel.pin(app.component)
        drawerApp = null
      },
      onHide = {
        viewModel.setHidden(app.component, true)
        drawerApp = null
      },
    )
  }

  homeItem?.let { item ->
    HomeItemDialog(
      item = item,
      onDismiss = { homeItem = null },
      onChooseTarget = { direction ->
        pickerRequest = PickerRequest(item, direction)
        homeItem = null
      },
      onClearTarget = { direction -> viewModel.setGestureTarget(item.app.component, direction, null) },
      onRemove = {
        viewModel.unpin(item.app.component)
        homeItem = null
      },
    )
  }

  pickerRequest?.let { request ->
    AppPickerDialog(
      apps = state.apps + state.hiddenApps,
      title = "Swipe ${request.direction.name.lowercase()} opens",
      onDismiss = { pickerRequest = null },
      onPick = { target ->
        viewModel.setGestureTarget(request.item.app.component, request.direction, target.component)
        pickerRequest = null
      },
    )
  }

  if (showHiddenApps) {
    HiddenAppsDialog(
      apps = state.hiddenApps,
      onDismiss = { showHiddenApps = false },
      onUnhide = { viewModel.setHidden(it.component, false) },
    )
  }
}

@Composable
private fun HomeScreen(
  items: List<HomeItem>,
  isDefaultHome: Boolean,
  onRequestHomeRole: () -> Unit,
  onOpenDrawer: () -> Unit,
  onLaunch: (android.content.ComponentName) -> Unit,
  onSwipe: (android.content.ComponentName, GestureDirection) -> Unit,
  onConfigure: (HomeItem) -> Unit,
) {
  Scaffold(
    modifier = Modifier.fillMaxSize(),
    bottomBar = {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp),
        horizontalArrangement = Arrangement.Center,
      ) {
        Button(onClick = onOpenDrawer) { Text("Apps") }
      }
    },
  ) { padding ->
    Column(
      modifier =
        Modifier.fillMaxSize()
          .padding(padding)
          .padding(horizontal = 12.dp)
          .homeSwipe(onSwipeUp = onOpenDrawer),
    ) {
      if (!isDefaultHome) {
        DefaultHomeCard(onRequestHomeRole)
      }

      if (items.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          Text(
            text = "Swipe up or tap Apps, then hold an app to add it here.",
            modifier = Modifier.padding(32.dp),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyLarge,
          )
        }
      } else {
        LazyVerticalGrid(
          columns = GridCells.Fixed(5),
          modifier = Modifier.fillMaxHeight(),
          verticalArrangement = Arrangement.spacedBy(14.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(items, key = { it.app.component.flattenToString() }) { item ->
            HomeAppTile(
              item = item,
              onTap = { onLaunch(item.app.component) },
              onLongPress = { onConfigure(item) },
              onSwipeUp = { onSwipe(item.app.component, GestureDirection.UP) },
              onSwipeDown = { onSwipe(item.app.component, GestureDirection.DOWN) },
            )
          }
        }
      }
    }
  }
}

@Composable
internal fun DefaultHomeCard(onRequestHomeRole: () -> Unit) {
  Card(
    modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 12.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text("Try it safely", style = MaterialTheme.typography.titleMedium)
        Text("Choose RidgePath Launcher as the home app when you are ready.")
      }
      Spacer(Modifier.width(12.dp))
      Button(onClick = onRequestHomeRole) { Text("Choose") }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppDrawer(
  apps: List<InstalledApp>,
  hiddenCount: Int,
  query: String,
  onQueryChange: (String) -> Unit,
  onBack: () -> Unit,
  onLaunch: (android.content.ComponentName) -> Unit,
  onConfigure: (InstalledApp) -> Unit,
  onShowHidden: () -> Unit,
) {
  val keyboard = LocalSoftwareKeyboardController.current
  val filtered = remember(apps, query) { apps.filter { it.label.contains(query, ignoreCase = true) } }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Apps") },
        navigationIcon = { TextButton(onClick = onBack) { Text("Home") } },
        actions = { TextButton(onClick = onShowHidden) { Text("Hidden ($hiddenCount)") } },
      )
    },
  ) { padding ->
    Column(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 12.dp)) {
      OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text("Search apps") },
        singleLine = true,
        keyboardActions = KeyboardActions(onDone = { keyboard?.hide() }),
      )
      Spacer(Modifier.height(12.dp))
      LazyVerticalGrid(
        columns = GridCells.Fixed(6),
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        items(filtered, key = { it.component.flattenToString() }) { app ->
          DrawerAppTile(app = app, onTap = { onLaunch(app.component) }, onLongPress = { onConfigure(app) })
        }
      }
    }
  }
}

@Composable
private fun HomeAppTile(
  item: HomeItem,
  onTap: () -> Unit,
  onLongPress: () -> Unit,
  onSwipeUp: () -> Unit,
  onSwipeDown: () -> Unit,
) {
  Box(
    modifier =
      Modifier.fillMaxWidth()
        .height(72.dp)
        .launcherGestures(onTap, onLongPress, onSwipeUp, onSwipeDown)
        .semantics {
          contentDescription = item.app.label
          role = Role.Button
        },
    contentAlignment = Alignment.Center,
  ) {
    AppIcon(icon = item.app.icon, label = item.app.label, size = 56)
  }
}

@Composable
private fun DrawerAppTile(app: InstalledApp, onTap: () -> Unit, onLongPress: () -> Unit) {
  Column(
    modifier =
      Modifier.fillMaxWidth()
        .height(82.dp)
        .launcherGestures(onTap, onLongPress, {}, {})
        .semantics {
          contentDescription = app.label
          role = Role.Button
        },
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    AppIcon(icon = app.icon, label = app.label, size = 46)
    Spacer(Modifier.height(4.dp))
    Text(
      text = app.label,
      maxLines = 2,
      overflow = TextOverflow.Ellipsis,
      textAlign = TextAlign.Center,
      style = MaterialTheme.typography.labelSmall,
    )
  }
}

@Composable
private fun AppIcon(icon: Drawable, label: String, size: Int) {
  val image = remember(icon) { icon.toBitmap(width = 144, height = 144).asImageBitmap() }
  Image(bitmap = image, contentDescription = label, modifier = Modifier.size(size.dp))
}

@Composable
private fun DrawerAppDialog(
  app: InstalledApp,
  isPinned: Boolean,
  onDismiss: () -> Unit,
  onPin: () -> Unit,
  onHide: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(app.label) },
    text = {
      Column {
        Text(if (isPinned) "This app is already on the home screen." else "Add this app to the home screen without a label.")
        Spacer(Modifier.height(8.dp))
        Text("Hiding affects only this launcher's app drawer.")
      }
    },
    confirmButton = {
      if (!isPinned) TextButton(onClick = onPin) { Text("Add to home") }
    },
    dismissButton = {
      Row {
        TextButton(onClick = onHide) { Text("Hide") }
        TextButton(onClick = onDismiss) { Text("Cancel") }
      }
    },
  )
}

@Composable
private fun HomeItemDialog(
  item: HomeItem,
  onDismiss: () -> Unit,
  onChooseTarget: (GestureDirection) -> Unit,
  onClearTarget: (GestureDirection) -> Unit,
  onRemove: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(item.app.label) },
    text = {
      Column {
        GestureSetting("Swipe up", item.swipeUp, GestureDirection.UP, onChooseTarget, onClearTarget)
        Spacer(Modifier.height(8.dp))
        GestureSetting("Swipe down", item.swipeDown, GestureDirection.DOWN, onChooseTarget, onClearTarget)
      }
    },
    confirmButton = { TextButton(onClick = onDismiss) { Text("Done") } },
    dismissButton = { TextButton(onClick = onRemove) { Text("Remove from home") } },
  )
}

@Composable
private fun GestureSetting(
  title: String,
  target: InstalledApp?,
  direction: GestureDirection,
  onChooseTarget: (GestureDirection) -> Unit,
  onClearTarget: (GestureDirection) -> Unit,
) {
  Column {
    Text(title, style = MaterialTheme.typography.titleSmall)
    Text(target?.label ?: "No action", style = MaterialTheme.typography.bodyMedium)
    Row {
      TextButton(onClick = { onChooseTarget(direction) }) { Text("Choose app") }
      if (target != null) TextButton(onClick = { onClearTarget(direction) }) { Text("Clear") }
    }
  }
}

@Composable
private fun AppPickerDialog(
  apps: List<InstalledApp>,
  title: String,
  onDismiss: () -> Unit,
  onPick: (InstalledApp) -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(title) },
    text = {
      LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 440.dp)) {
        items(apps.sortedBy { it.label.lowercase() }, key = { it.component.flattenToString() }) { app ->
          TextButton(onClick = { onPick(app) }, modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
              AppIcon(icon = app.icon, label = app.label, size = 34)
              Spacer(Modifier.width(12.dp))
              Text(app.label)
            }
          }
        }
      }
    },
    confirmButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}

@Composable
private fun HiddenAppsDialog(apps: List<InstalledApp>, onDismiss: () -> Unit, onUnhide: (InstalledApp) -> Unit) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Hidden apps") },
    text = {
      if (apps.isEmpty()) {
        Text("No apps are hidden.")
      } else {
        LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 440.dp)) {
          items(apps, key = { it.component.flattenToString() }) { app ->
            Row(
              modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              AppIcon(icon = app.icon, label = app.label, size = 34)
              Spacer(Modifier.width(12.dp))
              Text(app.label, modifier = Modifier.weight(1f))
              TextButton(onClick = { onUnhide(app) }) { Text("Unhide") }
            }
          }
        }
      }
    },
    confirmButton = { TextButton(onClick = onDismiss) { Text("Done") } },
  )
}

private data class PickerRequest(val item: HomeItem, val direction: GestureDirection)

private fun Modifier.homeSwipe(onSwipeUp: () -> Unit): Modifier =
  pointerInput(onSwipeUp) {
    awaitEachGesture {
      val down = awaitFirstDown(requireUnconsumed = true)
      var change: PointerInputChange? = down
      var deltaY = 0f
      do {
        val event = awaitPointerEvent()
        change = event.changes.firstOrNull { it.id == down.id }
        if (change != null) deltaY += change.positionChange().y
      } while (change?.pressed == true)

      if (deltaY <= -72.dp.toPx()) onSwipeUp()
    }
  }

private fun Modifier.launcherGestures(
  onTap: () -> Unit,
  onLongPress: () -> Unit,
  onSwipeUp: () -> Unit,
  onSwipeDown: () -> Unit,
): Modifier =
  pointerInput(onTap, onLongPress, onSwipeUp, onSwipeDown) {
    awaitEachGesture {
      val down = awaitFirstDown(requireUnconsumed = false)
      var change: PointerInputChange? = down
      var deltaY = 0f
      do {
        val event = awaitPointerEvent()
        change = event.changes.firstOrNull { it.id == down.id }
        if (change != null) {
          deltaY += change.positionChange().y
          if (abs(deltaY) > viewConfiguration.touchSlop) change.consume()
        }
      } while (change?.pressed == true)

      val endTime = change?.uptimeMillis ?: down.uptimeMillis
      when (classifyIconGesture(deltaY, endTime - down.uptimeMillis, 48.dp.toPx())) {
        IconGesture.TAP -> onTap()
        IconGesture.LONG_PRESS -> onLongPress()
        IconGesture.SWIPE_UP -> onSwipeUp()
        IconGesture.SWIPE_DOWN -> onSwipeDown()
      }
    }
  }
