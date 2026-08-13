# Contributing

Thank you for helping make RidgePath Launcher useful and approachable.

## Development setup

1. Install JDK 17 and Android SDK Platform 37.
2. Clone the repository.
3. Run `./gradlew testDebugUnitTest lintDebug assembleDebug`.
4. Keep a second launcher installed while testing so the device can always return to a known-good home app.

## Pull requests

- Keep changes focused and explain the user-visible behavior.
- Add unit tests for configuration and gesture logic.
- Include emulator or device verification notes for Android lifecycle or launcher-role changes.
- Run tests, lint, the debug build, and `git diff --check` before opening a pull request.
- Use public Android APIs. If a capability needs accessibility access or another sensitive permission, document why, scope it narrowly, and provide a non-permission fallback.

## Privacy rules

All examples must be synthetic. Never include a real launcher backup, app inventory, folder name, wallpaper, screenshot, device ID, account, local path, signing artifact, or credential. Review [PRIVACY.md](PRIVACY.md) before publishing diagnostics.

## Compatibility

The minimum SDK is 29 and the current target SDK is 37. Changes should preserve behavior on the minimum API unless a documented roadmap decision raises it.
