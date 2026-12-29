# Emergency Direction — School Disaster Evacuation & CORS Navigation

[![Kotlin Multiplatform](https://img.shields.io/badge/Kotlin-Multiplatform-blue.svg)](https://kotlinlang.org/docs/multiplatform.html)
[![Compose Multiplatform](https://img.shields.io/badge/Compose-Multiplatform-purple.svg)](https://www.jetbrains.com/lp/compose-multiplatform/)
[![Material 3 Expressive](https://img.shields.io/badge/Material%203-Expressive%20UI-green.svg)](https://m3.material.io/)
[![Firebase](https://img.shields.io/badge/Firebase-Auth%20%7C%20Firestore%20%7C%20FCM-orange.svg)](https://firebase.google.com/)
[![GitHub Repository](https://img.shields.io/badge/GitHub-Emergency--Direction-black?logo=github)](https://github.com/abishekpandian2007-sketch/Emergency-Direction)

**Emergency Direction** is a school disaster preparedness and evacuation navigation application designed for natural disasters (**Floods, Earthquakes, Cyclones, and Landslides**). Developed as a college team project (5 members) for the problem statement *"Disaster Preparedness for Schools"*, the app leverages **CORS (Continuously Operating Reference Stations)** and **RTK (Real-Time Kinematic)** high-precision GNSS positioning ($\pm 0.03\text{m}$ accuracy) to survey verified assembly points, map safe evacuation routes, dynamically reroute around hazard obstructions, manage teacher roll call, and dispatch emergency alerts.

---

## 📱 Application Screens & Modules

- 🚨 **Home & Active Alerts (`HomeScreen.kt`, `AlertsScreen.kt`, `AlertDetailScreen.kt`)**: Real-time disaster broadcasts (Flood, Earthquake, Cyclone, Landslide) with danger level indicators, affected areas, and quick evacuation triggers.
- 🗺️ **Campus Navigation & CORS Map (`CampusMapScreen.kt`)**: High-precision interactive map rendering CORS-verified assembly points, admin-approved safe evacuation routes, and blocked hazard paths with dynamic rerouting.
- 📋 **Teacher Roll Call (`RollCallScreen.kt`)**: Live student attendance tracking (**Safe**, **Missing**, **Injured**) with real-time class status aggregation and offline queueing.
- 🛠️ **Admin Command Panel (`AdminPanelScreen.kt`)**: Survey assembly points using CORS/RTK receiver streams, draw evacuation paths, block hazardous stairwells/corridors, issue emergency alerts, and schedule drills.
- 🆘 **One-Tap SOS Signal (`SosScreen.kt`)**: Rapid emergency distress call dispatch with GPS/RTK coordinate broadcast.
- 🩺 **Offline First Aid Guide (`FirstAidScreen.kt`)**: Step-by-step verified emergency first-aid protocols for CPR, fractures, burns, and bleeding during network outages.
- 🎒 **Disaster Emergency Kit (`EmergencyKitScreen.kt`)**: Interactive checklist for school emergency kit readiness.
- 📊 **Drill Performance Reports (`DrillReportScreen.kt`, `PdfReportExporter.kt`)**: Evacuation speed metrics, attendance parity rates, and exportable PDF audit reports for safety compliance.
- 🔐 **Authentication & Onboarding (`SignInScreen.kt`, `PermissionOnboardingScreen.kt`)**: Role-based access control (Student, Teacher, Admin) with location and notification permission workflows.

---

## 👥 Role-Based Access Matrix

| Feature / Action | 👨‍🎓 Student | 👩‍🏫 Teacher | 👨‍💼 Admin |
| :--- | :---: | :---: | :---: |
| **View Emergency Alerts & Active Plans** | ✅ | ✅ | ✅ |
| **CORS Safe Route & Assembly Point Navigation** | ✅ | ✅ | ✅ |
| **Access Offline First Aid & Emergency Kit** | ✅ | ✅ | ✅ |
| **Send SOS Distress Signal** | ✅ | ✅ | ✅ |
| **Take Class Roll Call (Safe/Missing/Injured)** | ❌ | ✅ | ✅ |
| **Survey Assembly Points via CORS / RTK** | ❌ | ❌ | ✅ |
| **Map & Publish Evacuation Routes** | ❌ | ❌ | ✅ |
| **Mark Blocked Hazard Paths** | ❌ | ❌ | ✅ |
| **Broadcast Emergency Alerts & Drills** | ❌ | ❌ | ✅ |
| **Generate & Export PDF Drill Reports** | ❌ | ❌ | ✅ |

---

## 🏗️ System Architecture

```mermaid
graph TD
    subgraph Shared Code (commonMain)
        UI[Compose Multiplatform UI Screens]
        Model[Domain Models & CORS Quality Engine]
        Repo[Repository Interfaces & Cache Manager]
        FakeRepo[Fake Sample Repositories - Demo Mode]
        FirebaseRepo[Firebase Repositories - Live Mode]
        PDF[PDF Report Exporter]
    end

    subgraph Platform Layer
        Android[androidMain / MainActivity]
        iOS[iosMain / MainViewController]
    end

    subgraph Firebase Cloud Services
        Auth[Firebase Authentication]
        Firestore[Cloud Firestore Database]
        FCM[Firebase Cloud Messaging]
        Functions[Cloud Functions - Admin FCM Engine]
    end

    UI --> Model
    UI --> Repo
    UI --> PDF
    Repo --> FakeRepo
    Repo --> FirebaseRepo
    FirebaseRepo --> Auth
    FirebaseRepo --> Firestore
    FirebaseRepo --> FCM
    FirebaseRepo --> Functions
    Android --> UI
    iOS --> UI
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

## 🔒 Security, Safety & CORS Quality Verification Rules

1. **Server-Enforced Role-Based Access**:
   - User roles (`student`, `teacher`, `admin`) are strictly governed and enforced by Firestore Security Rules. Users cannot set or modify their own roles in the client application.
2. **Strict CORS Verification Rule**:
   - A coordinate is marked **CORS Verified ONLY IF**:
     $$\text{Source} == \text{RTK\_RECEIVER} \quad \land \quad \text{FixType} == \text{RTK\_FIXED} \quad \land \quad \text{Accuracy} \le 0.05\text{m}$$
   - Standard phone GPS or simulated locations are **NEVER** presented as verified CORS points and are clearly labeled **`UNVERIFIED GPS`** or **`SIMULATED DATA`**.
3. **Safety & Data Integrity**:
   - Evacuation routes originate from admin-verified survey data only.
   - Minor privacy protection: minimal data collection policy strictly maintained across student records.
   - Core routes, assembly points, and first-aid resources function offline during connectivity blackouts.

---

## 🚀 Setup & Build Instructions

### Prerequisites
- JDK 17 or higher
- Android Studio Ladybug (or newer) with Kotlin Multiplatform plugin
- Node.js 18 (for Firebase Functions emulator)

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
firebase emulators:start
```
- Emulator UI: `http://localhost:4000`
- Firestore: `localhost:8080`
- Auth: `localhost:9099`
- Functions: `localhost:5001`

---

## 🧪 Test Execution & Verification

- **Unit & Host Tests**: Clean passage across KMP modules (`SharedLogicAndroidHostTest`, `SharedCommonTest`).
- **Compilation**: Gradle sync & debug build verified for `:androidApp`.
- **Secrets Audit**: 0 hardcoded secrets, private keys, or API tokens committed.

---

## ⚠️ Known Limitations & Future Roadmap

- **iOS Target**: KMP shared logic in `commonMain` is iOS-ready; compiling the native iOS target requires macOS and Xcode.
- **Physical RTK Receiver**: Bluetooth/USB serial driver integration available for hardware receivers; fallback NMEA simulation supported for testing.
