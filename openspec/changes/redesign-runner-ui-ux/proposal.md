# Proposal

## Why

The owner wants a workout-first interface with fast logging, a performance dashboard and the supplied paired themes. Current navigation, long forms and competing content make daily actions and follow-up harder to discover.

## What Changes

- Introduce hamburger navigation, Training home, stepped setup and Settings-only training range selection.
- Add short reporting, optional RPE slider, persistent drafts and automatic completion on qualifying intentional exit.
- Add post-run discomfort status check-ins and explicitly confirmed same-area group resolution.
- Add actual-only distance/pace/RPE analytics, type filters and missing-data states.
- Apply photo-inspired light/dark palettes with contrasting accessible controls and text.

## Capabilities

### New Capabilities

- `app-experience`: navigation, setup, themes and accessible application states.
- `training-dashboard`: recorded performance aggregation, charting and type filtering.

### Modified Capabilities

No archived main capabilities exist yet. Supplemental deltas reuse the existing unarchived paths `workout-experience`, `run-reporting` and `local-data` rather than creating duplicate concepts.

## Impact

Android presentation/navigation and the application workflow boundary for drafts, check-ins, group resolution, classification and data compatibility. Training policy thresholds remain unchanged. `docs/ux-specification.md` is the full implementation contract. Owner confirmation of required-distance scope and background-save semantics is the first task; proposed defaults are explicit in the specification.
