# Zoned Integration

## Pinned foundation

Source: [Zoned](https://github.com/alarboulletmarin/zoned), revision `498938d4c01ecf8af487436761bfaed7edfe4371`.

The bundled source subset contains the original structured templates `REC-001`, `REC-002`, `END-013`, `LR-014`, `LR-013`, `FAR-010` and `TMP-002`. These provide walk/run, recovery, endurance, longer-run, fartlek and tempo material for the supported goal pathways. The original template objects are retained unchanged; runtime prescriptions will identify adaptations separately.

Workout/plan data is [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/), credited **Zoned (https://zoned.run)**. Reused/ported code is MIT, copyright (c) 2026 alarboulletmarin. Both attribution and the full MIT notice are bundled with the training resources. These licenses are specific to upstream material and do not assign a license to all original project code.

## Conformance evidence

The pace reference fixture was produced by executing the pinned source's race-performance and pace-engine modules, transpiled with the official TypeScript 5.9.2 compiler. Input: 5 km in 25 minutes, endurance index 6.5 (source intermediate setting). Source output: VMA 13.082480675539028 km/h; easy pace range 6.03–7.06 min/km. The committed fixture preserves all five source intensity ranges.

Native generation must use current-fitness evidence and source-derived recipes without presenting target pace as current fitness. Constraint handling, missing-feedback gates and this app's provisional adaptation policy intentionally override source defaults. Do not copy upstream weekly metadata-only adjustments as a substitute for revising prescribed workouts.

## Implementation state

Source data and notices are pinned and verified in the APK. The native pace-model query matches the committed fixture across all five source intensity ranges. It uses the longest supplied baseline and the source's default endurance index when no separate difficulty is supplied; without a baseline it returns no invented current-fitness estimate. Native initial block generation is implemented; report-driven adaptation remains a separate increment.

## Native planning decisions

The adaptation is deliberately bounded, rather than a port of every upstream generator option. It selects three spaced days (at least one rest day between sessions, including across week boundaries) containing the preferred long-run day. Each needs at least 25 full-session minutes. Conflicts explain changes to days/time instead of exceeding availability.

Without a baseline, with unknown current weekly volume, or with a known weekly duration budget below 75 minutes, the initial block uses REC-002 walk/run: five minutes walking, four 3-minute jog / 2-minute walk cycles, five minutes walking. A 25-minute limit permits three cycles. Unknown performance never creates a pace estimate. The default introductory block is eight weeks.

With current performance, the initial week selects END-013 easy, FAR-010 fartlek and LR-014 longer running (LR-013 for half marathon). Default block windows are 10/12/14 weeks for 5 km/10 km/half marathon. A supplied deadline can shorten the window to complete weeks, with a four-week minimum. Every future week initially repeats this level; progression requires the app's separate feedback policy. Templates are fitted downward to daily limits while retaining warm-up/cooldown and explicit recovery components. Reported weekly volume supplies a ceiling, not an instruction to immediately increase volume. The longest supplied baseline and default endurance index 6.5 determine pace.

The source's 1.15 goal-demand ratio triggers a non-blocking large-gap warning offering a slower target or longer timeline. It does not declare physiological impossibility. Half-marathon calculation uses exactly 21.0975 km (source display helper uses 21.1). Source volume multipliers and automatic ramping are not imported, because increases must satisfy this app's feedback rules.

Workflow fixtures verify source REC-002 components, the 35-minute END-013 structure, all five source pace ranges, flexible windows, fitting availability and transactional conflict rejection. Android tests verify Day/All visibility independently of the real runner database. These fixtures establish the selected recipe/pace boundary, not parity with the complete upstream generator.

When a changed availability would invalidate today's existing unperformed session, the preference edit is rejected with a conflict explanation. Today's prescription is preserved until that conflict is addressed; later days are regenerated transactionally only after validation.
