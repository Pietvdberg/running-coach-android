# Design

## Context

Preferences have system Back handling only when a block exists and no visible Back button. Optional performance inputs are below seven availability rows. The new environment must support the same runner interactions without exposing production data to test actions.

## Goals / Non-Goals

Goals: visible cancel navigation, discoverable optional starting measurements, reusable real workflows in isolated storage, controllable date and explicit test-state reset. Non-goals: accounts, backend admin, training-rule overrides, real test notifications or copying production records into the sandbox.

## Decisions

- Keep RunnerProfile's optional 1/5/10 km performances and weekly distance as the starting-level evidence; do not invent subjective fitness categories or fake measurements. Show this section before availability and explain the unknown beginner pathway.
- Back exits an existing preference edit without saving. During first setup it returns to the saved goal summary; incomplete setup can be resumed. Discard drafts when leaving, retain existing recreation behavior while editing.
- Use a separate persistent SQLite database and sandbox clock preferences, selected by an app-level environment host. Sandbox namespace derives from the application database name so instrumentation also isolates its sandbox from real installations.
- Use TrainingCoach without a real reminder sink in the sandbox. Hide Android reminder/permission controls there and disclose disabled delivery. Environment switching recreates screen state without changing the saved production state.
- Provide a persistent TEST banner and exit button. Test tools can load a synthetic 10k/45-minute runner with a 5k/25-minute baseline, clear test data with confirmation and advance/set a simulated date. These actions run the ordinary adaptation/review boundary and persist the test date. Normal workflows allow arbitrary edits and manual reports.
- Production reminder navigation always selects the real environment. Test backup/deletion operates on its separate state. Production deletion does not silently erase the sandbox and vice versa; the UI names the active environment.

## Risks / Trade-offs

The owner may mistake demo state for real state: persistent labeling and explicit destructive confirmation address this. Simulated dates are testing controls only; no clock changes are made to Android itself. Test preferences are separate and do not enter runner backup format. Independent environments use local resources only.

## Verification

Focused failing/passing Android checks for Back and saving a baseline; sandbox UI test for loading a demo, logging a run, advancing date, returning to unchanged real state and reopening saved sandbox data. Full existing JVM and Android workflows, build/lint, OpenSpec strict validation and source review follow.
