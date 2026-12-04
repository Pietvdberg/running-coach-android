# Interactive Test Mode

## ADDED Requirements

### Requirement: Isolated interactive environment
The app SHALL offer a clearly labeled Test / Admin environment from Settings with separate persistent runner data, reuse normal setup/plan/report/edit workflows, disable real notification delivery and offer an explicit return to real runner mode.

#### Scenario: Try run reporting safely
- **WHEN** the owner enters test mode, changes details and records a run
- **THEN** those changes persist only in the test environment and real runner data remains unchanged

#### Scenario: Reopen test environment
- **WHEN** the owner exits and later reopens test mode
- **THEN** prior test data and simulated date remain available

#### Scenario: Production notification navigation
- **WHEN** a real reminder is opened while test mode is visible
- **THEN** the real environment and applicable workout are shown

### Requirement: Controlled test tools
Test tools SHALL allow loading synthetic demo data or clearing test runner data with confirmation and setting/advancing a separate simulated date. Date changes SHALL run normal due reviews without altering the phone clock or production date.

#### Scenario: Demo and weekly review
- **WHEN** the owner confirms loading the demo runner and advances a week
- **THEN** a synthetic plan is available on the simulated date and ordinary review rules apply only to the sandbox

#### Scenario: Reset test runner
- **WHEN** the owner confirms clearing test data
- **THEN** test onboarding is shown and production records remain unchanged
