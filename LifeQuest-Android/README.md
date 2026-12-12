# LifeQuest Android

A Kotlin and Jetpack Compose Android client for the LifeQuest REST API.

## Requirements

- JDK 21
- Android SDK 36 (platform and build tools 36.0.0)
- A reachable LifeQuest Java backend

## Configure the backend URL

Debug builds default to the Android emulator host at `http://10.0.2.2:8080/`. For a physical device, pass the backend's LAN URL with `-PLIFEQUEST_BASE_URL`. Release builds require an HTTPS URL.

## Build and test

From this directory:

```bash
./gradlew :app:testDebugUnitTest :app:assembleDebug
./gradlew :app:assembleRelease -PLIFEQUEST_BASE_URL=https://api.example.com/
```

The Android CI workflow runs unit tests and builds debug and release APKs. It uploads unsigned APKs as a workflow artifact for review. The release APK still needs signing with the private Play upload key before Play Console upload. Never commit the keystore or credentials.

## Current app flows

Registration and login, profile onboarding, goals, assessments, roadmaps, milestones, weekly targets, mission calendar and recurrence, reminders, proof submission/history, offline proof retry, XP, achievements, progress, and account-scoped local mission/proof data.

The client uses Retrofit against the versioned `/api/v1` endpoints. PostgreSQL, JWT issuance, and server deployment belong to the separate Java backend project.
