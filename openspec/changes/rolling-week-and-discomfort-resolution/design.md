# Design

## Context

Week view currently starts at Monday and ends Sunday. The dashboard lists unresolved areas as text directing the runner to History. Report editing already supports a resolved flag and policy reevaluation.

## Goals / Non-Goals

Goals: rolling seven-day details, obvious follow-up resolution, retained report evidence and no unintended bulk clearing. Non-goals: changing calendar-week training reviews, automatic resolution, changing acute-pain rules, deleting discomfort evidence or interpreting resolution as medical clearance.

## Decisions

- Week filters workout dates inclusively from today through today+6. The heading states Next 7 days and its dates. Day and All modes stay unchanged. Existing next-two-calendar-weeks markers exclude any dates now shown in detail; workout prescriptions and Monday reviews are unaffected.
- Display unresolved flags per report/affected-area, including occurrence date. A direct Resolve follow-up button opens a confirmation naming that report/area. Cancel does nothing. Confirmation resolves that flag only, retaining the others, with no automatic same-area bulk resolution.
- Add TrainingCoach.resolveDiscomfort(reportId, area), using the existing record identity rule. It reads current persisted report values and submits only the resolution change through saveReport so original entry, measurements, prescription and edit history remain correct. Unknown identities fail before mutation; repeated resolution has no effect.
- Reuse policy review to remove unsupported future suspension only when all relevant acute flags are resolved, retain unrelated unresolved flags and recurring proposals, and preserve the weekly-increase gates. Existing report editing can reopen a flag if needed.
- Preserve real runner data in Waydroid and use synthetic test databases for regressions.

## Verification

Observe failing Android checks for a Sunday/year-crossing Week view and a missing direct resolve action. Verify cancel/confirm, persistence, no erased evidence, independent areas/reports, repeated/invalid resolution, future restrictions and recurrence state. Run full workflow and Android suites, lint, strict OpenSpec validation and independent code review; update the private APK and public source.
