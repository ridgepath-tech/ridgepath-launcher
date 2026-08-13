package io.ridgepath.launcher.data

import android.content.ComponentName
import android.content.Context
import androidx.core.content.edit
import io.ridgepath.launcher.model.GestureDirection

class LauncherStore(context: Context) {
  private val preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

  fun pinnedComponents(): List<ComponentName> =
    preferences
      .getString(KEY_PINNED, null)
      .orEmpty()
      .lineSequence()
      .mapNotNull(ComponentName::unflattenFromString)
      .distinct()
      .toList()

  fun pin(component: ComponentName) {
    val components = pinnedComponents().toMutableList()
    if (component !in components) {
      components += component
      savePinned(components)
    }
  }

  fun unpin(component: ComponentName) {
    savePinned(pinnedComponents().filterNot { it == component })
    setGestureTarget(component, GestureDirection.UP, null)
    setGestureTarget(component, GestureDirection.DOWN, null)
  }

  fun hiddenComponents(): Set<ComponentName> =
    preferences
      .getStringSet(KEY_HIDDEN, emptySet())
      .orEmpty()
      .mapNotNull(ComponentName::unflattenFromString)
      .toSet()

  fun setHidden(component: ComponentName, hidden: Boolean) {
    val components = hiddenComponents().toMutableSet()
    if (hidden) components += component else components -= component
    preferences.edit { putStringSet(KEY_HIDDEN, components.map(ComponentName::flattenToString).toSet()) }
  }

  fun gestureTarget(component: ComponentName, direction: GestureDirection): ComponentName? =
    preferences.getString(gestureKey(component, direction), null)?.let(ComponentName::unflattenFromString)

  fun setGestureTarget(component: ComponentName, direction: GestureDirection, target: ComponentName?) {
    preferences.edit {
      if (target == null) remove(gestureKey(component, direction))
      else putString(gestureKey(component, direction), target.flattenToString())
    }
  }

  private fun savePinned(components: List<ComponentName>) {
    preferences.edit { putString(KEY_PINNED, components.joinToString("\n", transform = ComponentName::flattenToString)) }
  }

  private fun gestureKey(component: ComponentName, direction: GestureDirection): String =
    "$KEY_GESTURE_PREFIX${component.flattenToString()}.${direction.name.lowercase()}"

  private companion object {
    const val PREFERENCES_NAME = "launcher_config"
    const val KEY_PINNED = "pinned_components"
    const val KEY_HIDDEN = "hidden_components"
    const val KEY_GESTURE_PREFIX = "gesture."
  }
}
