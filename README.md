# Figure Timer

**Adaptive recording and shift management for data collection operators.**

![Android](https://img.shields.io/badge/Android-supported-3DDC84?logo=android&logoColor=white) ![iOS](https://img.shields.io/badge/iOS-project_available-555?logo=apple) ![Capacitor](https://img.shields.io/badge/Capacitor-9-119EFF?logo=capacitor) ![Status](https://img.shields.io/badge/status-pilot-orange)

[Português](README.pt-BR.md) · [Changelog](CHANGELOG.md)

## Overview

Figure Timer helps data collection operators organize recording sessions, breaks and meals around their actual start time and daily recording target. It provides a live timer and performance history without requiring operators to manually calculate their remaining recording time.

## Screenshots

<table>
  <tr>
    <td align="center">
      <img src="assets/screenshots/splash-screen.png" width="220" alt="Figure Timer splash screen" />
      <br />
      <sub>Splash screen</sub>
    </td>
    <td align="center">
      <img src="assets/screenshots/shift-selection.png" width="220" alt="Shift selection screen" />
      <br />
      <sub>Shift selection</sub>
    </td>
    <td align="center">
      <img src="assets/screenshots/performance-weekly.png" width="220" alt="Weekly performance dashboard" />
      <br />
      <sub>Weekly performance dashboard</sub>
    </td>
  </tr>
</table>

## Features

- Morning and afternoon shift selection.
- Adaptive recording plans and daily goal tracking.
- Configurable breaks and meal scheduling.
- Automatic recording cutoff and warnings when a goal cannot fit within the shift.
- Daily and weekly performance history.
- Android native timer service and voice commands.

## Shift schedule

| Shift | Working hours | Recording cutoff |
| --- | --- | --- |
| Morning | 05:30–14:30 | 14:00 |
| Afternoon | 14:15–23:05 | 22:40 |

## Getting started

Requirements: Node.js/npm, Android Studio for Android, or macOS with Xcode for iOS.

```sh
npm ci
```

Android:

```sh
npx cap sync android
npx cap open android
```

iOS (macOS):

```sh
npx cap sync ios
npx cap open ios
```

Configure signing in the corresponding IDE before distributing a build.

## Tests

```sh
node tests/shifts.cjs
```

## Platform status

The shared timer and planning logic are available in both native projects. Android includes native background functionality; iOS background execution, locked-screen alerts and voice commands do not have confirmed feature parity. Device testing and distribution signing are required before a production rollout.

## Project structure

| Path | Purpose |
| --- | --- |
| `www/` | Shared interface and timer logic |
| `android/` | Android native application |
| `ios/` | iOS native application |
| `tests/` | Shift logic tests |
| `assets/screenshots/` | README screenshots |

## Author

Developed by **Lucas Torres** as an independent productivity initiative for data collection workflows. This repository does not imply official endorsement by Figure. Internal distribution and brand use are subject to approval.
