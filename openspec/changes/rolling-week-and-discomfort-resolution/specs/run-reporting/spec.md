# Run Reporting

## ADDED Requirements

### Requirement: Direct discomfort resolution
Every unresolved discomfort/pain flag shown on the plan SHALL offer a direct resolution action identifying the affected report and area. Resolution SHALL require confirmation, preserve measurements, original prescription, entry timestamp and report history, affect only the selected flag, and reevaluate the existing training policy. Repeated confirmation SHALL NOT create duplicate edits. Cancellation or an invalid identity SHALL leave state unchanged.

#### Scenario: Resolve an acute flag
- **WHEN** the runner confirms resolving the only unresolved acute flag from its alert
- **THEN** that alert disappears, the report and its prior revision remain available, and future restrictions are reevaluated without forcing a training increase

#### Scenario: Other discomfort remains
- **WHEN** one area/report is resolved while another unresolved flag exists
- **THEN** the other flag remains visible and any restrictions it supports remain in effect

#### Scenario: Cancel resolution
- **WHEN** the runner cancels the confirmation
- **THEN** the report, alert and training remain unchanged
