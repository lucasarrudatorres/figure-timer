<div align="center">

# FIGURE TIMER

### Intelligent recording orchestration for data collection operations

A modern shift-aware productivity system designed to help operators plan recording sessions, control breaks, respect shift limits and monitor weekly performance with minimal friction.

![Android](https://img.shields.io/badge/Android-supported-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![iOS](https://img.shields.io/badge/iOS-project%20available-111111?style=for-the-badge&logo=apple&logoColor=white)
![Capacitor](https://img.shields.io/badge/Capacitor-9-119EFF?style=for-the-badge&logo=capacitor&logoColor=white)
![Status](https://img.shields.io/badge/Status-Pilot-orange?style=for-the-badge)
![Version](https://img.shields.io/badge/Version-v1.0.0--beta.1-6e56cf?style=for-the-badge)

[Português](README.pt-BR.md) • [Changelog](CHANGELOG.md)

</div>

---

## Product vision

**Figure Timer** is a lightweight operational companion for data collection teams.
It was created to eliminate the manual calculations operators usually make during the day — how much time has already been recorded, how much is left, whether the goal is still feasible, and how breaks and meals impact the shift.

Instead of spreadsheets, mental math or guesswork, Figure Timer offers a **structured, adaptive, shift-aware workflow**.

---

## Why it matters

Data collection routines often depend on:
- strict recording windows,
- daily or weekly time goals,
- multiple pause intervals,
- meal windows,
- and cutoff rules that must be respected.

Figure Timer brings those constraints into a single interface and turns them into a practical operator experience.

---

## Core capabilities

| Capability | Description |
| --- | --- |
| **Shift-aware setup** | Supports separate morning and afternoon schedules with dedicated operational windows. |
| **Adaptive planning** | Builds the recording routine dynamically from the user's real start time. |
| **Break orchestration** | Adjusts recommended pause and meal windows to fit the day. |
| **Goal feasibility alerts** | Warns the operator when the selected target cannot fit within the remaining shift. |
| **Automatic recording cutoff** | Prevents recording from running beyond the allowed limit for the selected shift. |
| **Performance visibility** | Tracks daily and weekly results to show progress against the weekly goal. |
| **Native mobile foundation** | Delivered as a Capacitor-based mobile application with Android native functionality and iOS project support. |

---

## Shift model

| Shift | Working hours | Recording cutoff |
| --- | --- | --- |
| **Morning** | 05:30–14:30 | 14:00 |
| **Afternoon** | 14:15–23:05 | 22:40 |

The app only allows a shift to start when the current time is inside its valid operating window.

---

## Interface preview

<div align="center">
  <img src="assets/screenshots/splash-screen.png" width="230" alt="Figure Timer splash screen" />
  <img src="assets/screenshots/shift-selection.png" width="230" alt="Figure Timer shift selection screen" />
  <img src="assets/screenshots/performance-weekly.png" width="230" alt="Figure Timer weekly dashboard screen" />
</div>

<div align="center">
  <sub>Splash screen • Shift selection • Weekly performance dashboard</sub>
</div>

---

## Experience highlights

### 1) Operational onboarding
The user selects the shift and configures the day in a guided flow.

### 2) Intelligent planning
The application calculates the most realistic structure for recording blocks, breaks and meal periods based on the actual start time.

### 3) Live execution
The timer tracks progress in real time and ensures the session respects operational constraints.

### 4) Weekly performance tracking
A dedicated dashboard consolidates results across the week and helps the operator understand how close they are to the target.

---

## Technology stack

| Layer | Technology |
| --- | --- |
| **Mobile shell** | Capacitor |
| **Frontend** | HTML, CSS, JavaScript |
| **Android** | Native Android project via Capacitor |
| **iOS** | Native iOS project via Capacitor |
| **Testing** | Node.js-based shift logic tests |

---

## Project structure

```text
figure-timer/
├── android/                 # Native Android project
├── ios/                     # Native iOS project
├── tests/                   # Shift logic tests
├── www/                     # Shared UI and timer logic
├── assets/
│   └── screenshots/         # README screenshots
├── CHANGELOG.md
├── README.md
└── README.pt-BR.md
```

---

## Local setup

### Requirements
- Node.js + npm
- Android Studio for Android builds
- macOS + Xcode for iOS builds

### Install dependencies

```sh
npm ci
```

### Android

```sh
npx cap sync android
npx cap open android
```

### iOS

```sh
npx cap sync ios
npx cap open ios
```

Before distribution, configure code signing in the corresponding platform environment.

---

## Test command

```sh
node tests/shifts.cjs
```

---

## Platform status

| Platform | Status | Notes |
| --- | --- | --- |
| **Android** | Active | Includes native timer service and voice-command-oriented functionality. |
| **iOS** | Project available | Shared logic is present, but background behavior, lock-screen alerts and voice feature parity still require validation on real devices. |

---

## Roadmap

- [x] Dual-shift configuration
- [x] Adaptive recording planning
- [x] Weekly performance dashboard
- [x] Automatic cutoff enforcement
- [x] Android native integration
- [ ] Expanded settings interface
- [ ] Additional dashboard metrics
- [ ] Broader device validation
- [ ] Production distribution workflow

---

## Author

**Lucas Torres**  
Independent productivity initiative for data collection workflows.

> This repository does **not** imply official endorsement by Figure. Internal distribution, naming usage and branding should be validated with the company before public rollout.
