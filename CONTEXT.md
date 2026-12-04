# Domain Context

| Term | Definition |
|---|---|
| Runner | The single person using this installation; no server-side account. |
| Goal | Supported distance, target finishing duration, optional deadline, and runner-confirmed achievement state. |
| Target pace | The goal’s target finishing duration per kilometre; desired performance, separate from prescribed training pace and recorded actual pace. |
| Half marathon | Exactly 21.0975 km, commonly displayed as 21.1 km. |
| Training block | Finite provisional planning period; its end is not a promised achievement date. |
| Workout | Prescribed session, scheduled date, component structure, expected overall RPE range, and instruction revision. |
| Run report | Runner-entered actual session totals, effort, flags, and deviations. Measurements may be absent. |
| Run-log draft | A run entry retained for further editing that has not been committed as a completed run report. |
| Overall session RPE | Subjective effort for the entire workout on the app's consistently explained 1–10 scale. |
| Completed distance | Total actual whole-session distance recorded for completed runs in a specified period; unmeasured completions contribute no inferred distance. |
| Recorded average pace | Actual whole-session elapsed duration divided by actual distance, expressed per kilometre; includes warm-up, recovery and cooldown and is unknown if either measurement is missing. |
| Elapsed duration | Whole-session time including warm-up, recovery intervals and cooldown; not moving time. |
| Completion state | Explicitly completed, explicitly skipped, or unresolved/unknown. A past date alone does not resolve it. |
| Comparable report | A measured report with an expected workout RPE range and sufficiently equivalent intent/structure; unexplained deviations do not qualify. |
| Review | Evaluation of feedback and constraints producing explanations and revisions to future workouts. |
| Discomfort check-in | An update on whether previously flagged discomfort remains present; by itself it is not new run-specific discomfort evidence. |
| Discomfort flag | Affected area, new/recurring/worsening course, acute characteristics, follow-up, and resolution state. |

Detailed behavioural contracts live in OpenSpec. The original confirmed scope and numerical policy are preserved in `docs/specification.md`; the decision history is in `docs/decisions.md`.
