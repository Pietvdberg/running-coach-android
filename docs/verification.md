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
