# Development

The application uses a native Kotlin Android UI and a platform-independent workflow module. Pinning: JDK 17, Gradle 8.13, Android Gradle Plugin 8.13.2, Kotlin/Compose compiler 2.2.10, Compose BOM 2025.08.01, compile/target SDK 36, minimum SDK 26 (Android 8).

Install JDK 17 and Android SDK platform 36/build-tools 36.0.0 using the official tools. Set `ANDROID_HOME` or create an ignored `local.properties` with the SDK location. The Gradle wrapper downloads its pinned distribution and checks its SHA-256.

```sh
./gradlew :core:test
./gradlew :app:assembleDebug :app:lintDebug
./gradlew :app:assembleDebugAndroidTest
```

The debug APK is built under the app's build outputs. It is an incremental development build, not a completed training app. GitHub Actions executes the same checks from a clean checkout. Use synthetic data for verification and keep signing material, local SDK settings and runner records outside Git.

The primary test boundary is the application workflow API. Android integration checks supplement it for the persistence, notification and backup platform contracts.

## Waydroid verification

Use `waydroid status` to identify the running image's IP, then connect with `adb connect <waydroid-ip>:5555` and approve the Android debugging prompt. Install the debug app and Android-test APK with `adb install -r`, then run:

```sh
adb shell am instrument -w io.github.pietvdberg.runningcoach.test/androidx.test.runner.AndroidJUnitRunner
```

The storage integration test uses its own synthetic database and does not clear the app's normal runner database. See `verification.md` for checks actually performed. A debug signing key is local tooling state; keep it outside Git and reuse it for development updates on the same test installation.
