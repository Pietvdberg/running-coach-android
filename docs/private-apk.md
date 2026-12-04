# Private APK build and updates

Install JDK 17 and the SDK versions in [development.md](development.md), then run:

```sh
./gradlew :core:test :app:assembleDebug :app:lintDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

The stable application ID is `io.github.pietvdberg.runningcoach`, minimum Android 8 / API 26, target API 36. Runtime verification was performed on Waydroid Android 13 / API 33, x86_64; other OS versions and the recipient's physical phone have not been tested. Open the app after installation and configure notification permission/time. Export a backup before updating.

The debug APK is signed automatically with the local Android debug key. Reuse that same private key for updates to this development installation: Android rejects an update signed with a different key. Preserve the local Android user directory/keystore securely outside Git; never commit keys or passwords. A clean checkout can reproduce the build steps, but a newly generated key produces a different signature and APK bytes. Do not uninstall just to resolve a signature conflict without first exporting data.

This prototype uses a debug build for private evaluation. A future release build needs an owner's stable release keystore stored outside Git and explicit signing configuration. Publishing an APK or sending it to the runner is a separate action; source publication does not publish runner data or signing material. SHA-256 and signing-certificate verification can identify a particular private build:

```sh
sha256sum app/build/outputs/apk/debug/app-debug.apk
# Use the installed SDK build-tools apksigner:
apksigner verify --print-certs app/build/outputs/apk/debug/app-debug.apk
```
