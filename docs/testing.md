# Testing strategy and commands

Use JDK17 and the pinned SDK/Gradle versions in [development.md](development.md). The [initial analysis and business-logic review inventory](testing-analysis.md) records why these layers were selected. Product tests use synthetic records; `coach.db` is never a fixture.

## Local workflow and input tests

```sh
./gradlew :core:test :core:jacocoTestReport
./gradlew :app:testDebugUnitTest :app:jacocoDebugUnitTestReport
./gradlew :app:assembleDebug :app:assembleDebugAndroidTest :app:lintDebug
```

Core JUnit4 workflows are the primary behavioral seam. Use a controlled Clock, disposable StateStore and captured ReminderSink for business rules; add assertions about runner-observable outcomes rather than private helper implementations. Existing file-backed tests prove durable reopening. The Android module's local test covers pure baseline-time input; its report does not include device tests.

Reports:

- Core: `core/build/reports/jacoco/test/html/index.html` and `jacocoTestReport.xml`.
- Android **local tests only**: `app/build/reports/jacoco/jacocoDebugUnitTestReport/html/index.html` and its XML sibling.
- JUnit results: each module's `build/test-results/` and `build/reports/tests/`.

Coverage is diagnostic, not a medical-policy correctness score or a substitute for workflow assertions. Generated Hilt classes are excluded from the app report. An app-local percentage must not be presented as coverage of the instrumented UI suite. CI executes local tests/reports, compiles instrumentation and uploads reports; it does not claim that the pinned Waydroid image ran on a GitHub host.

## Device behavior and platform checks

Connect Waydroid with adb and set `ANDROID_HOME` (or put adb on PATH). Build both APKs before using the script:

```sh
scripts/device-tests.sh --workflows
scripts/device-tests.sh --notifications-denied
```

The custom runner uses a generated Hilt test application extending the isolated synthetic application. Existing component tests can construct TrainingCoach directly; tests replacing graph dependencies use `@HiltAndroidTest`, `HiltAndroidRule` and explicit `@BindValue` fakes. `InjectedWorkflowTest` replaces StateStore, Clock and ReminderSink without touching production storage or Android reminders.

`InMemorySQLiteTest` uses actual Android SQLite with a null database name, checks replacement leaves one snapshot, and uses a real failing trigger to verify rollback/recovery. The file-backed reopen suite remains essential because in-memory tests cannot prove durability. `NavigationRestorationTest` exercises menu selection, drawer Back, restored period/type, partial log restoration and exactly one later completion. Existing notification and Test/Admin checks cover deep-link routing; there are no multiple backstacks to test.

The script installs with `-r`, captures/restores notification permission and restarts the normal application. It treats JUnit failures as failures even when `am instrument` exits zero. It never uninstalls or clears production data. Device logs are under `app/build/reports/device-testing/`.

## Visual comparisons

Dropshots 0.6.0 supplies real device image assertions. `VisualRegressionTest` contains 16 screen/state fixtures, each rendered at all nine combinations of widths **400/610/900dp** and heights **400/500/1000dp**, plus 400×500 dark, light 1.5× and dark 1.5× variants. Two component fixtures cover light/dark and 1.0/1.5× text. Total: **200 reference images**.

The fixtures include training/rest/suspension, populated/empty Dashboard, history, preferences, goal/profile editors, settings, logging, workout detail, four setup steps, effort labels and a workout component. `DeviceConfigurationOverride` controls size, font and dark mode. Captures contain the synthetic Compose subtree, not the phone's clock, notifications or real runner. Visual navigation uses semantic clicks to capture idle controls consistently; touch/ripple interaction remains in behavior tests. Pixel tolerances are not relaxed to hide transient animation.

Validate after building the test APK with current references:

```sh
scripts/device-tests.sh --visual-only
scripts/device-tests.sh --all
```

Reference images live under `app/src/androidTest/screenshots/screens/` and are merged into the test APK by the Dropshots plugin. Private device output is under the test-owned `Android/data/io.github.pietvdberg.runningcoach/files/dropshots/`; the custom script uses this instead of shared Downloads. Differences and instrumentation logs are build artifacts, not new references.

### Deliberate reference updates

```sh
scripts/device-tests.sh --record-visuals
# Inspect the changed PNGs and fixture state before accepting them.
./gradlew :app:assembleDebugAndroidTest
scripts/device-tests.sh --visual-only
scripts/device-tests.sh --visual-negative-control
```

Use these project commands rather than the upstream shared-Downloads recording task: this harness enables recording only through its explicit instrumentation argument. Recording and the negative control cannot be combined. A normal test run fails on missing/different references; it never silently accepts them. The negative control changes the displayed goal and must be rejected by the ordinary comparator without modifying baseline files.

To inspect mismatch images:

```sh
adb pull /sdcard/Android/data/io.github.pietvdberg.runningcoach/files/dropshots/diff app/build/reports/device-testing/
```

Pin the recording environment before accepting changes: Waydroid Android13/API33 x86_64, physical resolution 3840×2112 and density270dpi, English UI/fonts and the same rendering environment. The recorded image fingerprint is `waydroid/lineage_waydroid_x86_64/waydroid_x86_64:13/TQ3A.230901.001/eng.aleast.20260927.215901:userdebug/test-keys`. Image comparison is renderer-dependent. Other Android versions require separately reviewed baselines. Do not mask an unexplained difference with wider tolerances or automatic recording.

The existing device stack is retained. No Robolectric, mocking framework or extra system-UI dependency is necessary for these tests. The deprecated standalone Compose Preview Screenshot plugin was not introduced; the newer test-suite setup needs AGP9.5.0-alpha03+, which remains a separate migration decision.
