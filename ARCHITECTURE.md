# Architecture

RidgePath Launcher currently uses one Android application module and a deliberately small set of boundaries.

## Runtime flow

1. `MainActivity` hosts the Compose UI and requests Android's `ROLE_HOME` through the system-owned chooser.
2. `LauncherViewModel` combines installed apps with local launcher configuration.
3. `AndroidLauncherRepository` discovers and launches explicit launcher activities.
4. `LauncherStore` persists pinned components, hidden drawer components, and per-icon gesture targets in app-private preferences.
5. `LauncherScreen` renders either the unlabeled home grid or the labeled, searchable app drawer.

## Configuration model

App identities are stored as flattened Android `ComponentName` values rather than human-readable labels. Labels can change with locale or app updates; the package/activity pair is the launch identity.

The current model supports three actions on each home item:

- tap: launch the item's primary component;
- swipe up: optionally launch another component; and
- swipe down: optionally launch another component.

Hiding an app affects only the drawer. It does not uninstall, disable, or block the app, and it does not remove a pinned home item.

## Intended next boundaries

- Replace preference encoding with a versioned configuration repository before export/import is introduced.
- Add profile-aware app identities using `LauncherApps` and `UserHandle`.
- Add a typed action engine for app components, shortcuts, folders, and system actions.
- Keep workspace layout, widget-host state, and drawer organization behind separate repositories.
- Put platform capabilities that require user consent, such as accessibility-backed system gestures, behind explicit adapters and disclosure screens.

## Security and privacy posture

The launcher is local-first. It has no network permission, analytics SDK, account system, or cloud sync. Configuration backup is disabled until an explicit, inspectable export format exists. Public fixtures and tests must use invented package names and generic labels.
