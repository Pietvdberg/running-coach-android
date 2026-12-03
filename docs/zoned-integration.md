# Zoned Integration

## Pinned foundation

Source: [Zoned](https://github.com/alarboulletmarin/zoned), revision `498938d4c01ecf8af487436761bfaed7edfe4371`.

The bundled source subset contains the original structured templates `REC-001`, `REC-002`, `END-013`, `LR-014`, `LR-013`, `FAR-010` and `TMP-002`. These provide walk/run, recovery, endurance, longer-run, fartlek and tempo material for the supported goal pathways. The original template objects are retained unchanged; runtime prescriptions will identify adaptations separately.

Workout/plan data is [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/), credited **Zoned (https://zoned.run)**. Reused/ported code is MIT, copyright (c) 2026 alarboulletmarin. Both attribution and the full MIT notice are bundled with the training resources. These licenses are specific to upstream material and do not assign a license to all original project code.

## Conformance evidence

The pace reference fixture was produced by executing the pinned source's race-performance and pace-engine modules, transpiled with the official TypeScript 5.9.2 compiler. Input: 5 km in 25 minutes, endurance index 6.5 (source intermediate setting). Source output: VMA 13.082480675539028 km/h; easy pace range 6.03–7.06 min/km. The committed fixture preserves all five source intensity ranges.

Native generation must use current-fitness evidence and source-derived recipes without presenting target pace as current fitness. Constraint handling, missing-feedback gates and this app's provisional adaptation policy intentionally override source defaults. Do not copy upstream weekly metadata-only adjustments as a substitute for revising prescribed workouts.

## Implementation state

Source data and notices are pinned and verified in the APK. The native pace-model query matches the committed fixture across all five source intensity ranges. It uses the longest supplied baseline and the source's default endurance index when no separate difficulty is supplied; without a baseline it returns no invented current-fitness estimate. Native plan generation remains in progress.
