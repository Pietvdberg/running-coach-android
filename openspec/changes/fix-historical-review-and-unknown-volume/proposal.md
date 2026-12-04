# Proposal

## Why

Full-solution review confirmed two P2 defects: moving missed workouts rewrites a historical completion denominator, and unknown weekly volume with a known performance bypasses the specified beginner pathway. The owner requested both fixes.

## What Changes

- Persist the schedule basis of each weekly review and use it for historical membership and duration.
- Recover past missed assignments from prescription revisions for preexisting data and first-review catch-up; retain legitimate schedule changes made before the scheduled day.
- Keep known performance measurements while selecting walk/run planning when current weekly volume is unknown.

## Capabilities

### New Capabilities

- `adaptive-training`: added stable historical completion basis, supplementing the completed unarchived v1 contracts.
- `goals-and-planning`: added explicit known-performance/unknown-volume selection contract.

### Modified Capabilities

None in the still-unarchived main inventory.

## Impact

Weekly-review state and backup validation, initial planner, workflow/Android regressions, docs and private APK. The new schedule field has an empty default for compatible older local states/backups. No policy thresholds change. The separate nonblocking duplicated-validation review finding is outside this fix.
