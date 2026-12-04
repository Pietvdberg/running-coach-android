# Personal Running Coach — Android v1 Specification

Status: Confirmed product scope, provisional training rules, primary test boundary, and agent setup. The active OpenSpec change contains implementation contracts and verified task progress; this document preserves the specification baseline.

Date: 3 December 2026.

## Problem Statement

The runner wants help working toward a concrete running goal without having to assemble and continually revise a training schedule himself. The initial runner is the app owner's brother, whose goal is to complete 10 km in 45 minutes and who has no known deadline.

A fixed plan cannot account for his available days, session time limits, actual performance, perceived effort, missed sessions, or recurring discomfort. He needs understandable daily instructions, a simple way to report what happened, and adjustments that respect those constraints. His training data must remain on his phone, without requiring an account or a server.

## Solution

Create an offline Android app, distributed privately as an APK, that builds an initial plan from Zoned training material and adapts future workouts using explicit, explainable rules. Support goals at 5 km, 10 km, and the half marathon (21.0975 km), each with a target finishing time and an optional deadline.

Onboarding collects available training days, maximum session durations, preferred long-run day, current weekly running volume, and optional performances at 1 km, 5 km, and 10 km. If no performance is known, begin with a walk/run beginner pathway. Show a provisional training-block completion window, expressly separate from a prediction that the runner will achieve the goal by that date.

Each training day has a workout and a local notification at the runner's chosen time. The runner can mark a workout completed with or without measurements, record whole-session distance, elapsed duration and RPE, and report discomfort or an unfinished session. Review feedback after each report and review increases on Monday after the preceding Sunday. Preserve history and explain every future-plan adjustment.

The default view shows today in detail. A persistent preference also allows week detail or all known workouts in detail. In day and week modes, show the next two weeks' training days without revealing their workout details. Data stays on the device, with manual backup export/import and a delete-all function. Automatic cloud backup is disabled.

## User Stories

1. As a runner, I want to choose 5 km, 10 km, or a half marathon, so that my plan targets the event I want to run.
2. As a runner, I want to enter a target finishing time, so that my goal is measurable.
3. As a runner, I want to supply a deadline, so that the plan can consider an event date.
4. As a runner, I want to leave the deadline blank, so that I can train toward a goal without inventing a race date.
5. As a runner, I want to enter any combination of known 1 km, 5 km, and 10 km finishing times, so that the plan can use available evidence of my current performance.
6. As a runner, I want to omit all performance times, so that I can start without doing a preliminary time trial.
7. As a runner without a performance baseline, I want a beginner walk/run pathway, so that the app does not assume I can already complete a continuous 10 km run.
8. As a runner, I want to enter my current weekly running volume, so that the starting plan reflects my current training.
9. As a runner, I want to choose available training days, so that workouts fit my routine.
10. As a runner, I want to specify maximum session durations, so that a workout fits the time available that day.
11. As a runner, I want to choose a preferred long-run day, so that longer sessions fit my schedule.
12. As a runner, I want the app to explain conflicting constraints, so that I understand why a requested plan cannot fit.
13. As a runner, I want alternative schedules, goals, or timelines when constraints conflict, so that I have an actionable next step.
14. As a runner, I want a provisional block completion window, so that I know the current planning horizon.
15. As a runner, I want that window distinguished from a goal-achievement prediction, so that I understand its meaning.
16. As a runner, I want today's workout shown clearly, so that I know what to do next.
17. As a runner, I want workout instructions to include warm-up, main work, recoveries, and cooldown where applicable, so that I can follow the whole session.
18. As a runner, I want to see the expected overall-session RPE range, so that I understand the intended effort.
19. As a runner, I want to see an explanation of the 1–10 RPE scale, so that my reports are consistent.
20. As a runner, I want day detail as the default view, so that I can focus on the next session.
21. As a runner, I want to switch to week detail, so that I can inspect the immediate week.
22. As a runner, I want to show all known workouts in detail, so that I can inspect the full current plan.
23. As a runner, I want the next two weeks' training days visible in limited-detail modes, so that I can reserve time without viewing every workout.
24. As a runner, I want my display preference remembered, so that I do not have to set it repeatedly.
25. As a runner, I want a workout notification at my chosen local time on training days, so that I remember the run of the day.
26. As a runner, I want tapping the notification to open the relevant workout, so that I can read its instructions.
27. As a runner, I want reminders to reflect rescheduled or changed workouts, so that I do not receive obsolete instructions.
28. As a runner, I want to use the app when notification permission is denied, so that reminders are optional to using the plan.
29. As a runner, I want to mark a workout completed without measurements, so that recording participation is quick.
30. As a runner, I want to add distance, total elapsed duration, and overall RPE, so that the app can review my actual training.
31. As a runner, I want the form to explain that totals include warm-up, recoveries, and cooldown, so that my reports are comparable.
32. As a runner, I want interval structure assumed followed unless I report otherwise, so that I need not enter every repetition.
33. As a runner, I want to report a deviation from the prescribed workout, so that the app does not treat it as an equivalent session.
34. As a runner, I want missing measurements to remain unknown, so that the app does not invent performance or effort.
35. As a runner, I want to edit a report and have the feedback-entry time recorded, so that I can correct or complete my history.
36. As a runner, I want to flag discomfort and its affected area, so that recurrence can be recognised.
37. As a runner, I want to identify discomfort as new, recurring, or worsening, so that the follow-up reflects what happened.
38. As a runner, I want to flag an unfinished session and explain why, so that an interruption is distinguished from unexpected effort.
39. As a runner, I want a short follow-up for flagged reports, so that the app has context before changing future workouts.
40. As a runner, I want one isolated mild discomfort report handled differently from a recurring pattern, so that the response reflects my reports.
41. As a runner, I want sharp, worsening, or activity-limiting pain handled as an exception, so that it does not wait for a repeated pattern.
42. As a runner, I want feedback reviewed after each report, so that an immediate reduction can happen when the rules require it.
43. As a runner, I want increases reviewed weekly after Sunday, so that one unusually easy run does not immediately raise training.
44. As a runner, I want insufficient feedback to maintain my current training level, so that absent data does not justify an increase.
45. As a runner, I want the reason for each adjustment displayed, so that I can understand what the app changed.
46. As a runner, I want changes applied to actual upcoming workouts, so that the instructions match the revised training load.
47. As a runner, I want unreported workouts to remain unknown, so that they are not silently completed or skipped.
48. As a runner, I want to mark a workout skipped, so that my history reflects what happened.
49. As a runner, I want to request another training day, so that the plan can accommodate a changed schedule.
50. As a runner, I want conflicting moves rejected with alternatives, so that rescheduling respects training and availability constraints.
51. As a runner, I want skipped sessions to stay out of a catch-up backlog, so that later weeks are not overloaded.
52. As a runner, I want to edit my goal, so that the plan can reflect a new target while retaining my history.
53. As a runner, I want any measured run that meets my goal to be considered for achievement, so that a special benchmark label is unnecessary.
54. As a runner, I want to confirm achievement myself, so that a reported result does not silently finish my goal.
55. As a runner, I want a block-end reassessment based on actual reports, so that the next block reflects what I have done.
56. As a runner, I want plans, reports, and settings available offline, so that a connection is unnecessary.
57. As a runner, I want manual backup export and import, so that I can preserve data or move it to another phone.
58. As a runner, I want automatic cloud backup disabled, so that storage remains under my control.
59. As a runner, I want to delete all my data and pending reminders, so that I can start over or stop using the app.
60. As an app owner, I want a privately distributable APK, so that I can send the first version directly to my brother.
61. As a runner, I want the app to identify its training sources and explain that adaptation settings are provisional, so that I can assess the basis of its advice.

## Implementation Decisions

### Decision status and current workspace

- The product behaviours and numerical rules recorded below were confirmed during the interview. Do not reopen them as discovery questions during implementation.
- At initial drafting there was no application code, usable Git repository, configured issue tracker, domain glossary, ADR collection, or test suite. Project initialization now supplies GitHub tracking, OpenSpec, a glossary, and a workflow ADR. Android application code and its tests remain to be implemented.
- Architecture, storage technology, and defensive behaviours explicitly marked as proposals below are engineering recommendations, not previously approved product decisions.
- No account, external service, live plan API, or network connection is required at runtime. Bundle the chosen source material in the app rather than downloading a runner's plan.

### Domain vocabulary

| Term | Meaning |
|---|---|
| Goal | Target distance, target finishing duration, optional deadline, and runner-confirmed achievement state. |
| Training block | A finite provisional planning period. Its end date is not a prediction of achieving the goal. |
| Workout | A prescribed session, including its component blocks, expected overall RPE range, scheduled date, and current instruction revision. |
| Run report | Runner-entered actual session totals, effort, flags, and deviations. Measurements are optional. |
| Completion state | Explicitly completed, explicitly skipped, or unresolved/unknown. Passing the scheduled date does not resolve it. |
| Review | Evaluation of reports and constraints, producing explanations and any revisions to future workouts. |
| Discomfort flag | A report of an affected area and symptom course, with follow-up and resolution state. |
| Comparable report | A report with the required measurements, a known prescribed expected RPE range, and sufficiently equivalent workout intent and structure. An unexplained deviation is not automatically comparable. |

### Platform and application boundaries — proposed engineering choices

- Prefer a native Kotlin Android application, a straightforward declarative UI, and a local transactional database. Keep the specific UI and database libraries replaceable until project scaffolding.
- Place one application-facing workflow boundary around profile configuration, plan generation, report submission/editing, reviews, rescheduling, goal changes, achievement confirmation, backup, and deletion. The UI calls these workflows rather than directly editing plan records.
- Keep training rules, Zoned integration, persistence, clock, and reminder delivery behind this boundary. The primary behavioural tests exercise it with controlled time and captured reminder requests.
- Integrate a bounded, pinned version of Zoned's workout data and applicable plan-generation logic. A native implementation may require porting logic; do not assume its TypeScript generator executes directly in Android. Verify equivalent generation outcomes with representative source fixtures, then apply this app's agreed policy overrides.
- Do not embed the entire upstream app or its unrelated export dependencies merely to obtain the training catalogue.

### Onboarding and goal feasibility

- Offer exactly 5 km, 10 km, and half marathon. Store half marathon precisely as 21.0975 km; display 21.1 km where concise formatting is useful.
- Accept a positive target finishing duration with enough precision for minutes and seconds. Use kilometres and elapsed durations throughout.
- All three baseline performances are optional and independently enterable. Missing performance must not become zero or a level-based fictitious result.
- Capture current weekly volume, available weekdays, maximum duration for each available day, and preferred long-run day. If volume is unknown, record it as unknown rather than measured zero and use the beginner pathway.
- With no known performance, use Zoned's beginner-start walk/run pathway, not a 10 km template that already assumes continuous running ability.
- Determine training intensity from available current fitness, not merely from the desired finishing pace.
- Respect full-session time limits, including warm-up, recovery and cooldown. Never truncate those components silently to squeeze in demanding work.
- If a valid schedule or appropriate template cannot satisfy the constraints, explain the conflict and offer changes to days, session limits, goal, or timeline. A stretch goal is not automatically rejected.
- Do not present Zoned's feasibility heuristics as proof that a physiological goal is impossible. Distinguish a scheduling conflict, an unsupported plan configuration, and an uncertain performance goal.
- With or without a deadline, display the current block's provisional start/end window. Do not invent a race date or a personalised achievement forecast.

### Plan presentation and reminder behaviour

- Provide three persisted visibility modes: day detail (default), rolling week detail (today through today+6, clarified by the owner on 4 December 2026), and all known workouts in detail.
- In day/week modes, show training-day markers for the two calendar weeks following the current week, excluding dates already shown in detail. Markers reveal no workout details. Visibility preferences do not delete or alter workouts.
- Explain future changes alongside the affected workout or review. Retain the completed prescription and report history even when the goal changes.
- Schedule one local notification on each training day at the configured local time, containing the run of the day. Tapping opens the applicable workout.
- The notification should contain a concise current workout summary; lengthy repetitions remain readable in the app.
- Permission denial must not prevent plan use. Display reminder status and a route to the relevant Android settings.
- Reconcile pending reminders after report-driven changes, rescheduling, goal changes, import, reboot, clock/timezone changes, and app restart. Cancel obsolete reminders and avoid duplicates.
- Use Android-supported scheduling and disclose approximate timing if the applicable permission/device conditions do not allow exact delivery. Do not claim delivery while the device is powered off or the app is force-stopped.
- Proposed deterministic clock convention: weeks run Monday–Sunday in the device's current timezone. Monday's weekly review runs before that week's first reminder when execution is possible. If background execution was unavailable, catch up at the next opportunity. Process each completed week at most once per input revision; never apply cumulative increases for unattended weeks without new qualifying reports.

### Reporting, editing, and achievement

- A workout can be completed with no measurements. Keep completion distinct from the optional report fields.
- Distance and elapsed duration cover the entire session, including warm-up, recoveries and cooldown. Display this definition at entry. Do not substitute moving time.
- RPE is the runner's overall session effort on a clearly explained 1–10 scale, preferably entered shortly afterward. Describe 1 as very easy and 10 as maximal; preserve the same anchors across the app. Do not mix this with a 6–20 scale.
- Record occurrence date/time, original feedback-entry time, and edit time separately. An edit does not make an older workout a newly performed session.
- Assume planned interval structure was followed unless specified otherwise. This supports interpreting workout intent; it must never fabricate measured repetitions, split paces, distance, duration, or RPE.
- Capture deviations and unfinished-session reasons. Ask short contextual follow-ups for unexpected effort and flags; an interruption caused by lack of time is not automatically evidence of failed fitness.
- Capture affected area, new/recurring/worsening status, acute characteristics, and unresolved/resolved follow-up state for discomfort reports. Offer direct, confirmed resolution per report/affected area from its plan alert, preserving the original evidence and edits. A pain-resolution acknowledgement does not imply medical clearance.
- Proposed support for the agreed phrase "any reported run": allow a manual run report without a scheduled workout. It can supply measured achievement evidence, but lacks an expected workout RPE unless explicitly linked and therefore cannot be assumed comparable for adaptation.
- Require actual distance and total elapsed duration for achievement eligibility. A report covering at least the goal distance within the target elapsed duration may qualify; never extrapolate a shorter run, use inferred interval splits, or subtract recoveries to claim achievement.
- Offer achievement confirmation, then record the runner's acknowledgement. A completion-only report cannot qualify. If a qualifying report is later edited so it no longer meets the goal, show the discrepancy and request reconfirmation rather than silently maintaining an inconsistent claim.
- Editing goals or reports preserves prior records and explanations. Re-evaluate future training without rewriting workouts already performed.

### Provisional adaptation policy — confirmed starting rules

These are accepted configurable prototype settings, not validated coaching thresholds or a guarantee of safe or successful training. Store a policy version with each review so adjustments remain explainable.

| Trigger or condition | Required behaviour |
|---|---|
| No performance baseline | Start in the beginner walk/run pathway; do not train at the desired race pace by assumption. |
| Expected effort | Each prescribed workout has an explicit, reviewed overall-session RPE range. Compare the report with that workout's upper bound. Do not infer the intended whole-session RPE from an interval's peak intensity. |
| Completion without measurements | Count participation, leave absent measurements unknown, and do not infer pace or effort. |
| Eligibility for an increase | Require at least two reports in the reviewed week containing distance, duration and RPE; at least 80% of that week's scheduled workouts explicitly completed; and no unresolved pain flags. Relevant effort must be within or below expectations. |
| Weekly increase | Consider only at Monday's review. Cap aggregate planned duration growth at 5% relative to the preceding week's effective prescribed duration. Do not simultaneously increase prescribed pace or frequency. A cap is not a requirement to increase. |
| Insufficient evidence | Maintain the current training level and ask for feedback. Do not count unknown sessions as completed or create catch-up debt. |
| One unusually easy run | Record it, with no immediate increase. |
| Unexpected effort | Ask whether the cause was effort, conditions, illness, or a changed workout before treating it as comparable evidence. |
| One exceptionally hard qualifying report | RPE 9–10 and at least two points above the expected upper bound qualifies for an immediate response after contextual follow-up. Replace the next demanding workout with an easy session 20% shorter than the replaced workout. Preserve existing rest days. |
| Repeated unexpected effort | Two of the last three comparable reports exceed their individual expected upper RPE bounds by at least two points: reduce the coming week's duration by 10% instead of progressing. |
| One mild discomfort report | Ask location and course. While unresolved it blocks increases, but alone does not automatically reduce training. |
| Recurring discomfort | Two reports for the same affected area within 14 days count as a provisional pattern. Ask a follow-up and propose an easier week before continuing progression. This is a review proposal, not an unexplained automatic percentage reduction. |
| Acute exception | Sharp, worsening, or activity-limiting pain suspends automatic progression and demanding workouts pending follow-up, including after a single occurrence. Do not automatically resume them merely because the weekly boundary passes. |
| Conflicting actions | Pain restrictions take priority, then reductions, then maintenance, then increases. Never multiply or stack percentage reductions. An immediate change counts toward subsequent load calculations. |
| Changes | Revise actual future workout components and summaries, not only volume metadata. Preserve prior reports and history, and show a plain-language reason. |
| Constraints | Every revision must still fit available days, full-session time limits, and rest/intensity spacing. Offer alternatives if it cannot. |

Operational clarifications proposed to make those accepted rules deterministic:

- Calculate 80% using distinct workouts assigned to the reviewed week; a reschedule within the week is not a new workout. For a three-workout week, two completions do not reach 80%; all three do. Skipped and unknown workouts remain in the denominator. Preserve the review's schedule snapshot so later edits cannot silently rewrite its historical basis.
- Do not reduce the denominator by deleting missed workouts. If a planned session is withdrawn by an explicit plan adjustment before its scheduled occurrence, record that withdrawal and use the revised schedule.
- An increase also needs comparable effort evidence. Two complete but unexplained off-plan reports are not enough to claim planned training was well tolerated.
- Require three comparable reports before applying the "two of the last three" pattern; fewer reports do not establish that pattern. The single exceptionally hard-report rule remains available independently.
- Define an unresolved pain flag as one awaiting follow-up or runner acknowledgement. Do not clear it automatically due to elapsed time. Only follow-up can distinguish a mild issue that has resolved from an acute restriction still needing attention.
- Apply duration adjustments to future workouts using structurally valid components. If template rounding or a valid minimum session cannot fit the increase cap, maintain rather than exceed the cap. Never schedule a negative, empty, or structurally broken workout.
- Do not invent RPE bands where the selected source provides none. Supply and review explicit workout-type mappings as part of training-policy preparation; missing mappings disable effort-based increases for those workouts.
- Repeated weekly reviews or duplicate report submissions must not compound an already-applied percentage. Compute a revision from its recorded baseline and current evidence.
- At block end, reassess with actual reports. If evidence remains insufficient, explain that and offer continuation at the current level rather than implying achievement.

### Local persistence, backup, and source integration

- Persist the runner profile, availability, goal revisions, block and workout prescriptions, report revisions, discomfort follow-ups, reviews and their reasons, reminder preferences, display preference, and source/policy versions.
- Use stable identifiers, transactional writes, explicit units and timestamps, and a schema version. Store goal distances precisely and round only for display.
- No runtime cloud sync, telemetry, remote AI, or remote storage. Disable automatic cloud backup and exclude app data from platform automatic backup/transfer mechanisms that would contradict the manual-only policy.
- Export a versioned manual backup containing the data necessary to reconstruct history, settings and the active plan. The runner explicitly chooses the destination; any sharing or cloud destination is their manual action, not an app upload.
- Proposed import behaviour: validate the entire backup, show the runner that import replaces current data, require replacement confirmation, and apply it atomically. Invalid or incompatible files leave current data unchanged. Merging histories is out of scope.
- Imported reminders are reconstructed from plan/settings rather than restored as stale operating-system alarm identifiers. Avoid sending past reminders immediately in bulk.
- Delete all data only after clear confirmation, cancel pending reminders, and return to onboarding. Explain that exported files remain wherever the runner saved them; deletion cannot revoke those copies.
- Pin the exact Zoned revision and catalogue subset during implementation. Preserve required MIT notices for reused code and CC BY 4.0 attribution for workouts/plans, identify modifications, and exclude unrelated restricted dependencies.
- Upstream adaptation is a reference, not the app's complete policy: its weekly review and volume metadata changes do not fulfil the agreed immediate-response, pain, incomplete-feedback, or actual-workout revision requirements.

## Testing Decisions

### Confirmed primary seam

Use the application workflow boundary as the principal behavioural seam. Drive it with runner commands and controlled time; assert the visible plan, persisted history, explanations, export/import results, and requested reminder operations. Keep rule functions, database table layout, and widget internals private to the implementation.

Good tests express a runner-observable outcome, especially a decision boundary or regression risk. They must not reproduce the implementation's calculations wholesale, assert private call sequences, or snapshot the entire generated catalogue.

There is no codebase test prior art. A small number of Android integration checks supplement this primary seam where the OS is the behaviour under test: notification permission/delivery, restart/reboot reconciliation, persistence, backup exclusion, notification navigation, and APK installation. These checks do not justify separate duplicate suites for every UI component and rule helper.

### Acceptance scenarios

| Scenario | Expected externally observable result |
|---|---|
| Goal entry | Exactly 5 km, 10 km and half marathon are available; half marathon retains full precision internally. |
| No baseline and no deadline | A valid beginner block appears without a fictional race date or achievement prediction. |
| Known performance and ambitious target | Training paces reflect current performance; the target finishing pace is not imposed on all workouts. |
| Impossible availability | No overlong or unavailable-day workout is silently produced; alternatives are explained. |
| Completion only | History shows completed and absent measurements remain absent; no invented performance or effort appears. |
| One detailed report in a completed week | The minimum evidence gate prevents an increase. |
| Two of three workouts completed | The 80% completion gate prevents an increase. |
| Eligible weekly increase | Monday may revise actual future duration within 5%, preserving pace/frequency and constraints. |
| Isolated easy report | No immediate increase occurs. |
| Expected hard workout | RPE at the workout's expected upper bound alone does not trigger an unexpected-effort reduction. |
| Exceptionally hard easy workout | Following contextual confirmation, the next demanding session becomes an easy session 20% shorter; rest days remain. |
| Repeated unexpected effort | Two qualifying reports among the last three comparable reports produce the 10% next-week reduction without stacking another percentage. |
| Changed interval structure | An unexplained deviation is not treated as equivalent effort evidence or a measured split result. |
| Isolated mild discomfort | Follow-up is requested and increases are blocked while unresolved; no automatic reduction occurs solely because of the one mild report. |
| Same-area recurrence | Two distinct reports in the 14-day window prompt the recurring-discomfort review. Reports outside the window or in unrelated areas do not satisfy that pattern. |
| Acute flag | One sharp/worsening/activity-limiting report suspends demanding workouts and progression without waiting for recurrence. |
| Unreported past workout | It remains unknown after its date and after a weekly review. |
| Skip and reschedule | Skipping creates no backlog; moving a workout checks constraints, preserves identity, and updates reminders. |
| Visibility modes | Day detail is the initial default; switching persists; limited-detail views show only training days for the next two weeks. |
| Achievement | Actual qualifying distance and elapsed duration offer confirmation; prescription-only, completion-only, shorter-run extrapolation and inferred interval pace do not. |
| Goal/report edit | Past records remain available and only future prescriptions are revised; unsupported achievement claims are surfaced. |
| Repeated review or duplicate report | No duplicate workout, reminder, or cumulative percentage change appears. |
| Missed Monday execution | One catch-up review runs at the next opportunity without inventing accumulated progression. |
| Block completion | The app distinguishes block end from goal achievement and bases reassessment on available actual reports. |
| Restart, reboot and timezone change | Local state persists and only current upcoming reminders are scheduled. |
| Notification permission denied | Workouts remain usable and reminder status is clear. |
| Backup round trip | Export/import preserves goals, full-precision distances, history, pending follow-ups, preferences and policy/source provenance. |
| Invalid backup | Import reports the issue and leaves current data and reminders intact. |
| Delete all | Local records and pending reminders disappear; onboarding returns; no claim is made that external backup copies were deleted. |
| Offline installation and use | A privately installed APK supports onboarding, planning, reports, review and backup without a backend. |

### Worked examples for policy review

1. **Insufficient evidence:** All three scheduled workouts are marked completed, but only one has distance, elapsed duration and RPE. The week remains recorded as completed; Monday maintains the training level and asks for feedback.
2. **Completion gate:** Two of three scheduled workouts are completed with full reports. This is about 66.7%, below 80%; the app does not increase duration.
3. **Expected difficulty:** An interval session has an overall expected RPE range of 6–8, and receives 8. This does not meet the unexpected-effort trigger. The app does not invent faster interval paces from total session time.
4. **Immediate reduction:** An easy session expects 3–4 but receives 9. After follow-up confirms a qualifying unexpectedly hard effort, a forthcoming 40-minute demanding session becomes a 32-minute easy session, provided constraints permit. Rest days stay in place.
5. **Repeated difficulty:** Three comparable workouts each have an upper expected RPE bound of 4; reports are 6, 4 and 7. Two exceed their bounds by at least two points. If the otherwise maintained next week totals 120 minutes, its reduction target is 108 minutes, without an additional stacked reduction. Its actual workout instructions must reflect the change.
6. **Eligible increase:** A 120-minute week meets the report, completion, effort and flag gates. A progression can total at most 126 minutes. The rule does not independently justify faster prescribed pace or another training day.
7. **Discomfort pattern:** Mild left-knee discomfort is reported twice within ten days. The app asks the recurring-issue follow-up and proposes an easier week. One shoulder report and one knee report do not constitute the same-area pattern.
8. **Goal confirmation:** A manual report of 10 km in 44 minutes 50 seconds is eligible for the runner to confirm a 10 km/45-minute goal. A completed prescribed 10 km workout with no actual time is not eligible.

## Out of Scope

- AI-generated workouts, AI explanations, or remote model calls.
- Email and SMS reminders, messaging providers, and a backend.
- Accounts, cloud sync, automatic cloud backup, and public multi-user operations.
- GPS recording, live pace, timers, wearable integration, automatic activity imports, and inferred interval split measurements.
- Arbitrary target distances outside 5 km, 10 km, and half marathon.
- A guaranteed achievement date, a validated physiological feasibility classifier, or claims that provisional adaptation settings are clinically validated.
- Injury diagnosis, treatment recommendations, or medical clearance.
- Public Play Store distribution, subscriptions, payments, analytics, social features, or coach messaging.
- Backup history merging and revoking exported backup copies.
- Automatic make-up sessions or a debt queue for skipped/unknown workouts.

## Further Notes

### Sources and provenance

- [Zoned repository and licensing](https://github.com/alarboulletmarin/zoned#license): reusable source code and workout/plan data, with separate code/data licensing requirements. Its science references do not validate this app's additional adaptation policy.
- [Zoned plan generator](https://github.com/alarboulletmarin/zoned/tree/develop/src/lib/planGenerator): source for initial generation and integration assessment.
- [Zoned adaptation implementation](https://github.com/alarboulletmarin/zoned/blob/develop/src/lib/planGenerator/adapt.ts): upstream weekly adaptation reference; not a substitute for this specification's policy.
- [Android alarm scheduling](https://developer.android.com/develop/background-work/services/alarms): platform delivery and permission constraints to verify against the chosen Android target.

The links above identify research sources, not a pinned dependency version. Record the selected commit and notices during implementation before importing material. Do not assume upstream changes automatically become approved policy changes.

### Review and publication state

- The interview confirmed v1 scope and the provisional numerical rules. Q39 confirmed the exact half-marathon distance; Q40 accepted the rules; Q41 established a block window rather than an achievement prediction; Q42 confirmed the shared product understanding.
- The owner subsequently confirmed the workflow-level test boundary and agent setup, and requested OpenSpec with a public GitHub repository.
- GitHub Issues in `Pietvdberg/running-coach-android` replaces the initially proposed local Markdown issue queue. Use the default triage vocabulary; publish the specification issue as `ready-for-agent`.
- This document preserves the complete planning specification and labels engineering proposals separately from confirmed product decisions. OpenSpec change specifications formalize the behaviour for implementation; completed changes become main specifications through archiving.
- At specification publication, Android implementation had not started. Current implementation progress is recorded in the active OpenSpec tasks and verification evidence.
