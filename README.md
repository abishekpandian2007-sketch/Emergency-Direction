# Emergency Direction — School Disaster Evacuation & CORS Navigation

[![Kotlin Multiplatform](https://img.shields.io/badge/Kotlin-Multiplatform-blue.svg)](https://kotlinlang.org/docs/multiplatform.html)
[![Android Jetpack Compose](https://img.shields.io/badge/Android-Jetpack%20Compose-green.svg)](https://developer.android.com/jetpack/compose)
[![iOS SwiftUI](https://img.shields.io/badge/iOS-SwiftUI-orange.svg)](https://developer.apple.com/xcode/swiftui/)
[![Material 3 Expressive](https://img.shields.io/badge/Material%203-Expressive%20UI-green.svg)](https://m3.material.io/)
[![Firebase](https://img.shields.io/badge/Firebase-Auth%20%7C%20Firestore%20%7C%20FCM-orange.svg)](https://firebase.google.com/)
[![GitHub Repository](https://img.shields.io/badge/GitHub-Emergency--Direction-black?logo=github)](https://github.com/abishekpandian2007-sketch/Emergency-Direction)

**Emergency Direction** is a school disaster preparedness and evacuation navigation application built for natural disasters (**Floods, Earthquakes, Cyclones, and Landslides**). Developed as a college team project (5 members) for the problem statement *"Disaster Preparedness for Schools"*, the app leverages **CORS (Continuously Operating Reference Stations)** and **RTK (Real-Time Kinematic)** high-precision GNSS positioning ($\pm 0.03\text{m}$ accuracy) to survey verified assembly points, map safe evacuation routes, dynamically reroute around hazard obstructions, track teacher roll call, and dispatch emergency alerts.

---

## 📱 Complete Screen & Module Breakdown

### 1. 🚀 Launch & Onboarding
- **Animated Splash Screen (`SplashScreen.kt`)**: High-contrast branding with animated vector compass logo, video player integration, and automatic role-based navigation routing.
- **Role-Based Authentication (`SignInScreen.kt`)**: Firebase Authentication supporting Email/Password and Google One-Tap Sign-In via Android Credential Manager, role selector chips (**Student**, **Teacher**, **Admin**), domain verification, and inline error handling.
- **Permission Onboarding (`PermissionOnboardingScreen.kt`)**: Interactive onboarding workflow requesting fine/coarse location permissions and notification posting permissions with fallback settings dialog integration (`PermissionSettingsDialog.kt`).

### 2. 🏠 Primary Dashboard & Navigation
- **Home Dashboard (`HomeScreen.kt`)**: Comprehensive emergency command dashboard featuring:
  - Active disaster banner with danger level indicators (CRITICAL, HIGH, MEDIUM, LOW).
  - Primary evacuation plan banner with target assembly point and quick route trigger.
  - Expressive floating SOS button with pulse animation and hold safeguard.
  - Live CORS GNSS precision chip ($\pm 0.03\text{m}$ RTK Fixed).
  - Quick action buttons (Map Navigation, Take Roll Call, Emergency Kit, First Aid).
  - Recent roll call attendance status widget for teachers and safety compliance summaries.
- **Floating Bottom Navigation Bar (`FloatingBottomNavBar.kt`)**: Material 3 Expressive floating navigation bar with pill indicators, spring motion transitions, and role-adaptive tab items (**Home**, **Campus Map**, **Alerts**, **Roll Call / Admin**, **More**).

### 3. 🗺️ High-Precision Navigation & Dynamic Rerouting
- **Interactive Campus Map (`CampusMapScreen.kt`)**: Real-time canvas map renderer with:
  - **Live Location & Compass Heading**: High-frequency compass heading tracking (`CompassHeadingTracker.kt`) and bearing calculator (`EvacuationBearingCalculator.kt`).
  - **CORS/RTK Assembly Points**: High-precision surveyed markers displaying capacity, current occupancy, and RTK fix status.
  - **Admin-Verified Safe Routes**: Color-coded wayfinding polyline paths with turn-by-turn direction indicators, distance metrics, and estimated time of arrival (ETA).
  - **Blocked Hazard Paths & Dynamic Rerouting**: Real-time hazard markers (flooded stairwells, collapsed corridors, structural debris) with automatic offline route fallback (`OfflineRouteFallbackUseCase.kt`) and alternative safe path calculations.
  - **Map Control Bar**: Quick actions for re-centering camera, toggling map layers, full-screen expansion, and manual elevation inspection.

### 4. 🚨 Disaster Alerts & Advisories
- **Alerts Hub (`AlertsScreen.kt`)**: Real-time feed of active campus and regional disaster alerts categorized by natural disaster type (Flood, Earthquake, Cyclone, Landslide) and severity level (CRITICAL, HIGH, MEDIUM, LOW), with search, category filter chips, and instant route access.
- **Alert Detail View (`AlertDetailScreen.kt`)**: Full advisory detail view displaying affected campus zones, timestamped safety instructions, recommended assembly point, emergency contact numbers, and direct map navigation invocation.

### 5. 📋 Roll Call Attendance Management
- **Teacher Roll Call (`RollCallScreen.kt`)**: Live classroom attendance manager allowing teachers to:
  - Toggle student attendance status (**Safe**, **Missing**, **Injured**).
  - Track real-time class headcount progress with visual attendance bars.
  - Add optional student notes (e.g. medical assistance required, last seen location).
  - Queue attendance updates offline (`OfflineActionQueue.kt`) for automatic synchronization when connectivity is restored.
  - Submit final roll call report directly to the Admin Command Hub.

### 6. 🛠️ Admin Safety Command Hub
- **Admin Command Panel (`AdminPanelScreen.kt`)**: Tabbed administration dashboard:
  - **Assembly Points**: Survey and publish new assembly points using connected CORS/RTK GNSS receivers or manual precise coordinates.
  - **Evacuation Routes**: Plot and store multi-waypoint safe evacuation paths linked to specific disaster types.
  - **Hazardous Blocked Paths**: Mark blocked paths, assign hazard categories, and enter description text to trigger dynamic route recalculations across student and teacher devices.
  - **Disaster Plans**: Create, activate, or deactivate official school evacuation plans.
  - **Drill Management**: Initiate school-wide emergency drills, send push notifications via Firebase Cloud Messaging (FCM), and monitor real-time evacuation progress.

### 7. 🆘 Emergency Assistance & Medical Tools
- **One-Tap SOS Signal (`SosScreen.kt`)**: High-priority distress signal screen with:
  - Expressive pulsing SOS button with hold-to-cancel countdown.
  - Live GPS / RTK coordinate broadcast to Admin Command Hub.
  - Quick-dial triggers for local emergency services (Ambulance, Fire Department, Campus Security).
- **Offline First Aid Guide (`FirstAidScreen.kt`)**: Comprehensive offline emergency medical library covering:
  - CPR & Choking (Heimlich Maneuver)
  - Severe Bleeding & Tourniquet Application
  - Burns & Chemical Exposure Treatment
  - Fractures, Sprains & Spinal Injury Handling
  - Heatstroke & Shock Management
  - Search filter and category chips for rapid field access.
- **Disaster Emergency Kit (`EmergencyKitScreen.kt`)**: Interactive checklist for school safety kit supplies (Water, First Aid Kit, Flashlight, Whistle, Extra Batteries, Non-perishable Food, Multi-tool) with visual completion percentage.

### 8. 📊 Evacuation Analytics & PDF Export
- **Drill Performance Analytics (`DrillReportScreen.kt`)**: Post-evacuation audit dashboard reporting total evacuation duration, headcount accuracy rates, missing student count, and CORS coordinate precision logs.
- **PDF Report Exporter (`PdfReportExporter.kt`)**: Generates official PDF compliance reports formatted for school administrators, disaster management authorities, and safety audits.

### 9. ⚙️ Settings & Tools Hub
- **More Settings (`MoreScreen.kt`)**: Comprehensive secondary menu for accessing First Aid Guide, Emergency Kit Checklist, Drill Reports, User Profile details, Offline Cache status (`OfflineCacheManager.kt`), and Sign Out.

---

## 👥 Role-Based Access Control (RBAC) & Security Matrix

| Feature / Screen | 👨‍🎓 Student | 👩‍🏫 Teacher | 👨‍💼 Admin |
| :--- | :---: | :---: | :---: |
| **View Emergency Alerts & Active Plans** | ✅ | ✅ | ✅ |
| **CORS Safe Route & Assembly Point Navigation** | ✅ | ✅ | ✅ |
| **Access Offline First Aid & Emergency Kit** | ✅ | ✅ | ✅ |
| **Send SOS Distress Signal** | ✅ | ✅ | ✅ |
| **Take Class Roll Call (Safe/Missing/Injured)** | ❌ | ✅ | ✅ |
| **Survey Assembly Points & Map Evacuation Routes** | ❌ | ❌ | ✅ |
| **Mark Blocked Hazard Paths** | ❌ | ❌ | ✅ |
| **Broadcast Emergency Alerts & Drills** | ❌ | ❌ | ✅ |
| **Generate & Export PDF Drill Reports** | ❌ | ❌ | ✅ |

### Security Safeguards:
1. **Server-Side Firestore Security Rules (`backend/firestore.rules`)**: User roles (`student`, `teacher`, `admin`) are strictly governed in Cloud Firestore. Clients cannot modify their own roles.
2. **Pre-Registered Account Verification**: Only users pre-registered by school administrators in `/users/{userId}` are granted access.
3. **Minor Data Privacy**: Collects minimal required personal data for student records in accordance with safety guidelines.

---

## 🔒 Strict CORS & RTK Quality Verification Rules

To maintain high-precision navigation integrity during critical evacuations:
1. A coordinate is marked **CORS Verified ONLY IF**:
   ```text
   Source == RTK_RECEIVER  AND  FixType == RTK_FIXED  AND  Accuracy <= 0.05m
   ```
2. Standard phone GPS or simulated locations are **NEVER** presented as CORS results and are explicitly labeled **`UNVERIFIED GPS`** or **`SIMULATED DATA`**.

---

## 🎨 Wayfinding Safety Palette & Material 3 Expressive UI

Built with Material 3 Expressive design principles for high legibility under harsh disaster conditions:

- 🟦 **Wayfinding Navy (`#10233F`)**: Structural headers, navigation containers, and cards (WCAG AAA contrast: **15.2:1**).
- 🔴 **Emergency Red (`#D92D20`)**: Disaster alerts, active evacuation hero banners, and SOS commands.
- 🟧 **Amber Warning (`#FFB020`)**: Dynamic reroute warnings and hazard path indicators.
- 🟩 **Safe Green (`#0E7A52`)**: CORS assembly points, "SAFE" status buttons, and active route lines.
- ⬜ **Warm Off-White (`#F7F5F0`)**: Clean contrast background surface (WCAG AAA contrast: **13.8:1**).

---

## 🏗️ Project Architecture (Native UIs + Shared KMP Logic)

```
EmergencyDirection/
├── shared/                   # KMP Shared Logic (Pure Kotlin, No Compose UI)
│   └── src/
│       ├── commonMain/       # Domain models, State Resolvers, Use Cases, Repository interfaces & Firestore logic
│       │   ├── core/         # DI bindings (SharedModule), Platform Interfaces, AppResult sealed class
│       │   ├── domain/       # Use Cases (ResolveEvacuationState, GeoNavigationMath, OfflineRouteFallback, Auth)
│       │   ├── model/        # Evacuation Models, CORS Coordinates, Roll Call State
│       │   └── repository/   # Firebase & Offline Cache Repositories
│       ├── androidMain/      # Native Android Permission & Credential Manager Helpers
│       └── commonTest/       # Shared Unit Tests
├── androidApp/               # Native Android App (Jetpack Compose with Material 3 Expressive)
│   └── src/main/kotlin/com/team/emergencydirection/
│       ├── location/         # LiveLocationTracker, EmergencyLocationService, AndroidPermissionManager
│       ├── platform/         # CompassHeadingTracker, EvacuationBearingCalculator
│       └── ui/
│           ├── components/   # FloatingBottomNavBar, ExpressiveButton, ExpressiveSosButton, StateViews
│           ├── navigation/   # AppNavGraph
│           ├── preview/      # PreviewAnnotations, PreviewData
│           ├── screens/      # auth, home, map, alerts, sos, rollcall, admin, kit, firstaid, onboarding, drill, more
│           └── theme/        # Industrial Safety Signage Color Palette & Typography
├── iosApp/                   # Native iOS App (SwiftUI organized by feature following Apple HIG)
│   └── iosApp/Features/      # Auth, Home, Map, Alerts, SOS, RollCall, Admin, Kit, FirstAid
├── backend/                  # Firebase Backend Configuration
│   ├── functions/            # Cloud Functions (Admin FCM Dispatch, Audit Logging)
│   ├── firestore.rules       # Strict Role-Based Firestore Security Rules
│   └── firebase.json         # Emulator & Deployment Settings
└── scripts/                  # Admin CLI Tools (admin-user-cli.js)
```

---

## 📊 Firestore Data Model Schema

```
/schools/{schoolId}
  ├── name: string ("Springfield High School")
  ├── code: string ("SP-101")
  │
  ├── /assemblyPoints/{pointId}
  │     ├── name: string ("North Field - Assembly Area A")
  │     ├── latitude: number, longitude: number, elevation: number
  │     ├── accuracyMeters: number (0.03)
  │     ├── fixType: string ("RTK_FIXED" | "RTK_FLOAT" | "SINGLE" | "MANUAL")
  │     ├── source: string ("RTK_RECEIVER" | "PHONE_GPS" | "SIMULATED")
  │     └── capacity: number, currentOccupancy: number
  │
  ├── /routes/{routeId}
  │     ├── name: string ("Main Building East Exit to Area A")
  │     ├── targetAssemblyPointId: string
  │     ├── waypoints: array<CorsCoordinate>
  │     └── isBlocked: boolean
  │
  ├── /blockedPaths/{pathId}
  │     ├── name: string ("Central Courtyard Stairwell")
  │     ├── hazardType: string ("FLOOD" | "EARTHQUAKE" | "CYCLONE" | "LANDSLIDE")
  │     └── description: string
  │
  ├── /plans/{planId}
  │     ├── disasterType: string ("FLOOD" | "EARTHQUAKE" | "CYCLONE" | "LANDSLIDE")
  │     ├── title: string, primaryAssemblyPointId: string, primaryRouteId: string
  │     └── isActive: boolean
  │
  └── /rollCall/{classId}
        ├── className: string ("Grade 10-A")
        ├── safeCount: number, missingCount: number, injuredCount: number
        └── studentStatuses: map <studentUid, "SAFE" | "MISSING" | "INJURED">

/users/{userId}
  ├── uid: string, email: string, name: string
  ├── role: string ("student" | "teacher" | "admin")  // Enforced strictly by Firestore Security Rules
  └── schoolId: string, classId: string
```

---

## 🚀 Setup & Build Instructions

### Prerequisites
- JDK 17 or higher
- Android Studio Ladybug (or newer) with Kotlin Multiplatform plugin
- Node.js 18+ (for Firebase CLI and scripts)

### Clone the Repository
```bash
git clone https://github.com/abishekpandian2007-sketch/Emergency-Direction.git
cd Emergency-Direction
```

### Build Android Application
```bash
./gradlew androidApp:assembleDebug
```

### Run Unit & Integration Tests
```bash
./gradlew test
```

### Start Local Firebase Emulator Suite
```bash
cd backend
firebase emulators:start
```
- Emulator UI: `http://localhost:4000`
- Firestore: `localhost:8080`
- Auth: `localhost:9099`
- Functions: `localhost:5001`

---

## 🧪 Verification & Quality Summary

- **Compilation**: Clean gradle build across shared KMP logic and `:androidApp`.
- **Unit Testing**: All shared logic tests passed (`SharedCommonTest`).
- **Secrets Audit**: Zero hardcoded private keys or service account credentials committed.
- **Git Branch**: Branch `main` pushed to `origin/main`.
