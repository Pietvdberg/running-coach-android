## ADDED Requirements

### Requirement: Preserve behavioral testing boundaries
The project SHALL retain runner-observable JUnit4 workflow tests and instrumented Compose/platform checks, using synthetic data and separate production/test storage.

#### Scenario: Existing application workflows remain valid
- **WHEN** testing infrastructure changes
- **THEN** existing coaching, persistence, notification, backup and navigation regressions SHALL still pass without resetting production data

### Requirement: Injectable platform dependencies
The application SHALL use Hilt bindings for its workflow dependencies and SHALL support test replacements with a custom isolated test application and HiltAndroidRule.

#### Scenario: Simulated storage failure
- **WHEN** a Hilt-injected fake store rejects a report write
- **THEN** the workflow SHALL retain the previous state and support one successful retry after recovery

### Requirement: Coverage and testing inventory
The tested modules SHALL configure JaCoCo and provide executable reporting commands. A business-logic inventory SHALL identify workflow coverage and explicit review tasks without requiring implementation-mirroring tests.

#### Scenario: Local coverage report
- **WHEN** the core test and coverage task runs
- **THEN** HTML and XML reports SHALL be generated from the executed workflow suite

### Requirement: Actual SQLite checks
Android tests SHALL exercise snapshot replacement through an in-memory SQLite engine while retaining file-backed durability tests.

#### Scenario: Snapshot replacement
- **WHEN** a second state is committed
- **THEN** the database SHALL contain one current snapshot and return the complete replacement

### Requirement: Visual regression harness
The project SHALL configure Dropshots comparison tests with synthetic screen/component scenes, nine combinations of 400/610/900 dp widths and 400/500/1000 dp heights, theme variations and 1.5 font scale. DeviceConfigurationOverride SHALL control tested configuration.

#### Scenario: Compare a recorded reference
- **WHEN** the same scene runs in the pinned recording environment
- **THEN** its image SHALL compare against a versioned reference and a mismatch SHALL fail rather than silently record

### Requirement: Navigation and restoration
Android behavior tests SHALL cover Back, notification deep-link routing, saved-state restoration and menu navigation without turning screenshot tests into behavior assertions.

#### Scenario: Restore navigation after recreation
- **WHEN** the menu destination is restored
- **THEN** the selected screen and relevant edit state SHALL remain available without duplicate report creation
