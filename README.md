# Ball Medical (Android)

Android app for managing a simple clinic workflow with three roles: patients and doctors can sign up and authenticate, admins review incoming accounts, and doctors can publish and manage their working shifts.

## Features
- Firebase Auth-backed sign-up/sign-in for patients and doctors (email/password).
- Admin inbox to approve or reject newly created accounts and move them between `New`, `Accepted`, and `Rejected` states in Firebase Realtime Database.
- Doctor landing view with shift inbox: view all published shifts, add new shifts with date/time pickers, and delete existing ones.
- Patient landing view with an appointments screen placeholder to extend booking flows.
- Shared landing page with role-aware CTAs and log-out.

## Tech Stack
- Language: Java (Android)
- Build: Gradle (Gradle wrapper included), Android Gradle Plugin
- Firebase: Auth + Realtime Database (`firebase-auth-ktx`, `firebase-database-ktx`)
- Min SDK 24, Target/Compile SDK 33

## Project Structure
- `app/src/main/java/com/example/app/` – Activities, models, and helpers (accounts, inbox UI, shifts, auth flow).
- `app/src/main/res/layout/` – Layout XMLs for sign-in/sign-up, landing, inboxes, and shift screens.
- `app/src/main/res/values/` – Strings, colors, and theming.
- `app/build.gradle.kts` – Android and dependency configuration.

## Prerequisites
- Android Studio Flamingo+ (or Gradle 8.x with JDK 17 for CLI builds).
- Firebase project with Auth and Realtime Database enabled.
- A `google-services.json` downloaded from your Firebase project, placed in `app/`.

## Firebase Setup
1) Create/choose a Firebase project.
2) Enable **Email/Password** in Authentication.
3) Create a Realtime Database and ensure rules allow the expected read/write patterns for your roles (tighten before production).
4) Register an Android app with the package id `com.example.app`, download `google-services.json`, and drop it into `app/`.
5) (Optional) Seed an admin account so someone can approve users. The repo includes sample credentials in `admincredentials`:
   - Email: `admin@ballmedical.com`
   - Password: `admin123`

Database shape used by the app:
```
User/
  New/{uid}/...         # Newly registered accounts waiting for review
  Accepted/{uid}/...    # Approved accounts; doctors also store Shifts here
    Shifts/{shiftId}/(Date, Start Time, End Time, Shift ID)
  Rejected/{uid}/...    # Rejected accounts (can be re-approved)
```

## Running the App
- **Android Studio**: Open the project root, let Gradle sync, connect a device/emulator, then Run.
- **CLI**: From the repo root:
  ```
  ./gradlew assembleDebug
  ./gradlew installDebug   # with a connected device/emulator
  ```

## Usage Flow
1) **Sign up** as a doctor or patient (role buttons on the form show/hide relevant fields like specialty vs health card).
2) **Admin review**: sign in as an admin, open Inbox, and approve/reject accounts. Approved accounts move under `User/Accepted`.
3) **Sign in**: approved users land on the role-aware home screen.
4) **Doctors**: open the shift inbox to view/delete shifts; use **New Shift** to pick a date and start/end times and publish to Firebase.
5) **Patients**: appointments screen currently acts as a stub for future booking features.

## Testing / Validation
- Manual checks: sign up doctor/patient, admin approves, sign in, create/delete shifts, sign out/in to verify persistence.
- Automated tests: none beyond template instrumentation; add Espresso/UI tests if extending flows.

## Notes and Gotchas
- The app expects 30-minute granularity when picking times.
- Basic input validation is in place for phone numbers, email, password length, and health/employee IDs; Firebase rules should also enforce constraints.
- If you change the package id or Firebase project, update both `applicationId` in `app/build.gradle.kts` and download a new `google-services.json`.
