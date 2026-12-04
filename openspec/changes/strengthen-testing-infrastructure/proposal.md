## Why

The existing workflow and Android suites need repeatable coverage reporting, injectable platform dependencies, and automated visual regression baselines. Captured demonstration images are not screenshot assertions.

## What Changes

- Retain JUnit4, application-boundary workflows and instrumented Compose tests.
- Introduce Hilt production/test bindings while preserving application identity, storage, reminder namespaces and test isolation.
- Add JaCoCo reports, an explicit business-logic coverage inventory, SQLite in-memory checks and navigation/restoration coverage.
- Add Dropshots device screenshots across specified sizes, themes and font scales using synthetic state.
- Document executable commands, baseline review and runtime limitations; extend CI for device-independent checks.

## Capabilities

### New Capabilities
- `testing-infrastructure`: reproducible testing layers, coverage and visual regression validation.

### Modified Capabilities

None. Product behavior and coaching thresholds do not change.

## Impact

Gradle test plugins/dependencies, application construction, isolated instrumentation application, test fixtures, CI and documentation. No AGP upgrade, production data reset, network permission, cloud backup or mocking library.
