package io.ridgepath.launcher.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import io.ridgepath.launcher.model.InstalledApp

interface LauncherRepository {
  fun installedApps(): List<InstalledApp>

  fun launch(component: ComponentName): Boolean
}

class AndroidLauncherRepository(private val context: Context) : LauncherRepository {
  private val packageManager: PackageManager = context.packageManager

  @Suppress("DEPRECATION")
  override fun installedApps(): List<InstalledApp> {
    val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)

    return packageManager
      .queryIntentActivities(launcherIntent, PackageManager.MATCH_ALL)
      .asSequence()
      .filter { it.activityInfo.packageName != context.packageName }
      .map { resolveInfo ->
        InstalledApp(
          label = resolveInfo.loadLabel(packageManager).toString(),
          component = ComponentName(resolveInfo.activityInfo.packageName, resolveInfo.activityInfo.name),
          icon = resolveInfo.loadIcon(packageManager),
        )
      }
      .distinctBy { it.component }
      .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.label })
      .toList()
  }

  override fun launch(component: ComponentName): Boolean =
    runCatching {
        val intent =
          Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LAUNCHER)
            .setComponent(component)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        context.startActivity(intent)
      }
      .isSuccess
}
