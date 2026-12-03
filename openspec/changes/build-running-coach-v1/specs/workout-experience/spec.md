# Workout Experience

## Purpose

Help the runner understand today's training, control how much future detail is visible, rearrange sessions within constraints and receive useful local reminders.

## ADDED Requirements

### Requirement: Complete daily workout instructions
The app SHALL show the day's current prescription with component structure, expected overall effort and applicable adjustment explanation, including warm-up, recovery intervals and cooldown where prescribed.

#### Scenario: Changed interval workout
- **WHEN** an interval workout is revised to an easier session
- **THEN** its displayed instructions and explanation describe the revised workout rather than its obsolete interval prescription

### Requirement: Three persisted detail modes
The app SHALL offer day detail by default, week detail and all-known-workouts detail, allow switching, and retain the preference across restarts without changing workouts.

#### Scenario: First use and subsequent choice
- **WHEN** the runner first opens a plan and then switches to week detail
- **THEN** initial display is day detail and the selected week preference survives a restart

### Requirement: Limited future visibility
In day and week modes, the app SHALL show training-day markers for the two calendar weeks following the current week without exposing those weeks' workout details.

#### Scenario: Day-focused display
- **WHEN** day detail is active
- **THEN** today is detailed and the following two weeks show training days without prescriptions

#### Scenario: All-known-workouts display
- **WHEN** the runner selects all-known-workouts detail
- **THEN** detailed prescriptions are available for the entire currently known plan

### Requirement: Constraint-checked rescheduling
The app SHALL accept requests to move a workout to any day, check availability, full-session limits and training spacing before committing, and offer alternatives for conflicts.

#### Scenario: Conflicting move
- **WHEN** a requested move creates prohibited demanding-session spacing or exceeds that day's time limit
- **THEN** the app explains the conflict and offers a suitable alternative without silently accepting the move

### Requirement: No make-up backlog
Skipped workouts SHALL remain visible in history without automatically adding them to future training. Rescheduling SHALL preserve workout identity rather than creating duplicate training debt.

#### Scenario: Skipped demanding session
- **WHEN** the runner marks a demanding session skipped
- **THEN** the app does not automatically stack it onto the next day's workout

### Requirement: Configurable local workout reminder
The app SHALL support one reminder at the runner's chosen local time on training days, with the current run-of-the-day summary and navigation to its details. V1 SHALL use local app notifications only.

#### Scenario: Reminder opens workout
- **WHEN** a runner taps a workout notification
- **THEN** the app opens that workout's current instructions

#### Scenario: Rest day
- **WHEN** a day has no scheduled workout
- **THEN** no run-of-the-day reminder is scheduled for it

### Requirement: Permission-aware reminder status
The app SHALL remain usable without notification permission, show reminder availability and relevant settings access, and disclose approximate timing when exact delivery cannot be supported.

#### Scenario: Permission denied
- **WHEN** notification permission is denied
- **THEN** plan and reporting remain usable and the app explains why reminders are unavailable

### Requirement: Reminder reconciliation
The app SHALL reconcile pending reminders after plan changes, rescheduling, import, restart, reboot, clock or timezone changes, cancelling obsolete reminders and preventing duplicates or bulk replay of past reminders.

#### Scenario: Workout moved
- **WHEN** a workout is moved to another day
- **THEN** its old reminder is cancelled and its new reminder uses the chosen local time on the new day

#### Scenario: App resumes after missed delivery
- **WHEN** the app resumes after several powered-off or unavailable days
- **THEN** it schedules current upcoming reminders without replaying every missed reminder
