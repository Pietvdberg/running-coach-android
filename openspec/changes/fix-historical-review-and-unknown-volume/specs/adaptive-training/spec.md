# Adaptive Training

## ADDED Requirements

### Requirement: Stable historical completion basis
Each weekly review SHALL retain the schedule basis for its reviewed week, including missed/skipped assignments. Moves after a scheduled day SHALL NOT shrink that historical denominator or create progression eligibility without new qualifying reports. Legitimate withdrawals before the scheduled day SHALL use the revised schedule. Late actual reports SHALL remain eligible evidence under the existing rules.

#### Scenario: Missed Sunday moved after review
- **WHEN** two of three sessions have qualifying reports and a missed Sunday plus an upcoming Sunday are moved into later weeks on Monday
- **THEN** the original reviewed denominator remains three and the unchanged reports do not produce an increase

#### Scenario: First review after a missed session moves
- **WHEN** the missed workout is moved before the first catch-up review executes
- **THEN** the past assignment remains in the historical schedule basis

#### Scenario: Advance schedule change
- **WHEN** a future session is deliberately moved before its scheduled day
- **THEN** that withdrawal may revise the not-yet-completed week's schedule basis

### Requirement: Compatible historical schedule recovery
Compatible older state/backup data without schedule snapshots SHALL recover past assignments from retained revision history and persist the recovered basis without resetting runner data.

#### Scenario: Snapshot round trip
- **WHEN** a reviewed state is restarted or exported/imported
- **THEN** the frozen historical basis and feedback eligibility remain intact without duplicate progression
