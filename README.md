# 🛡️ Android Compose Permissions (MVVM + Repository)

A production-grade, modular Android application showcasing general **Runtime Permission Flows** built with **Jetpack Compose**, **MVVM Architecture**, and the **Repository Pattern**.

This repository demonstrates modern Android permission best practices, including single and multiple permission requests, custom rationale dialogs, handling permanently denied states with system app settings redirects, and SDK version-adaptive storage permission resolution.

---

## ✨ Features

- 🏗️ **Clean Architecture (MVVM + Repository)**: Strict separation of concerns between UI state, ViewModel business logic, and Android permission system APIs.
- 📱 **Jetpack Compose & Material 3**: UI built with `StateFlow`, Material 3 Cards, status badges, and custom dialogs.
- 🔄 **Version-Adaptive Storage Handling**: Automatically handles granular media permissions (`READ_MEDIA_IMAGES`, `READ_MEDIA_VIDEO`, `READ_MEDIA_AUDIO`) on Android 13+ (API 33+) while falling back to legacy storage permissions on API < 33.
- 💡 **User Rationale Dialogs**: Automatically triggers custom rationale popups explaining feature necessity before re-prompting users (`ActivityCompat.shouldShowRequestPermissionRationale`).
- ⚙️ **Permanent Denial & System Settings Navigation**: Gracefully detects permanent permission denial and provides a seamless direct launcher to the System Application Settings page.
- ⏱️ **Lifecycle-Aware State Updates**: Automatically re-checks permission states when the user returns from System Settings (`ON_RESUME`).

---

## 🎯 Supported Permission Flows

| Permission Type | Description | Android Version Handling |
|---|---|---|
| 📷 **Camera** | `Manifest.permission.CAMERA` | API 24+ |
| 📍 **Location** | `ACCESS_FINE_LOCATION` & `ACCESS_COARSE_LOCATION` | Dual Request (API 24+) |
| 📁 **Storage & Media** | Granular Media vs. Legacy External Storage | Adaptive (API 33+ vs API < 33) |
| 🔔 **Notifications** | `POST_NOTIFICATIONS` | Android 13+ (API 33+) |
| 👥 **Contacts** | `READ_CONTACTS` | API 24+ |

---

## 🏛️ Architecture Overview

```
┌─────────────────────────────────────────────────────────────┐
│                      UI Layer (Compose)                     │
│  - PermissionScreen (Hosts ActivityResultContracts)          │
│  - PermissionCard & Status Badges                           │
│  - PermissionRationaleDialog & AppSettingsDialog            │
└──────────────────────────────┬──────────────────────────────┘
                               │ Observes StateFlow<PermissionUiState>
                               ▼
┌─────────────────────────────────────────────────────────────┐
│                     ViewModel Layer                         │
│  - PermissionViewModel                                      │
│  - Manages UI state, rationale visibility, feedback messages │
└──────────────────────────────┬──────────────────────────────┘
                               │ Calls Repository Interfaces
                               ▼
┌─────────────────────────────────────────────────────────────┐
│                     Repository Layer                        │
│  - PermissionRepository & PermissionRepositoryImpl          │
│  - Evaluates ContextCompat.checkSelfPermission                │
│  - Checks ActivityCompat.shouldShowRequestPermissionRationale│
│  - Generates System App Settings Intents                    │
└─────────────────────────────────────────────────────────────┘
```

---

## 📂 Project Structure

```text
app/src/main/java/com/example/permissions/
├── data/
│   ├── PermissionItem.kt            # Data models & SDK version resolvers
│   ├── PermissionRepository.kt      # Abstract repository interface
│   └── PermissionRepositoryImpl.kt  # Concrete permission evaluation
├── ui/
│   ├── components/
│   │   ├── AppSettingsDialog.kt     # System settings redirect dialog
│   │   ├── PermissionCard.kt        # Card layout with status badge
│   │   └── PermissionRationaleDialog.kt # Rationale explanation dialog
│   ├── PermissionScreen.kt          # Main screen & activity result launcher
│   └── PermissionViewModel.kt       # ViewModel exposing StateFlow
└── MainActivity.kt                  # Edge-to-edge Activity entry point
```

---

## 🚀 Getting Started

### Prerequisites

- **Android Studio**: Ladybug / Jellyfish or newer
- **JDK**: Java 17 or higher
- **Min SDK**: 24 (Android 7.0)
- **Compile SDK**: 37

### Installation

1. **Clone the repository**:
   ```bash
   git clone https://github.com/your-username/android-compose-permissions.git
   cd android-compose-permissions
   ```

2. **Open in Android Studio**:
   Open the root directory in Android Studio and let Gradle sync.

3. **Build the Debug APK**:
   ```bash
   ./gradlew assembleDebug
   ```

4. **Run on Emulator / Device**:
   Click **Run** in Android Studio or run via command line:
   ```bash
   ./gradlew installDebug
   ```

---

## 📜 License

```text
MIT License

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.
```
