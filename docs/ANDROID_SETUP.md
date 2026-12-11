# Android setup

## Backend URL

The Android client reads its backend base URL from the Gradle property `LIFEQUEST_BASE_URL`.

For the Android Studio emulator, the default is:

```properties
LIFEQUEST_BASE_URL=http://10.0.2.2:8080/
```

For a physical Android device, set the property to the backend host reachable from that device, for example your development machine's LAN address. Do not commit a private LAN address or credentials.

For a production build, pass the HTTPS endpoint as a Gradle project property:

```bash
./gradlew assembleRelease -PLIFEQUEST_BASE_URL=https://api.example.com/
```

The URL must point to the API root and should end with a slash. The client normalizes the trailing slash automatically.

## Build

```bash
./gradlew :app:assembleDebug
```

The CI workflow builds the debug APK. Production release signing and deployment configuration must be supplied separately; signing secrets must never be committed to the repository.
