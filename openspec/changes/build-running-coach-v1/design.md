# Design

## Context

See the proposal for motivation and the five capability specifications for behavioural contracts. At design time the repository contained documentation and OpenSpec tooling, with no Android code or existing test architecture. The owner confirmed a single principal workflow test boundary, phone-only data, a public development repository and private APK distribution.

The interview specification is preserved in `docs/specification.md`; accepted decisions and superseded proposals are in `docs/decisions.md`. Numerical training thresholds are provisional policy, not validated coaching conclusions. This design makes technical choices without changing those contracts.

## Goals / Non-Goals

**Goals:** Make offline planning and adaptation deterministic and explainable; keep Android platform concerns at the edge; preserve data/history through edits, import and retries; expose one useful application boundary for behavioural verification.

**Non-Goals:** A generic fitness platform, a remote service, complete reuse of Zoned's web UI, a clinically validated coaching engine, or a full task-by-task implementation in this planning change.

## Decisions

### Native Android with one application workflow boundary

Use Kotlin with a declarative Android UI. Prefer a local transactional database such as Room, subject to pinning compatible toolchain versions during scaffolding. Keep planning, reporting, reviews, rescheduling, achievements and backup behind one application-facing workflow boundary. UI code requests actions and renders outcomes rather than directly mutating records.

Alternative considered: package the existing Zoned web application in a WebView. That reduces generator-port work but brings a separate storage/UI model and complicates native reminders, structured history and this app's policy overrides. A native app keeps the agreed workflows coherent; the cost is an explicit, fixture-verified source adaptation.

### Bounded Zoned reuse with app-owned policy

Pin a source revision, record code/data license notices, select the catalogue subset required by beginner, 5 km, 10 km and half-marathon blocks, and adapt only needed generation/pace logic. Compare representative outputs with synthetic upstream fixtures. Keep current fitness separate from desired goal pace. Do not copy upstream weekly adaptation wholesale: it cannot implement the required immediate responses, evidence gates and pain handling, and changing volume metadata alone is insufficient.

Alternative considered: call a remote generator or copy fixed example plans unchanged. Remote generation violates runtime constraints; unchanged examples do not personalise pace, availability and session limits.

### Versioned policy and structurally valid workout changes

Represent expected overall RPE ranges and policy thresholds as versioned data. Populate and review ranges for selected workout types before those types support effort-based progression. The worked examples supply test anchors, not a claim that source interval zones equal overall-session RPE.

A review evaluates evidence, determines the highest-priority eligible action, and revises actual future session components. Each revision records its evidence identifiers, baseline, policy version and explanation. Duplicate submissions and repeated reviews are idempotent. Quantise durations without violating caps or destroying repetition/recovery structure; maintain rather than manufacture an invalid session. Additional spacing constraints must be explicit, source-informed and exercised with rescheduling fixtures.

Alternative considered: apply arbitrary percentages directly to an aggregate load number. Rejected because the runner follows workouts, not metadata, and repeat execution could compound reductions.

### Preserve reported facts, assumptions and historical prescriptions separately

Use stable identities for runner configuration, goal revisions, block revisions, workout prescriptions, reports and report edits, flags/follow-ups, review decisions and preferences. Persist absent measurements as absent. Keep assumed-followed interval structure separate from measured results. Record occurrence, original entry and edit times distinctly. Reports can be scheduled or manual; manual reports do not inherit an expected RPE by guesswork.

Keep completed prescriptions and prior review explanations immutable in history; a correction creates a revision and recalculates future consequences. Stable goal-distance units preserve the half marathon's 21.0975 km exactly. Display rounding must not affect achievement checks.

Alternative considered: one mutable workout row holding planned and actual values. Rejected because missing actuals, edits and plan changes would erase the distinction between prescription and evidence.

### Clock and reminder reconciliation at the platform edge

Use an injected clock/timezone in application workflows. Weeks run Monday–Sunday locally; weekly review is due on Monday and catches up if Android prevents timely background execution. Persist the reviewed week and input revision. No evidence means no accumulated unattended progression.

Use Android scheduling and notification APIs through a reminder adapter. Reconcile desired upcoming reminders against installed reminders after every relevant state change and platform event. Reminders use stable workout identities and current prescriptions. Apply notification permissions and exact/inexact alarm rules for the targeted Android version; approximate timing is visible when necessary. Reboot/timezone changes and notification navigation need platform verification.

Alternative considered: a permanent background service or a promise of exact delivery under all device states. The app does not need a permanent service and cannot guarantee delivery when powered off or force-stopped.

### Atomic backup replacement and manual-only recovery

Use a versioned portable backup format containing complete application state and source/policy provenance, excluding OS alarm identifiers. Validate before replacement confirmation, commit atomically, then reconcile reminders. Handle reminder delivery retries as a recoverable reconciliation operation rather than allowing a failed platform call to corrupt imported data. Import merging is excluded. Disable automatic cloud backup and incompatible automatic device transfer at the manifest/rules level.

Alternative considered: automatic sync or merging arbitrary backup histories. Sync violates scope; merging introduces conflicts unnecessary for the single-runner prototype. Explicit replacement has clear semantics and is testable.

### Public repository, private runtime and private APK

Commit source, OpenSpec changes, decisions and synthetic verification evidence. Keep real runner records, signing material, exports and machine configuration out of Git. Use a GitHub noreply commit address. APK signing keys remain local and stable for future upgrades; publish an APK only as a separate explicit release action. Add no telemetry or remote runtime dependencies.

Alternative considered: treating a public repository as a public service or committing backups as convenient fixtures. Neither follows from the owner's development-publication request.

### One principal behavioural test seam

Drive the application workflows with controlled time, disposable local persistence and captured reminder requests. Assert visible state, revised instructions, explanations, export/import outcomes and intended reminder operations. Use a few Android integration checks for actual persistence, backup exclusion, notification permissions, navigation, scheduling and APK installation. Port conformance fixtures verify the source boundary rather than exposing every internal helper as a separate public test seam.

Alternative considered: many mocked module tests and UI snapshots. They duplicate rules and bind tests to internals without proving the runner's workflow. No prior test patterns exist in this greenfield repository.

## Risks / Trade-offs

- [Porting source logic changes meaning] → Pin a revision, preserve attribution and compare synthetic generation fixtures; separate deliberate policy overrides from port differences.
- [Provisional thresholds appear authoritative] → Label their status, preserve reviewable policy data and examples, and keep goal-achievement predictions out of the app.
- [Sparse reports permit unstable decisions] → Preserve missing data and enforce evidence/comparability gates; maintain level when evidence is insufficient.
- [Pain restrictions resume accidentally] → Persist unresolved follow-up state and give restrictions priority over other actions and week boundaries.
- [Android delays or suppresses execution] → Reconcile on supported events and app resume, expose permission/timing status, and never replay a backlog of reminders or increases.
- [Duration scaling breaks session structure] → Use valid workout transformations and constraint checks; retain current training or offer an alternative when no valid result fits.
- [Backup loss or incompatible schema] → Version the format, validate before replacement, test failure atomicity and support deliberate manual exports.
- [Public repository receives personal data] → Use synthetic fixtures, ignore private data/keys, and review staged files before each publication.

## Migration Plan

There is no deployed app or existing database to migrate. Implement in the order of the task checklist: establish a runnable local slice, bring in bounded source material, add reporting/adaptation, complete platform/data workflows, then verify the private APK.

Before changing persistence versions in later releases, implement and verify migrations against synthetic prior-version fixtures. Before installing an update on the test phone, export a backup. Preserve application identity and signing material so updates can retain state. Roll back code through normal reviewed Git changes; treat data downgrade as an explicit backup/compatibility operation rather than silently opening a newer schema with older code.

## Open Questions

- Exact compatible Android/Kotlin/library versions and the test phone's supported API level are environment facts to record during scaffolding/device verification; they do not change the behavioural contracts or workflow boundary.
- The source catalogue revision will be fixed before import; upstream changes require an explicit compatibility review rather than automatic policy replacement.
- A project-wide license for original app code has not been selected. Preserve upstream notices and defer distribution of original app code under a new license until the owner selects one.
