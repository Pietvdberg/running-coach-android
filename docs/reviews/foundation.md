# Foundation Review

Scope: `107c4f7...6edcb0b`, the first foundation increment (tasks 1.1–1.5), not the still-pending complete v1. Two independent review agents examined Standards and Spec separately.

## Standards

**Documented standards:** No violations found in the foundation increment. Tests exercise runner-visible workflows, storage stays local, automatic backup is disabled, and private/build files remain excluded.

**Judgement call — Duplicated Code / possible Primitive Obsession:** Supported baseline distances were repeated in the UI and workflow validation: `listOf(1000, 5000, 10000)` and `it.distanceMetres in setOf(1000, 5000, 10000)`. They could drift when options change. A shared domain collection is sufficient; a new abstraction is optional.

**Resolution:** A single shared `SUPPORTED_PERFORMANCE_METRES` collection now drives initialization, rendering and validation.

Standards summary: 0 hard violations, 1 minor maintainability finding, resolved.

## Spec

**[P2] Profile edits reset during Activity recreation.** Session limits and performance entries used `remember`, while selected days, weekly volume and the editing state used `rememberSaveable`. Recreation retained the form but reset some entered values to saved/default values. This undermined the contract to collect session limits and optional current performances. Preserve all drafts consistently and verify an edit → recreation → save journey.

No other concrete spec violations were found within the foundation scope. Later feature tasks remain explicitly pending.

**Resolution and evidence:** Added a Compose saved-state restoration integration test on Waydroid API 33. Before the fix it failed with `expected:<37> but was:<45>`. After changing both draft maps to saved state, it passed and retained both the 37-minute limit and a 25:00 baseline performance through restoration and save. Test storage uses a separate synthetic database.

Spec summary: 1 P2 data-loss finding, resolved and verified on-device.
