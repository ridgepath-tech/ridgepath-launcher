# Privacy

RidgePath Launcher is designed to operate locally.

## Current behavior

- No network permission is declared.
- No analytics, advertising, crash-reporting, or account SDK is included.
- Pinned apps, hidden apps, and gesture assignments are stored in app-private preferences.
- Android cloud backup and device-to-device transfer are disabled for launcher preferences in the current MVP.
- Hiding an app only removes it from this launcher's drawer.

## Public contributions

Do not commit or attach:

- launcher backups or exported personal layouts;
- installed-app inventories or package lists from a real device;
- wallpapers, home-screen screenshots, or notification screenshots;
- device serial numbers, account names, email addresses, or local filesystem paths;
- signing keys, credentials, tokens, or private configuration.

Use invented package names such as `org.example.notes` and synthetic screenshots when a reproduction needs sample data.

## Diagnostics

Before sharing logs, remove component names, app labels, device identifiers, account information, and paths. A future release will provide a purpose-built redacted diagnostic export; until then, diagnostics should be reviewed manually.
