# Proposal

## Why

The owner cannot easily leave training preferences or find the starting-level inputs. He also needs a safe interactive environment for trying goals, editing details and recording runs.

## What Changes

- Add visible Back navigation that discards unsaved preference edits and returns to the preceding screen.
- Put optional baseline performance and current weekly volume in a clearly labeled Starting level section before availability.
- Add an isolated Test / Admin environment using the normal app workflows, with demo/reset controls and a simulated date. All test reminders are disabled and real runner state is preserved.

## Capabilities

### New Capabilities

- `interactive-test-mode`: interactive local sandbox, demo runner, date control and isolation.
- `workout-experience`: added explicit preference-navigation and starting-level discoverability requirements, supplementing the completed but unarchived v1 change at the same capability path.

### Modified Capabilities

None in the main spec inventory, which remains empty until the v1 change is archived.

## Impact

Android navigation, preference form layout, application environment selection, separate SQLite storage and clock, UI/integration tests and documentation. No new dependencies, server, accounts or real administrative access. Existing production data/schema and training rules remain compatible.
