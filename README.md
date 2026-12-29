# Emergency Direction — School Disaster Evacuation & CORS Navigation

[![Kotlin Multiplatform](https://img.shields.io/badge/Kotlin-Multiplatform-blue.svg)](https://kotlinlang.org/docs/multiplatform.html)
[![Android Jetpack Compose](https://img.shields.io/badge/Android-Jetpack%20Compose-green.svg)](https://developer.android.com/jetpack/compose)
[![iOS SwiftUI](https://img.shields.io/badge/iOS-SwiftUI-orange.svg)](https://developer.apple.com/xcode/swiftui/)
[![Material 3 Expressive](https://img.shields.io/badge/Material%203-Expressive%20UI-green.svg)](https://m3.material.io/)
[![Firebase](https://img.shields.io/badge/Firebase-Auth%20%7C%20Firestore%20%7C%20FCM-orange.svg)](https://firebase.google.com/)
[![GitHub Repository](https://img.shields.io/badge/GitHub-Emergency--Direction-black?logo=github)](https://github.com/abishekpandian2007-sketch/Emergency-Direction)

**Emergency Direction** is a school disaster preparedness and evacuation navigation application designed for natural disasters (**Floods, Earthquakes, Cyclones, and Landslides**). Developed as a college team project for the problem statement *"Disaster Preparedness for Schools"*, the app leverages **CORS (Continuously Operating Reference Stations)** and **RTK (Real-Time Kinematic)** high-precision GNSS positioning ($\pm 0.03\text{m}$ accuracy) to survey verified assembly points, map safe evacuation routes, dynamically reroute around hazard obstructions, manage teacher roll call, and dispatch emergency alerts.

---

## 🏗️ Project Architecture (Native UIs + Shared KMP Logic)

The project is structured as a Kotlin Multiplatform repository with **separate native UIs for Android and iOS** and **pure shared business logic**:

```
EmergencyDirection/
├── shared/                   # KMP Shared Logic (No Compose UI)
│   └── src/
│       ├── commonMain/       # Domain models, State Resolvers, Repository interfaces & Firestore data logic
│       ├── androidMain/      # Native Android Permission & Credential Manager Helpers
│       ├── iosMain/          # Native iOS Platform State Providers
│       └── commonTest/       # Shared Unit Tests
├── androidApp/               # Native Android App (Jetpack Compose with Material 3 Expressive, organized by feature)
│   └── src/main/kotlin/com/team/emergencydirection/ui/
│       ├── screens/          # Auth, Home, Map, Alerts, SOS, RollCall, Admin, Kit, FirstAid, Onboarding, Drill
│       ├── components/       # Expressive Buttons, Segmented Toggles, Floating Navigation Bar
│       └── theme/            # High-Contrast Wayfinding Safety Palette (#10233F, #D92D20, #FFB020, #0E7A52)
├── iosApp/                   # Native iOS App (SwiftUI following Apple Human Interface Guidelines, organized by feature)
│   └── iosApp/Features/      # Auth, Home, Map, Alerts, SOS, RollCall, Admin, Kit, FirstAid
├── backend/                  # Firebase Backend Configuration
│   ├── functions/            # Cloud Functions (Admin User Provisioning, FCM Dispatch, Audit Logging)
│   ├── firestore.rules       # Strict Role-Based Firestore Security Rules
│   └── firebase.json         # Emulator & Deployment Settings
└── docs/                     # UI Reference PDFs & System Documentation
```

---

## 📱 Application Feature Modules

- 🚨 **Home & Active Alerts**: Real-time disaster broadcasts with danger level indicators, affected areas, and quick evacuation triggers.
- 🗺️ **Campus Navigation & CORS Map**: High-precision interactive map rendering CORS-verified assembly points, admin-approved safe evacuation routes, and blocked hazard paths with dynamic rerouting.
- 📋 **Teacher Roll Call**: Live student attendance tracking (**Safe**, **Missing**, **Injured**) with real-time class status aggregation.
- 🛠️ **Admin Command Hub**: Manage user accounts, create classes, CSV bulk import, survey assembly points via CORS/RTK, block hazardous stairwells, and issue emergency alerts.
- 🆘 **One-Tap SOS Signal**: Rapid emergency distress call dispatch with GPS/RTK coordinate broadcast.
- 🩺 **Offline First Aid Guide**: Step-by-step verified emergency first-aid protocols for CPR, fractures, burns, and bleeding during network outages.
- 🎒 **Disaster Emergency Kit**: Interactive checklist for school emergency kit readiness.

---

## 👥 Role-Based Access Matrix

| Feature / Action | 👨‍🎓 Student | 👩‍🏫 Teacher | 👨‍💼 Admin |
| :--- | :---: | :---: | :---: |
| **View Emergency Alerts & Active Plans** | ✅ | ✅ | ✅ |
| **CORS Safe Route & Assembly Point Navigation** | ✅ | ✅ | ✅ |
| **Access Offline First Aid & Emergency Kit** | ✅ | ✅ | ✅ |
| **Send SOS Distress Signal** | ✅ | ✅ | ✅ |
| **Take Class Roll Call (Safe/Missing/Injured)** | ❌ | ✅ | ✅ |
| **User & Class Management / CSV Import** | ❌ | ❌ | ✅ |
| **Survey Assembly Points & Map Routes** | ❌ | ❌ | ✅ |
| **Mark Blocked Hazard Paths** | ❌ | ❌ | ✅ |
| **Broadcast Emergency Alerts & Drills** | ❌ | ❌ | ✅ |

---

## 🚀 Setup & Build Instructions

### Prerequisites
- JDK 17 or higher
- Android Studio Ladybug (or newer)
- Xcode 15+ (for building `iosApp` on macOS)
- Node.js 18+ (for Firebase backend emulator)

### Build Android Application
```bash
./gradlew androidApp:assembleDebug
```

### Run Shared Unit Tests
```bash
./gradlew allTests
```

### Start Local Firebase Emulator
```bash
cd backend
firebase emulators:start
```

---

## 🧪 Test Execution & Verification

- **Android Build**: `androidApp:assembleDebug` $\rightarrow$ **BUILD SUCCESSFUL**.
- **Shared Unit Tests**: `allTests` $\rightarrow$ **2 Passed, 0 Failed**.
- **iOS Target**: Native SwiftUI views built in `iosApp/`; compiling `iosApp` target requires macOS and Xcode (*marked "not verified" when built on non-macOS environment*).
