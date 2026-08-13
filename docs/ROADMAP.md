# Roadmap

The roadmap is organized around usable, independently testable releases. It does not promise dates.

## 0.1 — Functional foundation

- Default-home enrollment.
- Installed-app discovery and launch.
- Unlabeled home icons.
- Per-icon swipe-up and swipe-down app targets.
- Searchable drawer and locally hidden apps.
- Public privacy, security, architecture, and contribution boundaries.

## 0.2 — Durable workspace

- Versioned configuration storage and migrations.
- Reorderable home grid, configurable row/column counts, multiple pages, and dock.
- Robust handling of app uninstall, reinstall, rename, and activity changes.
- Rotation and process-death tests.

## 0.3 — Actions and folders

- Typed actions: app, Android shortcut, folder-first-item, and safe system actions.
- Home and drawer folders.
- Gesture conflict handling, haptics, and accessible non-gesture alternatives.

## 0.4 — Widgets

- `AppWidgetHost` lifecycle and stable host ID.
- User-approved binding, provider configuration, resizing, and ID cleanup.
- Android 12+ responsive widget-size options.

## 0.5 — Portability

- Human-readable, versioned export format.
- Redacted diagnostics and an export preview that identifies device-specific references.
- Explicit import conflict handling for missing apps, shortcuts, and widgets.

## Later

- Work-profile and multi-user support through `LauncherApps`.
- Optional drawer categories and usage-based suggestions.
- Notification dots after a narrowly scoped permission and privacy review.
- User-approved notification/recent-app gestures where supported by public Android APIs or a clearly disclosed accessibility service.

## Non-goals

- Importing proprietary launcher backups directly.
- Bundling any person's installed-app list, layout, wallpaper, or device data.
- Requiring Play Store distribution, an account, analytics, or a hosted service.
- Silently requesting broad permissions for gestures that Android does not expose to ordinary apps.
