# Planning and reporting checkpoint review

Scope: `eb50ada...c7016f0`. Two independent agents reviewed Standards and Spec separately under the implementation workflow. Later adaptation, rescheduling, reminder and backup tasks were excluded from the checkpoint claim.

## Standards

**Documented standards:** No violations found for this checkpoint. The workflow and Android tests use the agreed boundaries, runtime data remains local, and source attribution/provenance is retained.

**Judgement calls:**

1. **Data Clumps — parallel discomfort lists.** `ReportScreen.kt` maintained `areas`, `courses`, `sharp`, `limiting`, and `resolved` as separate indexed lists. Adding/removing an area required updating all five together. A single list of discomfort drafts, with an appropriate Compose `Saver`, would make each area's fields move together and reduce index-alignment risk.
2. **Duplicated Code — fixed session components.** `ZonedPlanner.kt` repeatedly calculated/filtered warm-up and cooldown phases. Centralize the fixed-phase predicate and duration calculation so weekly and individual-session fitting cannot diverge.

**Resolution:** Replaced parallel lists with one saved list of structured discomfort values and a primitive-list saver. Centralized fixed-component duration handling. Added an Android draft-restoration workflow with two affected areas and distinct flags. That test also exposed an untappable checkbox label; the whole labelled row now toggles accessibly.

Standards summary: 0 hard violations, 2 maintainability findings, resolved.

## Spec

1. **[P2] Today's updated time limit can be silently exceeded.** `TrainingCoach.kt` retained every workout dated today, including unknown/unperformed sessions, then committed new profile limits. Lowering today's limit could therefore leave an overlong session. This violated “the entire prescribed session … fits that limit or a conflict is explained.”
2. **[P2] A reported run can become skipped without a usable completion-restoration path.** History offered “Mark skipped” for completed workouts while retaining their reports; saving the same report returned before restoring completion. This undermined the distinct completed/skipped/unresolved states.

No scope-creep finding. Pending adaptation, reminders, rescheduling and backups were excluded.

**Resolution:** Availability edits that conflict with today's unperformed session are rejected before any state is replaced, with an explanation. Sessions with completed-run reports cannot be marked skipped; the UI directs edits through the report. An unchanged report submission also restores completion for any previously inconsistent stored state. Both regression scenarios were observed failing before the guards, then passing afterward. No workout IDs or make-up backlog are added by skipping an unreported session.

Spec summary: 2 P2 findings, resolved through workflow regression checks.
