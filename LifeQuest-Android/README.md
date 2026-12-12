# LifeQuest Android

A Kotlin, Jetpack Compose, MVVM and Hilt Android client for the LifeQuest REST API.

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

The Android CI workflow runs unit tests, launches the app on an emulator, and builds debug and release APKs. Its downloadable APKs are unsigned review builds. Sign a release with your private distribution key before publishing; never commit the keystore or credentials.

## Current app flows

Registration and login, profile onboarding, goals, assessments, roadmaps, milestones, weekly targets, mission calendar and recurrence, reminders, proof submission/history, offline proof retry, XP, achievements, progress, and account-scoped local mission/proof data.

The main loop is: register/sign in → finish profile onboarding → create a goal → complete an assessment → generate a roadmap → explore milestones and weekly targets → start a daily mission → submit proof → receive reviewer verification → earn XP and achievements. Proof verification is intentionally server-side; the review key is never stored in the Android app.

Hilt supplies the API, repository, database, and ViewModel dependencies. The client uses Retrofit against the versioned `/api/v1` endpoints. PostgreSQL, JWT issuance, and server deployment belong to the separate Java backend project.
