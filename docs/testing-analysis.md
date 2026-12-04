# Testing setup analysis

Baseline: `18f609e`, inspected 5 December 2026. Requested workflow: testing-setup.

| Area | Existing setup | Action |
|---|---|---|
| DI | Manual constructor injection; StateStore, Clock, ReminderSink boundaries | Add Hilt runtime graph and explicit test replacements; preserve these seams |
| Local tests | JUnit4 4.13.2, 56 runner-workflow scenarios in core | Keep and report coverage |
| Mocking | None | Use fakes; no mocking library needed |
| Robolectric | None | Keep the requested/existing instrumented stack rather than duplicate all UI tests |
| UI | Fully Compose, Material3; Compose BOM 2025.08.01 | Keep Compose Testing APIs and semantic selectors |
| Behavior/platform tests | 20 Android tests, custom isolated runner; additional denied-permission run | Preserve and extend SQLite/navigation/restoration checks |
| Screenshots | Native captures inspected manually, no golden comparisons | Add Dropshots device comparisons and reviewable size/theme/font references |
| End-to-end | A few broad Compose/platform journeys, controlled notification/document contracts | Preserve small journey layer; system picker visuals and physical reboot are not claimed tested |
| Coverage | No JaCoCo reports | Add core and Android local-test reports; label scopes accurately |
| Build | AGP 8.13.2, Kotlin 2.2.10, JDK17, SDK36/min26 | Keep versions; no AGP upgrade |

Compose Preview Screenshot Testing's standalone setup is deprecated. Its test-suite replacement requires AGP 9.5.0-alpha03+; this project is not upgraded as part of testing setup. Dropshots supplies the requested device visual layer. No unrelated Espresso, MockK, Robolectric or UIAutomator dependencies are introduced merely to increase library count.

## Business-logic review tasks

Review each item through the public TrainingCoach/adapter boundary, supported by JaCoCo diagnostics; a class/file is not itself a reason to create a private-method test.

- [x] TrainingCoach: atomic save/publication, failure/retry and environment isolation.
- [x] ZonedPlanner, ZonedPaces, ZonedCatalogue: unknown fitness, constraints, source/pace parity and attribution.
- [x] TrainingPolicy, WeeklyReviews, DiscomfortReviews, BlockAssessment, PolicySettings: progression/reduction, calendar evidence, recurrence and block reassessment.
- [x] RunLogging, ReportChanges, RunReport, FollowUps: raw drafts, actual facts, precision/history, stable identity, check-in status versus evidence.
- [x] Rescheduling, TrainingPlan: rest/availability constraints, identity and rolling presentation dates.
- [x] Dashboard: occurrence dates, exact distances, intent classification and missing measurements.
- [x] ManualBackups, BackupValidation, StateStore: atomic replacement, malformed input, complete history and file-backed durability.
- [x] ReminderPlanning and Android WorkoutReminderScheduler/ReminderReceiver: local dates, permissions, deduplication and platform reconciliation.
- [x] SQLiteStateStore: real engine snapshot transaction/replacement, plus existing on-disk reopen tests.
- [x] TestEnvironment: synthetic namespace/date/reset routing and actual runner isolation.

Framework references: [Hilt testing](https://developer.android.com/training/dependency-injection/hilt-testing), [Hilt Gradle setup](https://dagger.dev/hilt/gradle-setup), [Dropshots](https://github.com/dropbox/dropshots), [JaCoCo release history](https://www.jacoco.org/jacoco/trunk/doc/changes.html). Results and commands will be recorded after execution.

## Review outcome

All listed business files were reviewed against the existing workflow/platform suites and JaCoCo source-file diagnostics. The final local suite contains **57 core workflow scenarios and one Android-module baseline-input test**. Core executed-line coverage is **1,164/1,201 (96.92%)** and branch coverage **1,460/2,009 (72.67%)** with JaCoCo0.8.14. These are local workflow metrics, not Android UI/platform coverage.

The review added a workflow for preserved linked Easy/Fartlek/Long intent, beginner walk/run and a deliberately slow declared Fast run. Corrections retain prescription classification, and a manual type still cannot invent policy comparability. Android additions cover injectable failure/retry, actual SQLite rollback/recovery and navigation/raw-draft restoration. Remaining uncovered branches include defensive validation and catalogue/model paths; no implementation-mirroring tests or arbitrary percentage gate were added just to increase a score.

The device visual suite passes all 200 reference comparisons. A deliberately changed goal failed with 1,516 differing pixels, and source-reference hashes remained unchanged. Full results and the pinned recording environment are recorded in [verification evidence](verification.md). Library/framework setup follows the primary references above. The exact commands, report scopes and reference-update rules are maintained in [testing.md](testing.md).
