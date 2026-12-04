# Design

## Context

WeeklyReviews groups live workout dates, so moving a missed Sunday after the week ends removes it from the historical denominator. Matching reduced counts in the reviewed/upcoming weeks can then turn unchanged 2/3 participation into an INCREASE. ZonedPlanner treats unknown weekly volume as an absent ceiling, contrary to the specified beginner selection.

## Goals / Non-Goals

Goals: preserve actual historical schedule membership, keep valid advance changes usable, support existing states/backups, and honor the unknown-volume pathway without erasing measured performance. Non-goals: changing RPE/progression thresholds, fixing the unrelated validator smell, automatically overwriting existing blocks on app upgrade, or adding a new policy version.

## Decisions

- Add default-empty reviewedSchedule to WeeklyReview. Freeze full historical prescriptions on the first review and retain them through later input revisions. Completion facts still come from current linked reports/statuses and their actual occurrence week, so valid late feedback remains usable.
- Review the union of current calendar weeks, persisted review weeks and historical assignments. A week cannot disappear merely because all its unresolved sessions were moved.
- For a review without a schedule snapshot, reconstruct membership from current workouts plus prescription revisions whose previous scheduled date is earlier than the local change date. These are past missed assignments. Revisions before/on the scheduled day are deliberate still-unperformed schedule changes and do not restore withdrawn membership. Deduplicate identities within each week.
- Existing history is sufficient for compatible recovery; no database reset/migration is needed. The additive field is optional on decode and validated on import for distinct identities, source/policy, block provenance and week membership. Historical assignments need not remain in the current calendar after regeneration.
- Keep upcoming-calendar change handling separate from the historical schedule basis, maintaining current sessions on partial weeks. Record updated evidence/fingerprints without allowing absent snapshots to skip normalization.
- Choose walk/run if performance is unknown, weekly volume is unknown, or known volume is below the existing threshold. Retain the supplied measurement/pace query and explain the actual missing input; only planning pathway selection changes. Existing blocks are not silently replaced at upgrade.

## Verification

Reproduce both P2s before implementation. Cover known performance with unknown volume; the exact missed-Sunday/two-move scenario before and after the first review; advance withdrawals; missing legacy snapshot fields; export/import/restart; and loss of all current assignments in a past week. Run existing workflow and Android suites, build/lint, strict OpenSpec validation and independent Standards/Spec review. Preserve normal runner data and signing identity.
