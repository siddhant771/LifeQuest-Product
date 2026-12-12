# LifeQuest Android App

Kotlin + Jetpack Compose client for the LifeQuest API.

## Requirements

- Android Studio with Android SDK 37 installed.
- JDK 21.
- A running LifeQuest backend.

## Configure the API URL

Debug builds default to the Android emulator host:

```
http://10.0.2.2:8080/
```

For a physical device, pass your computer's LAN API URL with `-PLIFEQUEST_BASE_URL`. For release builds, a real HTTPS API URL is mandatory; release builds intentionally fail if the property is missing or is not HTTPS.

## Build

Debug APK:

```bash
./gradlew :app:assembleDebug
```

Release APK:

```bash
./gradlew :app:assembleRelease -PLIFEQUEST_BASE_URL=https://your-api-domain/
```

Run local unit tests:

```bash
./gradlew :app:testDebugUnitTest
```

The CI workflow runs unit tests and assembles both debug and release variants using a non-production HTTPS URL solely to verify compilation and release configuration. The CI release APK is not Play Store-ready until it is signed with your private upload keystore. Keep the keystore and passwords outside Git; configure them securely in your release environment. Replace the CI URL with the deployed backend URL when producing a real release.

## Offline behavior and account privacy

- Access tokens are encrypted using Android Keystore.
- Offline proof submissions are stored locally and tagged with the account that created them.
- Background proof sync only reads the active account's queue and stops if the account changes.
- Cached missions are scoped by account ID.
- Room migrations preserve existing local records while adding account ownership metadata.
