# Product Decision Record

Source: the owner's grill-me interview, final scope confirmation, specification review, and explicit OpenSpec/public-GitHub request. Recorded 3 December 2026. This is a decision summary, not a publication of actual training records.

## Interview decisions

| Answer | Decision and final disposition |
|---|---|
| A1 | First concept is for one family test runner, not a public multi-user service. |
| A2 | Adapt to current performance and a feedback loop containing distance, duration and RPE. Capture scheduling constraints as well. |
| A3 | No known performances: start with a generic beginner pathway and adjust using reports. Zoned's walk/run beginner-start pathway implements this. |
| A4 | Explain an unrealistic/conflicting request and offer goal or timeline alternatives; allow stretch goals that can be planned. Avoid unsupported certainty about physiology. |
| A5 | Notifications carry the run of the day. |
| A6 | Initial example goal: 10 km in 45 minutes, without a known deadline. Treat this as a planning example rather than a baseline result. |
| A7 | Capture available training days, session time limits, preferred long-run day, and current weekly volume. |
| A8 | Optional actual distance, duration and RPE; also include flags. |
| A9 | Review after every report; permit immediate reductions when warranted. Review increases weekly. |
| A10 | Structured training rules, with optional AI explanations originally considered. A19 excludes AI from v1. |
| A11 | Unreported means unknown. Completion without all measurements is allowed. |
| A12 | App notifications and SMS were initially requested; email was excluded. A29 subsequently removes SMS from v1. |
| A13 | Begin provisionally rather than requiring a deadline. A41 defines the displayed window as block completion, not achievement prediction. |
| A14 | Completion-only reports count in history without inferred effort or pace. Insufficient evidence maintains the current level. |
| A15 | Ask follow-ups for flags. A single mild discomfort report does not automatically reduce training; unresolved flags block increases. Acute exceptions were accepted at A25. |
| A16 | Either notification channel; an SMS would link into the app. Superseded for v1 by A29's notifications-only choice. |
| A17 | No live tracking in v1. |
| A18 | Three visibility choices: day detail, week detail, or all known training detail. Limited modes show the following two weeks' training days without details. |
| A19 | No AI in v1; explanations come from the rules that changed training. |
| A20 | Day detail is the default; switching is allowed. |
| A21 | Weekly review after Sunday, interpreted as Monday before upcoming workout reminders when execution is possible. |
| A22 | Requested moves must respect training constraints; conflicts get alternatives. Skipped sessions create no backlog. |
| A23 | Goals can change; preserve history and revise future training. |
| A24 | Data stays on the phone; no server available. |
| A25 | Accept a single-report exception for sharp, worsening or activity-limiting pain. |
| A26 | Capture affected area and new/recurring/worsening status. Track same-area recurrence with explicit, reviewable thresholds. |
| A27 | RPE means overall session effort on a consistently explained 1–10 scale. Prefer prompt entry, permit edits, and preserve feedback-entry time. |
| A28 | Use Zoned as the training foundation after investigating public reusable plan libraries. |
| A29 | Start with app notifications only; SMS is out of v1. |
| A30 | Support 5 km through half marathon. A35 fixes the set to three standard distances. |
| A31 | Manual export/import and delete-all; automatic cloud backup disabled. |
| A32 | Private APK shared directly with the test runner. |
| A33 | Report whole-session totals including warm-up, recoveries and cooldown. Assume interval structure followed unless a deviation is reported. |
| A34 | Any reported run can qualify for achievement if the runner confirms. |
| A35 | Standard distances: 5 km, 10 km, half marathon. |
| A36 | Achievement requires actual distance and total elapsed duration; never infer it from prescriptions or interval pace. |
| A37 | Explain incompatible availability and offer schedule, goal or timeline alternatives; never silently exceed limits. |
| A38 | Produce a reviewable adaptation rules table with worked examples before implementation. |
| A39 | Half marathon is exactly 21.0975 km. |
| A40 | Accept the proposed rules table as configurable prototype policy. The accepted values are preserved in docs/specification.md and the adaptive-training change specification. |
| A41 | Show a provisional training-block completion window, distinct from an achievement forecast. Reassess using actual reports at block end. |
| A42 | Confirm the complete shared v1 product scope. |

## Subsequent confirmed workflow decisions

- The owner invoked to-spec; the complete specification includes 61 user stories and behavioural acceptance scenarios.
- The owner confirmed the application-workflow test boundary and project-agent setup, including default triage labels and `AGENTS.md`.
- The owner then explicitly requested starting the project with OpenSpec and recording project artifacts in a public GitHub repository.
- GitHub Issues therefore replaces the earlier local Markdown tracker proposal. The public development repository does not change private APK distribution or phone-only runtime data.
- OpenSpec is initialized with the spec-driven schema and project-scoped Codex workflows. The initial active change is `build-running-coach-v1`.
- This setup creates plans, contracts and unchecked implementation tasks. It does not claim that an Android app or APK already exists.

## Engineering proposals and clarifications

The specification and initial change design label implementation choices, including native Kotlin, transactional local storage, backup replacement semantics, report comparability, rounding, missed-review catch-up and deduplication. These make the confirmed behaviour implementable; they are not retroactively attributed to interview answers. Any change to externally observable accepted behaviour requires a recorded OpenSpec update.

## Superseded proposals

- Email, SMS and optional AI explanations are excluded from v1.
- Week detail was recommended, but the owner chose day detail as the default.
- A personalised predicted goal-achievement date was replaced by a provisional block window.
- Arbitrary distances were narrowed to 5 km, 10 km and half marathon.
- Local `.scratch/` tracking was replaced by GitHub Issues after the public-repository request.

## Prototype feedback — 4 December 2026

The owner requested visible Back navigation in training preferences, an interactive TEST/ADMIN environment, and discoverable starting-level input. The existing optional current performance/weekly-volume model is retained and moved into a prominent Starting level section. The test environment uses separate persistent local state and a simulated date, reuses ordinary workflows, offers synthetic demo/reset controls and never delivers real reminders. It is not a backend or privileged account. See `test-environment.md` and the `improve-preferences-and-add-test-mode` OpenSpec change.

## Rolling Week and direct follow-up — 4 December 2026

The owner clarified that Week means the upcoming seven days, including today, rather than the current calendar week. Its detailed window is now today through today+6; calendar-week training reviews still run after Sunday. Training-day markers outside that window keep the existing two-following-calendar-weeks horizon. The owner also requested a way to resolve discomfort/pain alerts: each unresolved report/area offers a confirmation action from the plan, preserving history and applying normal policy reevaluation without bulk clearing unrelated flags.
