# Workout Experience

## ADDED Requirements

### Requirement: Explicit preference navigation
Training preferences SHALL provide a visible Back action, discard unsaved edits when leaving and return to the preceding goal/setup or plan screen without modifying saved data.

#### Scenario: Cancel a preference edit
- **WHEN** the runner changes a draft starting performance and selects Back
- **THEN** the preceding screen is shown and the saved profile and plan are unchanged

#### Scenario: Leave first-time preferences
- **WHEN** the runner leaves preferences before saving the first profile
- **THEN** the goal summary is reachable and preferences can be reopened

### Requirement: Discoverable starting level
Training preferences SHALL show a Starting level section before availability with optional 1 km, 5 km and 10 km finishing times and current weekly distance. It SHALL explain that missing performance starts a beginner pathway and SHALL NOT infer a measurement from a qualitative choice.

#### Scenario: Enter a starting performance
- **WHEN** the runner enters 25:00 for 5 km and saves valid availability
- **THEN** the profile retains a 1500-second 5 km baseline and planning uses the existing current-fitness rules
