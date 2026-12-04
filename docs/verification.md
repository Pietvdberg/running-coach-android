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

## Adaptive policy increment — 4 December 2026

The two workflow test classes pass **28 JVM scenarios** (15 foundation/planning/reporting and 13 adaptation workflows, with additional parameterized cases). Debug APK assembly, test APK assembly and Android lint pass. Each new adaptive rule was observed failing its targeted workflow test before implementation; additional boundary/catch-up cases guard the combined result.

**Six Android tests pass on Waydroid Android 13 / API 33**, using separate synthetic databases. The new adaptive test checks that exceptionally hard confirmed feedback replaces forthcoming instructions, that the obsolete workout title disappears, and that correcting the report restores its prior structure on screen. Existing persistence, draft-restoration, visibility, reporting and achievement tests remain green.

Verified numeric examples include the 5% aggregate cap (120 → 126 minutes), 80% completion gate, two detailed reports, expected-relative effort, contextual 20% easier replacement (40 → 32), two-of-three 10% reduction (120 → 108), inclusive 14-day same-area recurrence, isolated mild-flag maintenance, acute suspension across a weekly boundary, missed-week catch-up without accumulated progression, and repeat/edited evidence without compounded changes. Regeneration is checked for retained performed prescriptions, acute restrictions, non-compounded reductions and rest-day constraints around retained sessions.

The reviewable mappings, rule version, operational definitions and remaining platform limitations are recorded in `training-policy.md`. Local background reminder scheduling, rescheduling and manual backup controls remain open; this checkpoint is not full-v1 readiness.

A further minimum-structure regression was observed failing after several valid reductions: the failed fit could restore the larger original template. It now preserves the existing effective prescription, records a policy/evidence-linked explanation and displays a constraint warning with alternatives. Reprocessing the unchanged conflict is idempotent.

## Review corrections and rescheduling — 4 December 2026

The combined workflow classes pass **33 JVM scenarios**: 15 foundation/reporting, 15 adaptation and three scheduling workflows. Debug/test APK assembly and lint pass. New red/green regressions cover exceptional/pattern overlap, a pending reduction followed by corrected exceptional feedback, clearing acute suspension on replacement, stable workout identity through moves, rejected full-session/rest/deadline conflicts, and changed-calendar maintenance without altering unrelated future weeks. The fixed adaptive checkpoint also passed [fresh-checkout Android CI](https://github.com/Pietvdberg/running-coach-android/actions/runs/47248375856).

Seven Android tests pass on Waydroid API 33. The rescheduling UI test rejects an unavailable Wednesday and accepts the offered Friday, preserving the workout ID and component instructions. Core-only reminder preference/intent planning additionally passes a focused persistence, timezone, move, completion and no-replay workflow; Android delivery/permission handling is still pending.

## Platform controls and integrated journey — 4 December 2026

The complete JVM suite passes **39 workflow scenarios**, with zero failures/errors. It includes a synthetic offline runner journey through planning, reports, weekly progression, a constraint-checked move, contextual reduction, discomfort, measured achievement, goal/report corrections, skip, backup/delete/import and restart. Additional platform-boundary scenarios verify state publication after persistence, recoverable reminder failure, retry, strict invalid-backup atomicity and precise history/provenance round trips.

**All 10 Android tests pass on Waydroid Android 13 / API 33, x86_64.** The custom test runner substitutes a synthetic application database and reminder namespace; production records are preserved. Tests cover current instructions and notification navigation, POST_NOTIFICATIONS granted status, native alarm registration, controlled delayed receiver delivery, deduplication, obsolete notification cancellation, controlled boot/timezone broadcasts, UI state publication, real document-provider backup reads/writes, replacement/deletion confirmation and packaged backup/transfer exclusions. A separate denied-permission run passes one notification integration test and confirms the app remains usable. The original denied permission was restored and the normal application restarted afterward.

The backup UI test injects document picker results pointing to a real, test-owned Downloads document; it does not automate the system picker's visual interface. Receiver tests invoke controlled platform events; they do not prove physical reboot delivery, precision at a particular wall-clock minute, or all manufacturers' background behavior. No recipient physical phone is available, and no other Android runtime API has been exercised. Minimum API 26/target 36 compatibility is checked by build/lint, not claimed as runtime-tested.

Debug APK assembly, instrumentation APK assembly and Android lint pass. The packaged app excludes automatic cloud/device transfer and has no INTERNET or SMS permission. A stable local debug key is reused for installation updates and kept outside Git. Build/update instructions are in `private-apk.md`; reminder and recovery limitations are in `notifications.md` and `backups.md`. Public source contains synthetic fixtures only. Private APK delivery remains a separate action.


Final independent platform review reproduced an export/import mismatch for accepted area labels differing by internal whitespace. A shared record-identity rule fixes it without reinterpreting historical labels; recurrence matching remains separate. The additional round-trip regression failed before the correction and passed afterward. The complete suite now contains **40 JVM scenarios**. The actual manual-backup filename suffix is also ignored by Git. See `reviews/platform-and-recovery.md` for the separate review axes and resolutions. The platform checkpoint passed [fresh-checkout Android CI](https://github.com/Pietvdberg/running-coach-android/actions/runs/47279564735) and [strict OpenSpec CI](https://github.com/Pietvdberg/running-coach-android/actions/runs/47279564691).


After the review correction, the complete **40-scenario JVM suite** and all **10 Android integration/UI tests** passed again against the rebuilt APK. APK/test-APK assembly and lint pass. The original notification permission was restored to denied, the normal app restarted and its production data retained. The final APK signature verifies with the same local certificate. All **47/47** OpenSpec tasks are complete, strict validation passes and GitHub issue #1 is closed. The change remains unarchived for owner review.

## Preferences and interactive test mode — 4 December 2026

The missing visible preference Back control was reproduced by an Android UI assertion before the fix. Navigation now supports cancellation without changing saved profile/plan and leaving/reopening first-time preferences. Starting level is shown before availability; a 5 km / 25:00 baseline is saved as 1500 seconds using the existing current-fitness rules. Existing draft-restoration tests remain green.

The full suite passes **40 JVM scenarios and 14 Android tests** on Waydroid Android 13 / API 33. Two new preference tests cover cancel/save and first setup; two environment tests cover loading a demo, entering actual distance/time/RPE through normal reporting, advancing the simulated date, reopening persisted test data, clear-test confirmation, unchanged real runner state, disabled reminder controls and routing a real-workout request out of test mode. Synthetic databases and a separate test namespace were used throughout. No production runner data was copied or cleared.

Debug APK/test-APK builds and lint pass; both OpenSpec changes pass strict validation. See `test-environment.md` for entry and usage. Test mode reuses normal rules rather than bypassing them. Its simulated date and records stay separate; the production database schema and coaching policy did not change.

The additional denied-notification integration run passes. Notification permission was restored to its captured pre-test state (granted), and the normal application restarted. The independent [Standards and Spec reviews](reviews/preferences-and-test-mode.md) report zero material findings. The checkpoint passed [Android CI](https://github.com/Pietvdberg/running-coach-android/actions/runs/47288816193) and [OpenSpec CI](https://github.com/Pietvdberg/running-coach-android/actions/runs/47288816998).

After narrowing the system-Back handler to the visible preference editor, the rebuilt APK again passes all 14 Android tests and lint. The local private APK was replaced, signature verified, and the normal application restarted with its existing runner state and original notification permission retained. All three follow-up tasks are complete; the change remains unarchived for owner review.

## Rolling Week and discomfort resolution — 4 December 2026

Two Android regressions first failed on the exact reported behavior: a Sunday Week view omitted the next Tuesday's detailed workout, and the discomfort alert had no Resolve follow-up action. Both now pass. On Sunday 27 December 2026, Week details include Tuesday 29 and Thursday 31 December, while Sunday 3 January remains a training-day marker. Week is today through today+6; Day/All and Monday policy reviews retain their meanings.

The direct follow-up test verifies cancellation without mutation, confirmed resolution, disappearance of the alert, retained measurements/report revision, persistence and removal of unsupported future acute suspension. Two new core workflows additionally cover independent areas, repeated resolution without duplicate history, invalid identifiers with no mutation, reopening a flag through report editing, separate same-area reports and resolved recurrence proposals. Other unresolved flags remain effective.

The full suite passes **42 JVM scenarios and 16 Android tests** on Waydroid Android 13 / API 33. Debug/test APK assembly and lint pass. All fixtures are synthetic and isolated; the normal runner database was preserved. The captured original notification permission was granted and remains granted; the normal app was restarted after instrumentation. The rebuilt private APK was signature-verified and saved locally. No new data format or training-policy version is required.

Independent [Standards and Spec review](reviews/rolling-week-and-resolution.md) found no material issues. All three follow-up tasks are complete, with strict validation passing for all active changes; they remain unarchived for owner review.

## Historical review basis and unknown weekly volume — 4 December 2026

The full-main review's two P2 findings were reproduced before implementation. The focused initial run failed three of four scenarios, including both confirmed defects. The planner now selects beginner walk/run when weekly volume is absent while retaining measured performance. Each weekly review stores its historical prescribed schedule; moving a past missed workout cannot shrink the original completion denominator. Completion facts remain live, while schedule membership is frozen.

The complete JVM suite passes **47 scenarios**, including five new regression methods: known performance/unknown volume, the original two-move case before and after the first review, legitimate advance schedule changes, legacy backups without snapshot fields, and a past week whose missed assignments all leave the live calendar. Tests cover idempotency, exact backup round trips and rejection of an invalid imported snapshot without mutation. Older data recovers past assignments from retained revision history; the additive snapshot field has a default and does not reset runner records.

All **17 Android tests pass on Waydroid Android 13 / API 33**. The new onboarding workflow enters 25:00 at 5 km, leaves weekly distance blank, generates a walk/run block and verifies the performance remains present and volume unknown. Existing planning, reporting, adaptation, rescheduling, notification, backup and sandbox tests stay green. Debug/test APK builds, lint and strict OpenSpec validation pass. Independent [Standards and Spec review](reviews/p2-policy-fixes.md) found no new issues.

The updated private APK is installed in Waydroid and saved locally with its signature verified. The normal application was restarted; production runner facts and the captured original granted notification permission were preserved. Existing blocks are not silently replaced at upgrade; the corrected beginner selection applies to creation or explicit regeneration. The separate nonblocking validation-refactor finding was not part of the requested two-P2 fix.


## Workout-first UI/UX redesign — 4 December 2026

The confirmed [UX specification](ux-specification.md) is implemented. The complete **56-scenario JVM suite** passes, preserving coaching/progression/achievement and historical-review regressions. New workflows cover noncommitting plan preview, persistent display/theme choices, raw partial drafts, automatic/explicit completion, untouched forms, delayed checkpoints, discard/save failures and retry, exact occurrence-time precision, distinct check-in status versus new-run evidence, grouped target membership, imported-popup suppression and actual-only Dashboard calculations. Dashboard coverage includes exact half-marathon target pace, local date boundaries across New Year, inclusive 7/30/90-day ranges, unknown measurements/RPE, corrections and declared-intent filters.

All **20 Android tests pass on Waydroid Android 13 / API 33, x86_64**. Existing setup/reporting/history/achievement, adaptation, rescheduling, notification, backup and Test/Admin checks remain covered through the new navigation. New UI checks exercise intentional Back versus actual activity backgrounding, unrated slider/clear, discard/cancel, check-in Later/status/group resolution, Dashboard point details/type filters, both explicit theme overrides and a **360dp-wide layout at 1.6× font scale**. A separate denied-notification integration test also passes. Original notification permission was captured as granted, restored to granted and verified; the normal application was restarted after instrumentation. No production database was cleared, replaced or exported.

The initial lifecycle check exposed a stale dirty-state closure; the synthetic unscheduled-run check exposed a null workout link matching an old manual report. Both were corrected and rerun. Workflow tests additionally reproduced loss of occurrence-time precision during measurement edits and a persistence-failure discard defect before correction. Untouched forms now create neither empty drafts nor false completions; unchanged legacy reports retain their facts and revision count. Independent [Standards and Spec reviews](reviews/runner-ux.md) report zero remaining findings after corrections.

Debug APK assembly, instrumentation APK assembly and Android lint pass. Lint reports no errors; existing adapter/dependency suggestions remain nonblocking. All five active OpenSpec changes pass strict validation. The source checkpoint passed [OpenSpec CI](https://github.com/Pietvdberg/running-coach-android/actions/runs/47418400065); [Android clean-checkout CI also passes](https://github.com/Pietvdberg/running-coach-android/actions/runs/47418400042). The installable private APK was copied locally and its signature verified against the existing development certificate. The source remains public; APK/signing material and runner records remain outside Git.

Normal-text foreground/background pairs in the implemented palettes range from 4.93:1 to 17.70:1; all RPE label gradient stops exceed 4.5:1. Native screenshots were inspected for readable wrapping, visible actions and the neutral unknown-effort label. These are synthetic data at enlarged text; the Dashboard screenshot is scrolled to its chart/list section. Chart markers have selectable text alternatives and the slider exposes its unrated/value state. This is not a full external screen-reader usability audit.

| Light Training · 360dp, 1.6× | Dark Dashboard · 360dp, 1.6× |
|---|---|
| ![Synthetic Training, light theme](images/ux-training-light-large-text.png) | ![Synthetic Dashboard, dark theme](images/ux-dashboard-dark-large-text.png) |

Runtime claims remain limited to the tested Waydroid image; the recipient's physical phone, other Android versions, physical reboot delivery and manufacturer-specific background restrictions have not been runtime-tested. No GPS, AI, backend, cloud transfer, email/SMS or Grafana integration was added. Existing actual prescriptions/history and coaching policy remain authoritative.


## Testing infrastructure — 5 December 2026

The requested testing-setup workflow is implemented in the `strengthen-testing-infrastructure` OpenSpec change and [issue #6](https://github.com/Pietvdberg/running-coach-android/issues/6). [Analysis and business-logic review](testing-analysis.md) and [executable testing commands](testing.md) document the chosen layers and limitations.

**57 core JUnit4 workflows and one Android-module local input test pass.** JaCoCo 0.8.14 generates HTML/XML reports. The core suite covers **1,164 of 1,201 executed-source lines (96.92%)** and **1,460 of 2,009 branches (72.67%)**. These metrics describe local core workflows; Android UI/platform execution is not included in the app-local coverage percentage. The added intent-classification workflow verifies preserved Easy/Fartlek/Long prescriptions, beginner walk/run and a slow declared Fast run without inventing policy comparability.

Hilt 2.57.1 and KSP 2.2.10-2.0.2 provide the production graph and custom isolated test application. Existing application consumers and constructor-injected workflow tests remain valid. `InjectedWorkflowTest` replaces StateStore, Clock and ReminderSink through Hilt test bindings, rejects a write, preserves the old state and records one report after recovery/retry. Production application ID, `coach.db`, reminder namespace, data schema and signing certificate are retained.

All **24 Android tests pass on Waydroid Android 13 / API 33 x86_64**. Additions include actual in-memory SQLite replacement/trigger failure/rollback/recovery, menu/drawer Back, restored Dashboard period/type and partial run-log restoration. Existing persistence, policy, reports, achievement, notifications, backups and Test/Admin checks remain green. The separate denied-notification test also passes; the original granted permission was restored and the normal application restarted. Production runner records were not cleared, replaced, exported or used as fixtures.

The Dropshots 0.6.0 suite compares **200 versioned synthetic images**: 16 screen/state fixtures at nine 400/610/900 by 400/500/1000dp combinations plus dark and 1.5× font variations; two component fixtures across both themes and font scales. Dimensions of all 200 PNGs were checked, representative states/themes/scales were visually inspected, and all comparisons pass. Training/suspension fixture preconditions prevent accidentally recording a rest day under a training label. Native reference environment: physical 3840×2112, density 270 dpi, Waydroid image `TQ3A.230901.001/eng.aleast.20260927.215901`, x86_64. Captures contain the synthetic Compose subtree, excluding live system notifications and real runner data.

The initial comparison correctly exposed a 426-pixel fading hamburger ripple. Visual-only navigation now invokes semantic click actions to capture idle controls consistently; behavior tests retain touch interaction. Dropshots' comparator and zero-differing-pixel count validator were not loosened. A deliberate displayed-goal change then failed with **1,516 differing pixels**, proving the negative path. The source PNG hash manifest remained unchanged, and the subsequent normal full run passed. Recording is explicit and never performed by CI or an ordinary validation run.

Debug APK assembly, test APK assembly, both local coverage reports and lint pass (zero lint errors; dependency/adapter suggestions remain nonblocking). All six active OpenSpec changes pass strict validation. [Clean-checkout Android CI](https://github.com/Pietvdberg/running-coach-android/actions/runs/47446800829) and [OpenSpec CI](https://github.com/Pietvdberg/running-coach-android/actions/runs/47446800890) pass for source checkpoint `6dc35af`. CI uploads local coverage/test reports and compiles instrumentation; the device result above was obtained locally in Waydroid.

The existing instrumented Compose/JUnit4 stack is retained. No mocking library, Robolectric or unrelated system-UI framework was added. The deprecated standalone Compose Preview Screenshot plugin was not introduced; AGP test-suite screenshots require a separate AGP 9.5+ migration. AGP remains 8.13.2. Product behavior, coaching thresholds, phone-only persistence and backup/permission exclusions remain unchanged. Other devices/renderers require separately reviewed screenshot baselines; the recipient's physical phone and other Android versions are not claimed runtime-tested.
