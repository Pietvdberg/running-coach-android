# Verification Evidence

## Foundation increment — 3 December 2026

Only synthetic input was used. This evidence concerns the implemented foundation, not the complete v1.

| Check | Result |
|---|---|
| Workflow restart preserves goal | Pass: exact half-marathon distance and target duration retained. |
| Invalid goal preserves prior state | Pass: zero target duration rejected before persistence. |
| Availability and unknown performance survive restart | Pass: per-day limits and long-run preference retained; unknown volume and baseline times remain absent. |
| Android storage reopen | Pass on Waydroid Android 13 / API 33, x86_64: application workflow closes/reopens transactional SQLite storage and retains the goal. |
| Native installation and launch | Debug APK installs and launches successfully in the running Waydroid image. |
| Goal entry UI | Zero finishing duration rejected with a readable message; valid 10 km / 45-minute goal saved. |
| Preference entry UI | Available days, session limits and longer-run choice saved with optional performance/volume left unknown. |
| Android process restart | Force-stop/relaunch retains the entered goal and selected training days/long-run preference. |
| Unsaved preference recreation | Pass on Waydroid API 33 after reproducing and fixing loss of draft session limits and baseline times; see the foundation review. |
| Android lint | Pass with no errors; informational dependency-version and transaction-style warnings do not indicate app failures. |
| Clean-checkout CI | [Android verification passed](https://github.com/Pietvdberg/running-coach-android/actions/runs/47200706278): JVM tests, debug APK assembly and Android lint. |

The first workflow tests were observed failing before the corresponding implementation, then passing afterward. The Android storage integration test also failed compilation at the missing adapter before it was implemented, then passed on-device.

Reproduce local verification with the commands in `development.md`. The Android CI workflow performs a fresh-checkout build and JVM tests. OpenSpec strict validation remains a separate workflow. Additional feature verification will be appended as implementation proceeds.

## Initial planning increment — 3 December 2026

The no-baseline workflow creates an eight-week walk/run block without a race date. A measured 5 km / 25-minute baseline produces source-derived 35-minute easy running with the exact source easy range 6.03–7.06 min/km, independent of the desired target pace. Other fixtures cover full-session availability, future-only goal changes, rejected conflicting edits, persisted detail mode, and a non-blocking large-goal-gap warning. The warning fixture failed before implementation, then passed.

All three Android integration tests passed on Waydroid Android 13 / API 33: SQLite reopening, unsaved onboarding restoration, and Day/All visibility. Planning visibility uses its own synthetic database and a fixed clock; it does not clear or modify the normal runner database. The test-generated component capture is synthetic. The installed app also generated a block using the existing configuration and retained it across restart.

The initial generator has explicit supported bounds and deliberate differences from upstream, recorded in `zoned-integration.md`. Reporting/adaptation and platform/data-control tasks remain open. No full-v1 readiness claim is made by this increment.

## Reporting increment — 4 December 2026

Workflow tests cover completion without fabricated actuals, stable submission identities, timestamps and edit history, actual half-marathon achievement eligibility and explicit confirmation, revoked evidence after corrections, invalid-value atomicity, changed-workout comparability, separate affected areas, preserved skipped reports and no backlog. Red tests were observed before each workflow implementation, then green afterward.

Four Android tests pass in Waydroid API 33. The reporting UI test uses a separate synthetic SQLite database: it rejects a zero distance, records 10 km in 44:50, explicitly confirms achievement, edits distance to 9 km and displays the invalidated-evidence discrepancy. The test verifies report history and does not touch the normal app database. Debug APK assembly, test APK assembly and Android lint pass. The workflow test file passed 13 tests at this checkpoint.

Flags and contextual answers are persisted and editable; automatic plan adaptation remains pending. Report edits therefore do not yet apply/revert adaptive decisions. Tasks that require those decisions remain unchecked.

Independent planning/reporting review found and resolved two constraint/state inconsistencies. Targeted JVM regressions passed after both were observed failing. Two reporting Android tests now pass, including restoration of a two-area discomfort draft with distinct sharp-pain flags. The structured draft saver retains these fields together. See `reviews/planning-and-reporting.md` for the separate Standards and Spec reports. The provisional policy table is recorded in `training-policy.md` ahead of its adaptive implementation.
