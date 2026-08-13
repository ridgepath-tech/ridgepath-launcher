# Security Policy

## Supported versions

RidgePath Launcher is pre-release software. Security fixes are applied to the latest code on `main`.

## Reporting a vulnerability

Please use GitHub's private vulnerability reporting feature for this repository. Do not open a public issue containing exploit details, credentials, device data, or a real launcher configuration.

Include the affected commit, Android version, reproduction steps using synthetic data, and the impact. Remove package inventories, account details, local paths, screenshots, and device identifiers before submitting.

## Sensitive capability boundary

The current app has no network permission and does not request accessibility, notification-listener, device-administrator, or broad storage access. Any proposal to add one of these capabilities requires a documented threat analysis, a clear user-facing disclosure, narrow technical scope, and a permission-free fallback where practical.
