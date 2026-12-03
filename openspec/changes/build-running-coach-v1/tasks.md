# Tasks

All tasks below are implementation work and are intentionally unchecked. Planning artifact completion does not mean the app is implemented. Refer to the five capability specifications for behavioural contracts and to the design for architecture and trade-offs.

## 1. Runnable local foundation

- [ ] 1.1 Scaffold a native Kotlin Android application with pinned compatible build/UI dependencies and a Gradle wrapper; verify a clean checkout can assemble a debug APK and record the toolchain requirements.
- [ ] 1.2 Introduce the application workflow boundary with a controlled clock, persistence adapter and reminder adapter; verify a synthetic configure/read/restart workflow persists state through that boundary.
- [ ] 1.3 Add goal entry for 5 km, 10 km and half marathon with target duration and optional deadline; verify invalid inputs and precise half-marathon storage through workflow scenarios.
- [ ] 1.4 Add optional performance baselines, weekly volume and availability/session limits; verify omitted measurements remain unknown and full-session limits survive restart.
- [ ] 1.5 Document the runnable foundation and its verification commands; verify the commands work from a clean checkout and keep any sample data synthetic.

## 2. Bounded Zoned integration and initial planning

- [ ] 2.1 Pin a Zoned source revision and select the required beginner/5 km/10 km/half-marathon catalogue; verify provenance, license notices and attribution identify the imported code/data separately.
- [ ] 2.2 Adapt the required generator/pace logic behind the workflow boundary; verify representative synthetic source-conformance fixtures and record deliberate differences.
- [ ] 2.3 Implement unknown-baseline walk/run planning without a required race date; verify no-baseline/no-deadline onboarding produces a beginner block rather than a continuous-running assumption.
- [ ] 2.4 Enforce available days, long-run preference, full-session limits and explicit training spacing; verify fitting schedules and explained alternatives for conflicts.
- [ ] 2.5 Display the provisional block window and current-fitness prescriptions; verify target finishing pace is not imposed on every workout and block end is not labelled achievement prediction.
- [ ] 2.6 Add goal editing and future-only plan regeneration; verify completed prescriptions, reports and goal revisions remain available.
- [ ] 2.7 Document source integration limits and supported configurations; verify links and examples match the implemented workflows.

## 3. Daily experience and manual reporting

- [ ] 3.1 Implement day-detail default, week detail and all-known-workouts detail; verify persisted switching and training-day-only markers for the following two weeks in limited modes.
- [ ] 3.2 Render complete workout structure and expected effort with rule explanations; verify changed prescriptions replace obsolete instructions on screen.
- [ ] 3.3 Implement completed/skipped/unknown states and optional distance, whole-session elapsed duration and RPE; verify past unreported sessions remain unknown and completion-only reports fabricate no values.
- [ ] 3.4 Explain the overall 1–10 RPE scale and whole-session totals in reporting; verify input bounds and retain occurrence, original entry and edit timestamps.
- [ ] 3.5 Add interval-followed assumptions, deviations and unfinished-session context; verify changed sessions are not automatically treated as comparable evidence.
- [ ] 3.6 Add discomfort area/course/acute flags and short follow-up/resolution state; verify unrelated areas remain distinct and flags persist through restart.
- [ ] 3.7 Add manual unscheduled reports, report edits and measured achievement confirmation; verify qualifying performance, missing measurements and corrected achievement evidence through workflow scenarios.
- [ ] 3.8 Document report meanings and assumptions; verify examples use elapsed whole-session totals without inferred interval split measurements.

## 4. Explainable adaptation policy

- [ ] 4.1 Create versioned policy data and review expected overall-session RPE mappings for the imported catalogue; verify unmapped workouts cannot support effort-based increases and preserve the provisional-policy label.
- [ ] 4.2 Implement post-report review and Monday review with catch-up/deduplication; verify controlled-clock scenarios including missed execution and repeated processing.
- [ ] 4.3 Implement minimum feedback, 80% completion and no-unresolved-flag gates; verify one detailed report and two-of-three completion both prevent increases.
- [ ] 4.4 Implement the 5% weekly duration cap with no simultaneous pace/frequency increase; verify a 120-minute eligible baseline cannot produce more than 126 minutes and rounding cannot bypass the cap.
- [ ] 4.5 Implement contextual follow-up and the exceptional-effort response; verify a qualifying RPE 9 report against a 3–4 range changes a forthcoming 40-minute demanding session to 32 minutes easy without moving rest days.
- [ ] 4.6 Implement the two-of-last-three effort pattern and 10% coming-week reduction; verify qualifying three-report evidence, insufficient history, comparable-report filtering and no stacked percentages.
- [ ] 4.7 Implement isolated mild-discomfort handling and same-area recurrence within 14 days; verify an isolated mild flag alone does not reduce training and a recurring pattern prompts follow-up/easier-week proposal.
- [ ] 4.8 Implement acute pain restrictions, action precedence and explicit follow-up state; verify a single qualifying flag suspends demanding workouts and is not cleared automatically at a weekly boundary.
- [ ] 4.9 Apply adjustments to valid future workout components with evidence-linked explanations; verify completed prescriptions remain unchanged and repeated submissions cannot compound changes.
- [ ] 4.10 Add block-end reassessment from actual reports; verify insufficient evidence maintains level without a goal-achievement forecast.
- [ ] 4.11 Document actual policy mappings, thresholds and known limitations; verify every accepted worked example through the application boundary and link results to the policy version.

## 5. Scheduling and local notifications

- [ ] 5.1 Implement constraint-checked moves and explicit skips; verify identity preservation, conflict alternatives and absence of make-up backlog.
- [ ] 5.2 Implement configurable local reminder time, permission handling and workout navigation; verify denied permission leaves the app usable and tapping a permitted reminder opens the applicable workout.
- [ ] 5.3 Reconcile reminders after every relevant plan/report/reschedule/goal change; verify obsolete reminders are cancelled and one current reminder remains per workout.
- [ ] 5.4 Handle reboot, restart, clock/timezone changes and delayed execution using Android-supported scheduling; verify with platform integration checks and ensure past reminders are not replayed in bulk.
- [ ] 5.5 Document exact/approximate timing and device limitations; verify the displayed reminder status reflects permission and scheduling conditions on the target device/emulator.

## 6. Backup, import and data controls

- [ ] 6.1 Disable automatic cloud backup and incompatible automatic device transfer; verify packaged manifest/rules exclude runner data and that the app makes no runtime uploads.
- [ ] 6.2 Implement explicit versioned manual export; verify exported synthetic state includes precise distances, history, missing values, preferences, follow-ups and policy/source provenance.
- [ ] 6.3 Implement whole-file validation, replacement confirmation and atomic import; verify malformed/incompatible input leaves data and reminders unchanged and valid round trips preserve complete state.
- [ ] 6.4 Rebuild reminder intentions after valid import with recoverable reconciliation; verify stale alarm identifiers are discarded and no past-reminder flood occurs.
- [ ] 6.5 Implement confirmed delete-all and return to onboarding; verify local state and reminders are removed and the UI accurately distinguishes external exported copies.
- [ ] 6.6 Document backup compatibility, replacement semantics and recovery; verify the documented steps work using synthetic backups.

## 7. End-to-end verification and private APK readiness

- [ ] 7.1 Exercise the full synthetic runner journey from goal setup through generated block, reports, adaptation, rescheduling, achievement and backup; verify the integrated behaviour matches all five capability specifications.
- [ ] 7.2 Verify offline restart, interrupted/retried operations and catch-up reviews across workflows; confirm no duplicate records, compounded load changes or obsolete reminders.
- [ ] 7.3 Verify the APK installs and supports the agreed flows on the selected Android API levels and test phone when available; record actual device/version evidence without committing personal data.
- [ ] 7.4 Prepare private APK build/signing instructions with stable application identity; verify reproducible build steps and keep signing credentials outside Git. Actual delivery/release is a separate explicit action.
- [ ] 7.5 Update README, verification evidence and GitHub issue state to reflect what actually works; verify no unchecked task is reported as implemented and run OpenSpec strict validation before handoff.

## Workflow follow-up

- Review the implemented result and verification evidence before archiving this change.
- Archive only after tracked implementation work is complete, allowing capability deltas to become main specifications.
- Keep future changes, decisions and verification evidence committed to the public repository; keep actual runner data and signing material private.
