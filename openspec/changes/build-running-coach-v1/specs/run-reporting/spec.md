# Run Reporting

## Purpose

Let the runner record what happened without inventing measurements, explain unusual sessions, and confirm measured goal achievement while retaining history.

## ADDED Requirements

### Requirement: Explicit completion states
The app SHALL distinguish completed, skipped and unresolved workouts. A scheduled date passing SHALL NOT implicitly complete or skip a workout.

#### Scenario: Past unreported workout
- **WHEN** a workout date passes without a report or explicit state change
- **THEN** the workout remains unknown, including after a weekly review

### Requirement: Completion without measurements
The app SHALL allow completion with any subset of distance, elapsed duration and RPE, including none, while preserving absent fields as unknown.

#### Scenario: Quick completion
- **WHEN** the runner marks a workout completed without measurements
- **THEN** history records completion without filling actual distance, time, pace or effort from the prescription

### Requirement: Whole-session measurements
The app SHALL explain and record distance and total elapsed duration for the whole session, including warm-up, recovery intervals and cooldown, and reject invalid supplied values.

#### Scenario: Interval report
- **WHEN** the runner opens an interval report form
- **THEN** the form explains that totals include all session components and do not mean only fast repetitions or moving time

### Requirement: Consistent overall effort
The app SHALL capture overall-session RPE on a consistently explained 1–10 scale, encourage entry shortly after the session, and preserve original entry time and later edit time separately.

#### Scenario: Late correction
- **WHEN** the runner corrects an older RPE report
- **THEN** the occurrence and original entry timestamps remain available and the correction has its own edit timestamp

### Requirement: Interval assumptions and deviations
The app SHALL assume prescribed interval structure was followed unless the runner specifies a deviation, while keeping assumed structure distinct from measured splits, pace, distance and duration.

#### Scenario: Structure assumed followed
- **WHEN** a runner reports overall RPE for an interval session without a deviation
- **THEN** the app retains the prescribed structure as an assumption and does not manufacture actual repetition times

#### Scenario: Off-plan structure
- **WHEN** the runner reports changing the prescribed session
- **THEN** the app records the deviation and does not automatically treat it as equivalent comparison evidence

### Requirement: Contextual flags and follow-up
The app SHALL support discomfort and could-not-finish flags, ask short follow-up questions, and distinguish unexpected effort from conditions, illness, lack of time, and changed workouts.

#### Scenario: Interrupted by time
- **WHEN** the runner reports stopping because time ran out
- **THEN** the reason is retained without automatically classifying it as a fitness failure

### Requirement: Affected-area discomfort history
The app SHALL record the affected area, new/recurring/worsening course, acute characteristics and unresolved/resolved follow-up state, preserving separate affected areas.

#### Scenario: Unrelated areas
- **WHEN** one report describes a shoulder issue and another describes a knee issue
- **THEN** the history keeps their affected areas distinct for recurrence review

### Requirement: Manual runs and report edits
The app SHALL permit a report without a scheduled workout and allow edits, retaining prior records and re-evaluating affected future decisions without rewriting performed workouts.

#### Scenario: Extra measured run
- **WHEN** the runner records an unscheduled measured run
- **THEN** it appears in history and is eligible for achievement review without inventing an expected workout RPE

### Requirement: Measured achievement eligibility
The app SHALL offer achievement confirmation only when actual reported distance covers at least the goal distance within its target total elapsed duration, without extrapolating shorter runs or inferred interval pace.

#### Scenario: Qualifying measured performance
- **WHEN** the runner reports 10 km in 44 minutes 50 seconds against a 10 km in 45 minutes goal
- **THEN** the app offers achievement confirmation

#### Scenario: Prescription-only completion
- **WHEN** a prescribed 10 km workout is completed without actual duration
- **THEN** the app does not infer achievement

### Requirement: Runner acknowledges achievement
The app SHALL require runner acknowledgement before recording goal achievement and surface a discrepancy if an edited qualifying report no longer meets the goal.

#### Scenario: Achievement report corrected
- **WHEN** a previously acknowledged qualifying time is edited to exceed the target duration
- **THEN** the app shows the discrepancy and requests reconfirmation rather than silently retaining an unsupported achievement claim
