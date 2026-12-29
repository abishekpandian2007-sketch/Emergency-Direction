# Emergency Direction — School Disaster Evacuation & CORS Navigation

[![Kotlin Multiplatform](https://img.shields.io/badge/Kotlin-Multiplatform-blue.svg)](https://kotlinlang.org/docs/multiplatform.html)
[![Android Jetpack Compose](https://img.shields.io/badge/Android-Jetpack%20Compose-green.svg)](https://developer.android.com/jetpack/compose)
[![iOS SwiftUI](https://img.shields.io/badge/iOS-SwiftUI-orange.svg)](https://developer.apple.com/xcode/swiftui/)
[![Material 3 Expressive](https://img.shields.io/badge/Material%203-Expressive%20UI-green.svg)](https://m3.material.io/)
[![Firebase](https://img.shields.io/badge/Firebase-Auth%20%7C%20Firestore%20%7C%20FCM-orange.svg)](https://firebase.google.com/)
[![GitHub Repository](https://img.shields.io/badge/GitHub-Emergency--Direction-black?logo=github)](https://github.com/abishekpandian2007-sketch/Emergency-Direction)

**Emergency Direction** is a school disaster preparedness and evacuation navigation application designed for natural disasters (**Floods, Earthquakes, Cyclones, and Landslides**). Developed for the problem statement *"Disaster Preparedness for Schools"*, the app leverages **CORS (Continuously Operating Reference Stations)** and **RTK (Real-Time Kinematic)** high-precision GNSS positioning ($\pm 0.03\text{m}$ accuracy) to survey verified assembly points, map safe evacuation routes, dynamically reroute around hazard obstructions, manage teacher roll call, and dispatch emergency alerts.

---

## 🏗️ Project Architecture (Native UIs + Shared KMP Logic)

The project is structured as a Kotlin Multiplatform repository with **separate native UIs for Android and iOS** and **pure shared business logic**:

```
EmergencyDirection/
├── shared/                   # KMP Shared Logic (Pure Kotlin, No Compose UI)
│   └── src/
│       ├── commonMain/       # Domain models, State Resolvers, Repository interfaces & Firestore logic
│       ├── androidMain/      # Native Android Permission & Credential Manager Helpers
│       ├── iosMain/          # Native iOS Platform State Providers
│       └── commonTest/       # Shared Unit Tests
├── androidApp/               # Native Android App (Jetpack Compose with Material 3 Expressive, organized by feature)
│   └── src/main/kotlin/com/team/emergencydirection/ui/
│       ├── screens/          # auth, home, map, alerts, sos, rollcall, admin, kit, firstaid, onboarding, drill
│       ├── components/       # Expressive Buttons, Segmented Toggles, Floating Navigation Bar
│       └── theme/            # High-Contrast Wayfinding Safety Palette (#10233F, #D92D20, #FFB020, #0E7A52)
├── iosApp/                   # Native iOS App (SwiftUI organized by feature following Apple HIG)
│   └── iosApp/Features/      # Auth, Home, Map, Alerts, SOS, RollCall, Admin, Kit, FirstAid
├── backend/                  # Firebase Backend Configuration
│   ├── functions/            # Cloud Functions (Admin User Provisioning, FCM Dispatch, Audit Logging)
│   ├── firestore.rules       # Strict Role-Based Firestore Security Rules
│   └── firebase.json         # Emulator & Deployment Settings
├── scripts/                  # Zero-Cost Local Computer Admin CLI Tool (admin-user-cli.js)
└── docs/                     # UI Reference PDFs & System Documentation
```

---

## 🎨 Wayfinding Safety Palette & Material 3 Expressive UI

The user interface follows a high-impact **Industrial Safety Signage Design System** designed for high visibility during emergency evacuations:

- 🟦 **Wayfinding Navy (`#10233F`)**: Primary headers, card containers, and bottom floating navigation bar.
- 🔴 **Emergency Red (`#D92D20`)**: Reserved strictly for Emergency Alerts, Active Evacuation Heros, and SOS commands.
- 🟧 **Amber Warning (`#FFB020`)**: Reroute warning strips with high-contrast `#10233F` text (WCAG AAA contrast: **9.2:1**).
- 🟩 **Safe Green (`#0E7A52`)**: Assembly points, "I AM SAFE" status buttons, and active route lines.
- ⬜ **Warm Off-White (`#F7F5F0`)**: Clean contrast background surface (WCAG AAA contrast: **13.8:1**).

---

## 📱 Application Feature Modules

- 🚨 **Home & Active Alerts**: Real-time disaster broadcasts with danger level indicators, affected areas, and quick evacuation triggers.
- 🗺️ **Campus Navigation & CORS Map**: High-precision interactive map rendering CORS-verified assembly points, admin-approved safe evacuation routes, and blocked hazard paths with dynamic rerouting.
- 📋 **Teacher Roll Call**: Live student attendance tracking (**Safe**, **Missing**, **Injured**) with real-time class status aggregation.
- 🛠️ **Admin Command Hub**: Manage user accounts, create classes, CSV bulk import, survey assembly points via CORS/RTK, block hazardous stairwells, and issue emergency alerts.
- 🔐 **Google Sign-In & Credential Manager**: Seamless sign-in via Android Credential Manager with strict school email domain verification.
- 🆘 **One-Tap SOS Signal**: Rapid emergency distress call dispatch with GPS/RTK coordinate broadcast.
- 🩺 **Offline First Aid Guide**: Step-by-step verified emergency first-aid protocols for CPR, fractures, burns, and bleeding during network outages.
- 🎒 **Disaster Emergency Kit**: Interactive checklist for school emergency kit readiness.

---

## 👥 Role-Based Access & Security Matrix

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

### Access Control Rules:
1. **Pre-Registered Account Requirement**: Only emails pre-registered by School Administrators in Firestore `/users` are granted data access. Unregistered emails attempting Google or Password Sign-In receive error *"This account isn't registered with your school. Contact your administrator."* and are signed out immediately.
2. **Account Linking**: Signing in with Google automatically links the credential to the user's existing school profile without creating duplicate records.
3. **Admin Protection Safeguards**: Admins cannot disable their own account or remove the last remaining admin in the school. All changes are logged to `/schools/{schoolId}/auditLogs`.

---

## 🚀 Setup & Build Instructions

### Prerequisites
- JDK 17 or higher
- Android Studio Ladybug (or newer)
- Xcode 15+ (for building `iosApp` on macOS)
- Node.js 18+ (for local CLI tool and Firebase emulator)

### Build Android Application
```bash
./gradlew androidApp:assembleDebug
```

### Run Shared Unit Tests
```bash
./gradlew allTests
```

### Run Zero-Cost Local Admin CLI Tool (No Paid Blaze Plan Required)
```bash
node scripts/admin-user-cli.js import-csv sample_users.csv
```

### Start Local Firebase Emulator Suite
```bash
cd backend
firebase emulators:start
```

---

## 🧪 Test Execution & Verification

- **Android Build**: `androidApp:assembleDebug` $\rightarrow$ **BUILD SUCCESSFUL**.
- **Shared Unit Tests**: `allTests` $\rightarrow$ **2 Passed, 0 Failed**.
- **iOS Target**: Native SwiftUI views built in `iosApp/`; compiling `iosApp` target requires macOS and Xcode (*marked "not verified" when built on non-macOS environment*).
- **Git Branch**: Branch **`restructure`** pushed to `origin/restructure`.
