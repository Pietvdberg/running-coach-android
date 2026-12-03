# Proposal

## Why

A recreational runner needs a plan that adapts to his actual effort and available time while pursuing a measurable running goal. A private, offline Android app can make daily training and feedback manageable without requiring a server or account.

## What Changes

- Introduce goals at 5 km, 10 km and half marathon, optional baselines/deadlines, and constrained offline planning based on Zoned.
- Add manual reports, incomplete-data handling, discomfort follow-up and runner-confirmed goal achievement.
- Apply the accepted provisional adaptation rules after reports and at Monday's review, changing actual future workouts and explaining why.
- Add configurable plan detail, constraint-checked rescheduling and local workout notifications.
- Persist data locally with manual backups, atomic import and delete-all controls.
- Build toward a privately distributable Android APK. This proposal itself is planning only; implementation tasks remain unchecked.

## Capabilities

### New Capabilities

- `goals-and-planning`: supported goals, availability, initial training blocks and block-end reassessment.
- `run-reporting`: optional measurements, completion state, flags, report edits and achievement acknowledgement.
- `adaptive-training`: effort comparison, evidence gates, progression, reductions, pain restrictions and explainable future revisions.
- `workout-experience`: visibility modes, workout instructions, rescheduling and local reminders.
- `local-data`: offline persistence, backup, import, deletion and private-data boundaries.

### Modified Capabilities

None. This is a new application with no existing capability specifications.

## Impact

Creates an Android application, local training/persistence workflows, Android notification integration, and a Zoned adaptation layer. No runtime external API, account, cloud service, GPS, AI, email or SMS is introduced. The specification, decision record, tests and implementation task state remain recorded in this public repository.
