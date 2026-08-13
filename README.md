# RidgePath Launcher

RidgePath Launcher is an independent, open-source Android home-screen replacement focused on a small set of configurable behaviors: clean unlabeled home icons, per-icon swipe actions, and an app drawer where selected apps can be hidden.

The project is in early development. Version `0.1.0` is a functional foundation, not a complete replacement for a mature launcher.

## What works now

- Registers as an Android home app and opens the system's default-home chooser.
- Discovers and launches installed apps.
- Shows an app drawer with labels and search.
- Adds apps to a five-column home grid with labels hidden.
- Assigns another app to an icon's swipe-up or swipe-down gesture.
- Hides selected apps from the drawer and provides a screen to unhide them.
- Stores configuration locally and starts with an empty, generic configuration.

From the drawer, hold an app to add or hide it. On the home screen, hold an icon to configure its swipe actions or remove it. Swipe up on open home-screen space to open the drawer.

## What is planned

- Multiple home pages, configurable grids, docks, and infinite page wrapping.
- Folders, including a gesture that opens the first folder item.
- Android app shortcuts as gesture targets.
- User-approved system gestures such as notifications and recent apps.
- App-widget hosting through `AppWidgetHost`.
- Drawer folders and categories.
- Explicit export and import of a portable launcher configuration.
- Work-profile and multi-user support.
- Accessibility, rotation, backup, and recovery hardening.

See [docs/ROADMAP.md](docs/ROADMAP.md) for the implementation sequence and [ARCHITECTURE.md](ARCHITECTURE.md) for the code boundaries.

## Build

Requirements:

- JDK 17
- Android SDK Platform 37
- Windows, macOS, or Linux

Run:

```text
python scripts/public_release_check.py
./gradlew testDebugUnitTest lintDebug assembleDebug
```

On Windows PowerShell:

```powershell
python scripts/public_release_check.py
.\gradlew.bat testDebugUnitTest lintDebug assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Try it without replacing your current setup

Install the debug APK, open **RidgePath Launcher** from the normal app drawer, and add a few test icons. Do not choose it as the default home app until the test layout is usable. Android's home-app chooser can switch back to the previous launcher at any time through **Settings > Apps > Default apps > Home app**.

No release APK, automated device installation, or default-launcher change is performed by this repository.

## Privacy and public-repository boundary

The source tree contains no exported launcher backup, installed-app inventory, device identifier, wallpaper, screenshot, signing key, or personal layout. User configuration remains in private app storage and Android backup is disabled for the current MVP.

The ignore rules also reject common local audit, screenshot, signing, and Nova backup locations. See [PRIVACY.md](PRIVACY.md) before attaching diagnostics to an issue.

## Independence

This project is not affiliated with or endorsed by Nova Launcher, Google, or any device manufacturer. Product names are used only to describe compatibility or user-facing migration concepts. No Nova code, assets, backups, or proprietary configuration are included.

## Contributing

Issues and pull requests are welcome. Start with [CONTRIBUTING.md](CONTRIBUTING.md), especially the privacy and reproducibility rules.

## License

[MIT](LICENSE) © 2026 RidgePath Technologies.
