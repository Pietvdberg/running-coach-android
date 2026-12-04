# Run Reporting

## ADDED Requirements

### Requirement: Short actual reporting and optional effort slider
The run form SHALL prioritize actual distance, whole-session elapsed time and a discrete 1–10 RPE slider, with visible discomfort/unfinished controls. Actuals SHALL NOT be copied from prescriptions; untouched effort SHALL remain unknown.

#### Scenario: Leave effort unrated
- **WHEN** the runner does not operate the RPE slider
- **THEN** no rating is fabricated and the report retains unknown effort

### Requirement: Distinct draft and completed states
The app SHALL preserve incomplete/invalid input as a draft that does not count as completion or policy evidence. Eligible intentional exit SHALL commit once under the confirmed distance/lifecycle rules. Explicit Discard SHALL bypass completion.

#### Scenario: Invalid optional value
- **WHEN** distance is valid but another entered value is invalid on exit
- **THEN** the raw input is retained as a draft instead of dropping the invalid value or creating a false completed report

### Requirement: Resolve material save interpretations first
Before implementing automatic completion, the owner SHALL confirm whether required distance also applies to explicit completion and whether background/lock/call events complete runs or retain drafts. Proposed defaults SHALL remain identified until confirmed.

#### Scenario: Specification review
- **WHEN** implementation starts
- **THEN** the required-distance scope and interruption behavior are recorded as accepted choices rather than implicit assumptions

### Requirement: Post-run status check-in
After first committing a new run, the app SHALL offer a postponable check-in for earlier unresolved discomfort not already addressed in that report. Still present alone SHALL NOT create new run-specific recurrence evidence.

#### Scenario: Repeated acknowledgement
- **WHEN** the runner confirms an earlier area is still present
- **THEN** its old flags remain open without a fabricated discomfort flag on the newly reported run

#### Scenario: Retry or edit
- **WHEN** an existing save is retried or a report is edited/imported
- **THEN** the app does not generate another new-run check-in episode

### Requirement: Explicit grouped resolution
Same-area unresolved flags MAY be resolved together only after showing the linked reports and confirming the target set. Original reports/history SHALL remain, unrelated/new flags SHALL stay unchanged and repeated confirmation SHALL be idempotent.

#### Scenario: Resolve a displayed group
- **WHEN** the runner confirms three displayed same-area reports
- **THEN** only those selected flags are resolved and normal policy review applies coherently
