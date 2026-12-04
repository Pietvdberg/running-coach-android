# Workout Experience

## ADDED Requirements

### Requirement: Workout-first Training home
Training SHALL show the session type, planned whole-session duration and intended overall effort before complete workout instructions. Log run SHALL remain accessible while scrolling, and suspended workouts SHALL remain clearly identified.

#### Scenario: Inspect and record a workout
- **WHEN** the runner opens Training and reads the workout sequence
- **THEN** the current summary and instructions are understandable and logging does not require scrolling back to the top

### Requirement: Settings-owned training range
Today, Next 7 days and All SHALL be selected in Settings rather than on the main Training window. The choice SHALL persist, default to Today and preserve the existing range/marker meanings.

#### Scenario: Change range
- **WHEN** Next 7 days is selected in Settings
- **THEN** Training details cover today through today+6 without showing a main-window range toggle

### Requirement: Saved and rest-day focus
Saving SHALL show clear success and an Edit log action, with focus on today's Training context while preserving actual occurrence dates. Rest days SHALL show their status, the next training date if available and an unscheduled-log action.

#### Scenario: Backdated manual report
- **WHEN** a past unscheduled run is saved
- **THEN** its actual date remains intact and today's prescribed workout is not falsely marked completed
