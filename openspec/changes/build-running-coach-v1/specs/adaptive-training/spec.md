# Adaptive Training

## Purpose

Revise actual future training through transparent, versioned prototype rules that use reported effort, completion evidence, contextual follow-up and discomfort patterns.

## ADDED Requirements

### Requirement: Explicit expected effort
Every workout used for effort comparison SHALL have a reviewed expected overall-session RPE range. Missing ranges or unexplained structural deviations SHALL prevent the report from being assumed comparable.

#### Scenario: Expected hard workout
- **WHEN** a session expecting RPE 6–8 receives overall RPE 8
- **THEN** the app does not reduce training solely because the report's absolute RPE is high

#### Scenario: No expected range
- **WHEN** a report has no known expected overall RPE range
- **THEN** the app does not invent a range to justify effort-based progression

### Requirement: Review timing
The app SHALL review feedback after each report and review increases on Monday after the preceding Sunday, using the device's local week and catching up when execution becomes possible.

#### Scenario: Background review delayed
- **WHEN** Monday execution is unavailable and the app next resumes
- **THEN** it performs the overdue review once without accumulating increases for unattended weeks lacking qualifying evidence

### Requirement: Minimum progression evidence
A weekly increase SHALL require at least two reports with distance, duration and RPE in that week, at least 80% of scheduled workouts completed, relevant effort within or below expectations, and no unresolved pain flags.

#### Scenario: Completion-only evidence
- **WHEN** three scheduled workouts are completed but only one has all required measurements
- **THEN** the app maintains training level and asks for feedback

#### Scenario: Completion fraction too low
- **WHEN** two of three scheduled workouts are completed with full reports
- **THEN** the app does not increase duration because completion is below 80%

### Requirement: Bounded weekly increase
An eligible Monday review SHALL cap aggregate prescribed duration growth at 5% over the preceding week's effective prescribed duration and SHALL NOT simultaneously increase prescribed pace or frequency. An isolated easy run SHALL NOT cause an immediate increase.

#### Scenario: Eligible 120-minute baseline
- **WHEN** a 120-minute week meets every progression gate
- **THEN** any increased next-week prescription totals no more than 126 minutes and does not also raise pace or frequency

### Requirement: Context before effort changes
The app SHALL ask whether unexpected effort reflects effort itself, conditions, illness or a changed workout before treating the report as comparable evidence for an adjustment.

#### Scenario: Changed demanding session
- **WHEN** the runner reports replacing an easy session with harder intervals
- **THEN** the app records that context instead of assuming the original easy prescription was unexpectedly difficult

### Requirement: Immediate exceptional-effort response
After contextual follow-up, a qualifying report at RPE 9–10 and at least two points above its expected upper bound SHALL replace the next demanding workout with an easy session 20% shorter than the replaced workout, preserving rest days and constraints.

#### Scenario: Exceptionally hard easy session
- **WHEN** an easy session expecting RPE 3–4 receives a qualifying RPE 9 report and the next demanding session is 40 minutes
- **THEN** that future session becomes 32 minutes easy without moving a rest day

### Requirement: Repeated unexpected effort
When two of the last three comparable reports exceed their individual expected upper RPE bounds by at least two points, the app SHALL reduce the coming week's duration by 10% instead of progressing. Fewer than three comparable reports SHALL NOT establish this pattern.

#### Scenario: Two difficult reports among three
- **WHEN** comparable reports with upper bounds of 4 receive RPE 6, 4 and 7
- **THEN** the coming week's otherwise maintained 120-minute prescription is reduced to 108 minutes without a stacked percentage reduction

### Requirement: Isolated mild discomfort
One mild discomfort report SHALL trigger a short follow-up and block increases while unresolved, but SHALL NOT alone automatically reduce training.

#### Scenario: First mild flag
- **WHEN** the runner reports new mild discomfort with no acute characteristics
- **THEN** the app asks about the affected area and course, leaves the current load unchanged solely on that evidence, and blocks increases pending resolution

### Requirement: Recurring same-area discomfort
Two distinct reports for the same affected area within 14 days SHALL count as a provisional discomfort pattern and trigger follow-up and an easier-week proposal before progression continues.

#### Scenario: Same-area pattern
- **WHEN** mild left-knee discomfort is reported twice within ten days
- **THEN** the app identifies recurrence, asks follow-up and proposes an easier week

#### Scenario: Different areas or outside window
- **WHEN** reports involve unrelated areas or lie outside the 14-day window
- **THEN** those reports alone do not satisfy the same-area pattern

### Requirement: Acute exception
A single sharp, worsening or activity-limiting pain report SHALL suspend automatic progression and demanding workouts pending follow-up; the app SHALL NOT wait for recurrence or automatically resume them at a weekly boundary.

#### Scenario: Worsening pain after one run
- **WHEN** a runner reports worsening activity-limiting pain for the first time
- **THEN** upcoming demanding workouts and increases are suspended pending follow-up

### Requirement: Action precedence and repeatability
Reviews SHALL prioritize pain restrictions, reductions, maintenance, then increases. Percentage actions SHALL NOT stack, and repeated execution with unchanged evidence SHALL NOT compound previously applied adjustments.

#### Scenario: Duplicate report or review
- **WHEN** the same feedback or weekly review is processed again without changed inputs
- **THEN** it produces no additional percentage adjustment, duplicate workout or duplicate reminder

### Requirement: Actual prescriptions and explanations
Every adjustment SHALL revise actual future instructions, fit full-session limits and valid workout structure, retain completed history, and provide a plain-language explanation with policy provenance.

#### Scenario: Rounding exceeds progression cap
- **WHEN** the next valid workout structure would exceed the 5% duration cap
- **THEN** the app maintains the level or offers a valid alternative rather than silently exceeding the cap

### Requirement: Missing-data and provisional-policy transparency
The app SHALL maintain level when evidence is insufficient, preserve unknowns, and identify adaptation thresholds as configurable prototype policy rather than validated coaching guarantees.

#### Scenario: No new evidence
- **WHEN** a weekly review has no qualifying performance evidence
- **THEN** it does not infer effort, increase load, accumulate missed workouts or promise a goal-achievement date
