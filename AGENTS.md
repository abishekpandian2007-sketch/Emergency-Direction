# AGENTS.md — Emergency Direction

## Project
School disaster evacuation app for the problem statement "Disaster Preparedness for Schools": use CORS to mark safe routes and assembly points for floods, earthquakes, cyclones and landslides. College team project (5 members).

## Stack
- Kotlin Multiplatform with Compose Multiplatform (shared UI)
- Android first; keep code iOS-ready (iOS builds need macOS and Xcode)
- Firebase: Authentication, Firestore, Cloud Messaging, Cloud Functions

## Structure and code
- Screens, models and business logic go in `commonMain`.
- Platform code (location, Bluetooth, notifications, maps) stays in `androidMain` / `iosMain`, behind shared interfaces.
- Data access goes through repository interfaces. The app must show ONLY data fetched from Firebase. All sample repositories, demo role switchers, simulated data, hardcoded placeholders, and fake fallbacks are strictly removed from the production app code.
- UI reference: `docs/ui.pdf`. Its "SafeHaven" name is replaced by "Emergency Direction".

## Roles
- Student: sees alerts, own assembly point and safe route, own status.
- Teacher: also takes roll call (safe, missing, injured) for their class.
- Admin: manages assembly points, routes, blocked paths, alerts and drills.

## Safety rules
- Routes come from admin-verified data only. AI output is advisory and needs admin approval.
- Never claim CORS/RTK accuracy without a real receiver. Label sample or phone GPS values.
- Never say responders were contacted unless a real integration does it.
- Do not write new medical or disaster advice. Mark unverified text `TO BE VERIFIED`.
- Core routes and assembly points must work offline.

## Privacy and security
- Users are mostly minors: collect the minimum data.
- Enforce roles in Firestore security rules, not only in the UI. Users cannot set their own role.
- Never commit API keys, service account files or real student data.

## Working rules
- Plan first and wait for approval.
- One feature at a time. Build the Android app after each change and fix errors before moving on.
- Report changed files and how to test.
- Ask before adding paid services, new major dependencies or deleting files.
