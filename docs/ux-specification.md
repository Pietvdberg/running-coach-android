# Running Coach UI/UX Redesign Specification

Status: reviewable specification, not implemented. Synthesized from UX interview answers A1–A28. This is the contract for the proposed redesign; existing coaching policy remains authoritative. Two material interpretations are called out in Further Notes before implementation.

## Problem Statement

The runner needs to understand the prescribed workout immediately and record a run quickly. The prototype mixes navigation, configuration, review explanations and workout content, uses long forms, and makes some follow-up actions difficult to discover. It also lacks the requested performance dashboard, paired light/dark themes and reliable draft/automatic-save experience.

## Solution

Provide a workout-first Training home and hamburger navigation to other destinations. Put the Today/Next 7 days/All view preference in Settings. Present clear workout summaries and complete instructions with an accessible Log run action, a short reporting screen, explicit saved/draft feedback and actionable discomfort follow-ups. Add a Dashboard for target pace, recorded completed distance and a cross-run distance/pace/RPE chart. Use the owner's blue light-theme and orange/slate dark-theme references with contrast-checked text.

## User Stories

1. As a runner, I want to land on Training, so that I can understand what I should do next.
2. As a runner, I want today's run to be easy to locate, so that earlier reports and settings do not obscure my immediate task.
3. As a runner, I want a clear run type, total planned time and intended overall effort, so that I can assess the session quickly.
4. As a runner, I want the complete warm-up, main work, recovery and cooldown sequence visible, so that I can follow the workout without searching.
5. As a runner, I want Log run accessible while scrolling, so that entering feedback does not require returning to the top.
6. As a runner, I want Day/Next 7 days/All selected in Settings, so that the main window stays focused.
7. As a runner, I want that view preference retained, so that the app opens in my chosen range.
8. As a runner, I want Next 7 days to include today through today+6, so that it does not depend on calendar-week boundaries.
9. As a runner, I want a rest-day state and the next training date, so that an empty day is understandable.
10. As a runner, I want to log an unscheduled run from a rest day, so that actual training is still recorded.
11. As a runner, I want a completed state with Edit log, so that I know my report was saved and can correct it.
12. As a runner, I want an explicitly saved backdated run to retain its actual date, so that today's prescription is not falsely marked completed.
13. As a runner, I want hamburger navigation between screens, so that the app uses my preferred navigation arrangement.
14. As a runner, I want clear screen titles and Back actions on nested flows, so that I know where I am and can return predictably.
15. As a runner, I want goal and training preferences grouped coherently, so that occasional configuration does not crowd daily actions.
16. As a runner, I want notification navigation to open the applicable current workout, so that a reminder remains useful after plan changes.
17. As a runner, I want the real runner environment identified when opening a real reminder, so that test data cannot be confused with real training.
18. As a new runner, I want Goal, Starting level, Days and limits, and Plan preview as focused setup steps, so that setup is manageable.
19. As a runner, I want optional baseline measurements clearly identified, so that I can start without invented performance data.
20. As a runner, I want unknown performance or weekly volume to explain beginner planning, so that the initial block is understandable.
21. As a runner, I want a preview of the provisional training block before creation, so that I can review its fit with my availability.
22. As a runner, I want the block window distinguished from goal achievement, so that the interface makes no unsupported prediction.
23. As a runner, I want one short run-logging screen, so that I can enter feedback immediately afterward.
24. As a runner, I want distance, whole-session elapsed time and overall RPE clearly distinguished, so that I enter actual measurements consistently.
25. As a runner, I want positive actual distance required for automatic completion, so that opening an untouched form cannot complete a workout.
26. As a runner, I want elapsed time and RPE to remain optional, so that missing measurements remain unknown.
27. As a runner, I want a 1–10 RPE slider with no inferred rating, so that it records only the effort I choose.
28. As a runner, I want a concise, consistent RPE explanation and a way to clear the rating, so that I can interpret and revise it.
29. As a runner, I want discomfort and unfinished-session controls visible, so that fast reporting does not hide important context.
30. As a runner, I want additional context revealed when relevant, so that uncommon fields do not dominate the short form.
31. As a runner, I want valid entered values saved when I intentionally leave, so that I do not lose a finished log.
32. As a runner, I want incomplete or invalid entries retained as drafts, so that I can finish them later without false completion.
33. As a runner, I want a clear distinction between Draft saved and Run saved, so that I know whether training history changed.
34. As a runner, I want an explicit discard action, so that I can abandon an entry without triggering automatic completion.
35. As a runner, I want interruptions to preserve a draft, so that calls, locks and backgrounding do not lose input.
36. As a runner, I want resumed and retried saves to produce one report, so that duplicate completion or progression is prevented.
37. As a runner, I want corrections to retain report history, so that my original entry and prescribed workout remain reviewable.
38. As a runner, I want unresolved discomfort near the workout with Review/Resolve, so that I can find and act on it.
39. As a runner, I want suspended training clearly identified, so that unavailable instructions cannot be mistaken for an active prescription.
40. As a runner, I want a check-in after saving a new run while earlier discomfort remains unresolved, so that I can update its current status.
41. As a runner, I want Still present to keep earlier flags open without fabricating a new run's pain report, so that recurrence reflects actual evidence.
42. As a runner, I want to explicitly report discomfort that affected the new run, so that it can count as new evidence under existing rules.
43. As a runner, I want same-area flags grouped with their linked reports, so that repeated mentions can be reviewed together.
44. As a runner, I want grouped resolution to require confirmation of the affected records, so that other areas or new flags are not silently cleared.
45. As a runner, I want Later on the check-in, so that the run remains saved and I can revisit unresolved follow-up.
46. As a runner, I want check-ins deduplicated after edits, imports and retries, so that the app does not repeatedly interrupt me for the same save.
47. As a runner, I want a Dashboard destination, so that performance information is available without dominating Training.
48. As a runner, I want the current goal's target pace, so that I can see the desired finishing pace distinctly from actual or prescribed pace.
49. As a runner, I want completed distance for the last 7 days by default and 7/30/90-day choices, so that I can inspect recent training volume.
50. As a runner, I want missing-distance completions explained, so that recorded kilometres are not presented as a complete measurement when data is missing.
51. As a runner, I want a cross-run chart with actual distance on X and whole-session average elapsed pace on Y, so that I can compare recorded runs.
52. As a runner, I want RPE shown by labelled colour/markers, so that effort provides context for those comparisons.
53. As a runner, I want a distinct No RPE recorded state, so that missing effort is not represented as zero.
54. As a runner, I want pace points retained when only RPE is missing, so that useful measured distance/time remain visible.
55. As a runner, I want reports without calculable pace counted separately, so that omitted chart points are understandable.
56. As a runner, I want all run types shown by default with type filtering, so that I can inspect fartlek, fast, long and other sessions.
57. As a runner, I want a point's date, type and values available on selection, so that I understand what it represents.
58. As a runner, I want chart comparisons to use recorded facts rather than invented splits, so that the dashboard is trustworthy.
59. As a runner, I want the supplied light blue/strong blue and dark orange/slate palettes, so that the app has the requested visual identity.
60. As a runner, I want system-based light/dark mode with a Settings override, so that the app follows my preference.
61. As a runner, I want contrasting text, scalable type, usable targets and screen-reader labels, so that the app remains readable and operable.
62. As a runner, I want errors, missing data and empty states to explain recovery, so that I can continue without guessing.
63. As a runner, I want existing goals, plans, records and preferences retained after updating, so that the redesign does not reset my history.
64. As a runner, I want drafts and follow-up state included in deliberate backup/recovery, so that new workflows preserve phone-only data control.
65. As the owner, I want the redesigned flows usable in the isolated Test/Admin environment, so that I can test without changing real runner data.

## Implementation Decisions

### Scope and navigation

- Retain the native Android stack, the existing application workflow boundary and phone-only architecture. Training generation, adjustment thresholds, achievement evidence and calendar-week policy review are unchanged.
- Training is the home destination. Dashboard is separate. Screen navigation uses a hamburger menu; there is no bottom tab bar. Display-range controls are in Settings, not on Training.
- Proposed menu labels are Training, Dashboard, Run history, Goal & training, and Settings. These labels are synthesis defaults rather than additional interview answers. Nested edit/setup/log flows use a visible Back action and normal system Back behavior.
- Settings groups display/theme, reminders, data controls and Test/Admin. Goal & training exposes goal, starting level and availability. Existing backup replacement, delete confirmations, notification status and constraint explanations remain reachable.
- Retain the existing view default of Today. Next 7 days is today through today+6 inclusive; All exposes known training. Keep existing limited-future marker rules and focus today's run after saving without changing the saved range preference.
- On rest days, show the next scheduled date if one exists and an unscheduled-log action. When a block has ended, show its reassessment/continuation state rather than falsely promising a next session.

### Training and setup presentation

- Show run type, total planned duration and expected overall effort before the full prescribed sequence. Keep Log run accessible while scrolling. Completed runs offer Edit log; unscheduled additional runs remain possible.
- Follow-up banners are compact and actionable near the workout. Suspended demanding workouts show their suspended state rather than active instructions. Full explanations and linked records open on demand.
- Setup uses Goal → Starting level → Days and limits → Plan preview. Existing input validation, optional baselines, unknown-volume beginner selection, availability limits and plan-conflict explanations remain authoritative.
- A preview is not a committed plan or a goal-achievement forecast. Back/editing a preview must not create duplicate blocks.

### Reporting, drafts and automatic save

- Log actual distance, whole-session elapsed time and overall RPE on one short screen. Never prefill actual measurements from the prescribed workout. Preset occurrence metadata stays editable.
- Use a discrete 1–10 slider with an explicit unrated state. An untouched or cleared slider stores unknown, not a middle or zero value. Explain the existing scale consistently and provide accessible adjustment semantics.
- Distance is required for automatic completion. All other supplied values must also be valid; an invalid optional field is retained in a draft rather than dropped. Duration and RPE are not made mandatory.
- Proposed interpretation: an explicit Save completed run retains the prior ability to complete with unknown measurements. Whether the owner's new distance requirement also applies to that explicit action needs confirmation; preserve legacy unknown values regardless.
- Leaving through intentional Back/screen navigation commits an eligible new log once. Otherwise retain a local draft and clearly say Draft saved. Do not commit merely because the final field became valid.
- Proposed interruption default: backgrounding, a call, screen lock, rotation or process restoration preserves a draft rather than making a new completion. This requires confirmation of the intended meaning of leaving the screen.
- Drafts preserve raw partially valid input and stable identities. They are separate from completed reports and cannot influence adherence, progression, achievement or dashboard totals. Only changes require a draft; opening/closing an unchanged report creates no revision.
- Resume a matching draft when logging that session again. Manual-run drafts remain distinct from scheduled reports. Existing completed reports stay committed while edits are drafted separately; valid edits retain normal history.
- Explicit Discard bypasses automatic completion. Do not auto-commit on deletion, backup replacement or environment switching. Clear or retain drafts only under the relevant confirmed data action.
- Explicit save and ordinary Back completion return focus to today's Training state with confirmation and Edit log. Proposed navigation default: a save caused by choosing a different destination honors that requested destination after any check-in, rather than silently discarding the navigation intent.
- Persistence failure cannot show success or discard the form. Keep entered values available, explain the failure and offer recovery. Repeated lifecycle/save events must not duplicate reports, history, progression or prompts.

### Discomfort check-ins and grouped resolution

- After first committing a new run, check prior unresolved areas not already addressed in that report. Saving edits, restoring/importing records and retrying an already committed save do not create another check-in.
- Save the report before the popup. Offer Still present, Resolved and Later. Later leaves flags active and makes the episode revisitable from the banner. Resume an interrupted pending episode without treating it as new evidence.
- Still present is a status acknowledgement about existing flags. Only an explicit statement that discomfort affected the newly reported run may add that run's area/course/acute-context evidence. Do not copy previous pain into every new run automatically.
- Group same-area records without merging different sides/areas. Show the linked reports and explicitly confirm the selected target set before resolving the group. Retain original evidence and append revisions; never resolve new or unrelated flags that were absent from the confirmation.
- Apply grouped changes coherently and reevaluate the existing policy once. Repeating the same resolution has no duplicate effects. This acknowledgement does not imply medical clearance or force an increase.
- Preserve enough check-in identity/status to avoid repeated popup generation and to recover after interruption. Imported records must not produce a backlog of new-run prompts.

### Dashboard calculations and chart

- Target pace is current goal finishing duration divided by exact goal distance. It is not prescribed training pace or predicted current performance.
- Dashboard periods are the last 7 local dates including today by default, with 30/90-date alternatives. Aggregate by actual run occurrence date rather than entry/edit time.
- Completed distance sums recorded actual whole-session kilometres from completed reports in range. Explain missing-distance completions; never substitute prescribed distance or zero measurements.
- The chart compares runs, not within-run samples. X is actual whole-session distance; Y is total actual elapsed duration divided by that distance in min/km. State that warm-up, recoveries and cooldown are included.
- RPE colour/markers carry the selected effort value. A known distance/time point without RPE stays visible with a distinct neutral No RPE recorded label. Colour is supplemented by text/shape/accessibility descriptions.
- Missing actual distance or elapsed time means pace cannot be plotted. Keep an omitted-data count and a path to add/edit measurements. With no eligible data, show a truthful explanatory empty state rather than synthetic performance.
- Default to All run types and permit filtering. Proposed vocabulary: Walk/run, Easy, Fartlek, Fast, Long, and Unclassified. Fast means declared non-fartlek faster-session intent, such as tempo/intervals, not an actual-speed threshold.
- Linked reports derive display type from their preserved prescription/source. Proposed manual-run extension: an optional declared type, initially Unclassified. Declaring a type does not invent an expected RPE or establish policy comparability. Missing legacy classifications remain identifiable.
- Selecting a point reveals date, type, distance, elapsed time, pace and RPE/unknown state and permits opening the report. Comparisons are descriptive and make no unsupported fitness, achievement or arrival-date inference.

### Theme and accessibility

- Follow system light/dark mode with an explicit override. Use the supplied pale/strong-blue light palette and orange/slate dark palette. Candidate flat pairs are recorded separately and may be adjusted for actual component-state contrast.
- Use dark ink on pale blue and near-white text on strong blue, orange and slate as calculated. Use distinct neutral labels for No RPE recorded in both themes.
- Verify normal-text contrast at least 4.5:1, readable scaling, focus/pressed/disabled states and chart marker distinguishability. Pair action/error/follow-up meaning with words/icons rather than colour alone.
- Support at least 48dp interactive targets, logical focus order and meaningful screen-reader labels, including slider adjustment and chart alternatives. Respect reduced motion; animation must communicate state rather than delay access.

### Persistence and compatibility

- Keep actual runner facts, completed prescriptions, policy versions and history intact. Introduce draft/check-in/classification data with compatible defaults or verified migrations. No uninstall/reset is a migration strategy.
- Include new persistent user data in versioned manual backup and validate before atomic replacement. Old supported backups retain their unknown measurements and missing new fields. No automatic external transfer is introduced.
- Keep real and Test/Admin data, drafts, navigation state and follow-ups isolated. Test mode sends no real reminders. Real reminder navigation selects the real environment and opens the correct current workout.

## Testing Decisions

- Reuse the previously confirmed primary seam: runner-observable workflows through the application boundary with controlled clock, disposable persistence and captured reminder intentions. Supplement it with Android Compose/platform tests for actual interaction, lifecycle, persistence, permission/navigation and data controls. No extra mock-heavy internal seams are proposed.
- A good test proves saved/draft/completion states, retained facts, visible current instructions, policy effects, chart values or recovery from a concrete user action. Avoid tests that only mirror implementation methods or static layout snapshots.
- Prior art includes current goal/setup persistence, report/edit history, adaptation/retry, rescheduling, notification navigation, backup round trip, sandbox isolation and the recent rolling-week/direct-resolution regressions.
- Workflow coverage: distance-only automatic completion; missing/invalid input draft; untouched form; explicit optional completion under the confirmed distance rule; discard; interruption; stable retry; existing-report edits; grouped resolution with exact target membership; check-in status versus explicit new-run evidence; migration and backup of new data.
- Preserve the existing progression/recurrence/achievement regressions. Drafts and status-only check-ins must not count as run evidence or change historical completion denominators.
- Calculation coverage: exact half-marathon target pace; inclusive 7/30/90-date boundaries across timezone/year changes; actual-only distance; missing values; corrected reports; type filters; pace denominators and no-RPE points.
- Android coverage: stepped setup/back/preview, hamburger destinations, Settings-only view selector, Training summary/full instructions, accessible Log run, rest-day logging, slider unrated/clear/adjustment, draft restoration, intentional-exit versus background save, post-run popup and Later, grouped confirmation, chart point details, large text and both themes.
- Verify contrast using actual foreground/background pairs and meaningful component states. Check screen-reader semantics and targets; use visual inspection as a supplement to interaction and calculation tests.
- Use synthetic data only. Install in Waydroid with the same application identity/signing key, preserve real runner records and restore any changed device permission. Record tested Android API/runtime limitations accurately.
- Proposed usability checks for review: understand today's workout without opening the menu; record a distance-only run without a long form; find Dashboard and an old report; resolve a specified area without clearing another; distinguish draft, saved, unrated and missing chart data without explanation.

## Out of Scope

- Changes to coaching thresholds, progression rules, current-fitness calculations, achievement requirements or weekly-review timing.
- GPS/live tracking, per-kilometre pace/RPE samples, wearables, automatic activity import, AI and goal-achievement predictions.
- Grafana integration, hosting, accounts, telemetry, backend data transfer, email/SMS or cloud backup. Grafana remains a separately scoped future idea.
- Replacing real runner records with demo data, changing signing identity, public APK release or erasing legacy unknown measurements.
- Implementing the unrelated nonblocking validation-refactor finding from the earlier review.

## Further Notes

Implementation is tracked by [GitHub issue #5](https://github.com/Pietvdberg/running-coach-android/issues/5) and the OpenSpec change `redesign-runner-ui-ux`.

### Decisions that still require confirmation

1. **Distance scope:** the owner selected distance as required in the auto-save discussion. This spec proposes applying that requirement to automatic completion while retaining explicit completion-only reports. Requiring distance for every new explicit completion would change the earlier optional-measurement contract.
2. **Interruption scope:** the owner selected saving when leaving the screen. This spec proposes treating intentional Back/navigation as a completion trigger and retaining a draft on calls/background/lock/restoration. Completing on every background event would be a different behavior.

The proposed menu labels, Fast classification, optional manual type and navigation-after-auto-save behavior are synthesis defaults, not separately accepted interview answers. They are explicit here for review rather than silently treated as settled decisions.

### Provenance

Confirmed choices come from A1–A28 in the UX interview record. The palette study uses approximate samples of the supplied images, not standardized pigment values. Discomfort check-in evidence is governed by ADR 0002. The original product specification and completed OpenSpec changes remain the behavioral baseline where this specification does not explicitly change presentation or reporting flow.

Reference inspiration: [Third Rock Techkno mobile UI/UX practices](https://www.thirdrocktechkno.com/blog/mobile-app-ui-ux-design-best-practices/). Accessibility references: [W3C contrast minimum](https://www.w3.org/WAI/WCAG22/Understanding/contrast-minimum.html) and [Android app accessibility](https://developer.android.com/guide/topics/ui/accessibility/apps).
