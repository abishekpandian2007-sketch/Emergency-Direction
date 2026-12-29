# AGENTS.md — Emergency Direction

## Project
School disaster evacuation app for the problem statement "Disaster Preparedness for Schools": use CORS to mark safe routes and assembly points for floods, earthquakes, cyclones and landslides. College team project (5 members).

## Stack
- Kotlin Multiplatform for Android and iOS only
- Separate native UIs: Jetpack Compose (Material 3 Expressive) on Android, SwiftUI on iOS
- Same logic and workflow on both; iOS builds need macOS and Xcode
- Firebase: Authentication, Firestore, Cloud Messaging, Cloud Functions

## Structure and code
- `shared/`: business logic, validation, routing, repositories and screen state. No UI.
- `androidApp/`, `iosApp/`: UI and platform code, organised by feature.
- `backend/`: Firebase functions, security rules and tests.
- The app shows only server data (cached copies allowed offline). Test fixtures stay in test folders.
- Call 112 and first aid text stay bundled in the app.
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

## Git and GitHub (after every step)
Repository: https://github.com/abishekpandian2007-sketch/Emergency-Direction

After each completed step, without being asked:
1. Build and run the tests.
2. Check `git status` and the diff for API keys, passwords, signing keys, service account files and real student data. If found, stop and tell me.
3. Commit with a clear message, for example `feat(map): add blocked path rerouting`.
4. Push the current working branch to `origin`.
5. Report the branch, commit ID and whether the push succeeded.

- Work on a feature branch (such as `restructure`), never directly on `main`. Merge only when I approve.
- If the build or tests fail, do not push. Fix first or ask me.
- Never force-push or rewrite history.
- If the push fails (sign-in, permission or conflict), stop and show the error. Do not discard anyone's changes.
