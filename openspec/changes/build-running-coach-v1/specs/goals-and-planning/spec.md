# Goals and Planning

## Purpose

Let the runner set a measurable standard-distance goal and obtain an offline training block that respects current evidence and personal availability.

## ADDED Requirements

### Requirement: Supported measurable goals
The app SHALL support goals at 5 km, 10 km and exactly 21.0975 km with a positive target finishing duration and an optional deadline.

#### Scenario: Half-marathon selection
- **WHEN** the runner selects half marathon
- **THEN** the goal retains 21.0975 km precision even when the display shows 21.1 km

#### Scenario: Invalid goal input
- **WHEN** the runner submits an unsupported distance or nonpositive finishing duration
- **THEN** the app explains the invalid field and does not create an invalid goal

### Requirement: Optional current performance
The app SHALL accept any combination of current 1 km, 5 km and 10 km finishing times, including none, without fabricating missing performances.

#### Scenario: One known performance
- **WHEN** the runner supplies only a 5 km finishing time
- **THEN** the plan uses that evidence and preserves the other performances as unknown

### Requirement: Availability and training volume
The app SHALL collect available training weekdays, maximum full-session duration for each available day, a preferred long-run day, and current weekly running volume, preserving unknown volume explicitly.

#### Scenario: Session time constraint
- **WHEN** the runner allows 30 minutes on a training day
- **THEN** the entire prescribed session, including warm-up, recovery and cooldown, fits that limit or a conflict is explained

### Requirement: Unknown-baseline beginner pathway
The app SHALL use a walk/run beginner pathway when no performance baseline is known instead of assuming continuous running ability or prescribing the desired race pace.

#### Scenario: No baseline and no deadline
- **WHEN** onboarding completes without any performance time or deadline
- **THEN** the runner receives a provisional beginner block without needing to invent a race date

### Requirement: Current-fitness training and source attribution
The app SHALL derive initial training from bundled Zoned material and available current fitness, distinguish goal pace from training prescriptions, and expose source attribution and provisional-policy status.

#### Scenario: Faster desired goal
- **WHEN** the desired finishing pace exceeds the runner's evidenced current performance
- **THEN** the app does not simply prescribe that goal pace for every training session

### Requirement: Feasibility and constraint alternatives
The app SHALL explain incompatible goals, timelines or availability and offer alternatives without silently exceeding constraints or declaring physiological impossibility solely from a source heuristic.

#### Scenario: No fitting schedule
- **WHEN** no suitable block fits the selected days and full-session limits
- **THEN** the app offers changes to availability, goal or timeline rather than producing a conflicting plan

#### Scenario: Stretch goal
- **WHEN** a stretch goal can be planned within the supported constraints
- **THEN** the app permits a provisional block and communicates uncertainty rather than automatically rejecting the goal

### Requirement: Provisional block window
The app SHALL show the training block's provisional completion window and explicitly distinguish it from a prediction of when the target finishing time will be achieved.

#### Scenario: Flexible timeline
- **WHEN** a block is generated without a goal deadline
- **THEN** its window describes the planning period and is not labelled a goal-achievement forecast

### Requirement: Goal changes preserve history
The app SHALL allow editing goal distance, finishing duration and deadline while retaining goal history and completed workout records and revising future training only.

#### Scenario: Target changes during a block
- **WHEN** the runner changes a 10 km target to a half-marathon target
- **THEN** completed workouts and reports remain available and the app explains the revised future plan

### Requirement: Block-end reassessment
The app SHALL reassess the goal using actual performance reports at block end and explain when evidence is insufficient, without equating block completion with goal achievement.

#### Scenario: Block ends with incomplete reports
- **WHEN** a block finishes without enough measured performance evidence
- **THEN** the app explains the limitation and offers continuation at the current level without asserting achievement
