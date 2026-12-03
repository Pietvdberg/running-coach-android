# Local Data

## Purpose

Keep the runner's profile, training and feedback under on-device control while allowing deliberate portable backups and reliable recovery or deletion.

## ADDED Requirements

### Requirement: Offline operation and local storage
The app SHALL persist profile, availability, goal history, workout prescriptions, report revisions, follow-ups, reviews and preferences on-device and support core workflows without a backend, account or network connection.

#### Scenario: Offline restart
- **WHEN** the runner restarts the app with no connection
- **THEN** saved goals, plan, history, unresolved follow-ups and settings remain available and core workflows continue

### Requirement: No automatic external data transfer
The app SHALL exclude its data from automatic cloud backup and automatic platform transfer mechanisms incompatible with manual-only backup, and SHALL NOT upload runner records, telemetry or reports.

#### Scenario: Platform backup enabled on phone
- **WHEN** the phone performs an automatic cloud backup
- **THEN** the app's private runner database and settings are excluded by its backup configuration

### Requirement: Portable manual export
The app SHALL offer an explicitly initiated, versioned backup of history, active training, goals, settings, follow-up state and policy/source provenance to a destination selected by the runner.

#### Scenario: Deliberate backup
- **WHEN** the runner exports a backup and chooses a destination
- **THEN** the resulting file contains the data necessary to reconstruct the active state without an automatic app upload

### Requirement: Validated replacement import
The app SHALL validate the whole backup before offering replacement, clearly confirm replacement of current data, and commit a valid import atomically. Invalid or incompatible files SHALL leave existing state unchanged.

#### Scenario: Invalid backup
- **WHEN** the runner selects a malformed or incompatible backup
- **THEN** the app explains the failure and leaves current training, history and reminders intact

#### Scenario: Successful replacement
- **WHEN** the runner confirms importing a compatible backup
- **THEN** the app replaces state consistently and reconstructs upcoming reminders without retaining stale operating-system alarm identifiers

### Requirement: Accurate backup round trip
Backup export and import SHALL preserve full-precision goal distances, record identities, original and edit timestamps, missing measurements, historical prescriptions, unresolved flags, display/reminder preferences and policy versions.

#### Scenario: Half marathon and unresolved flag
- **WHEN** a backup with a half-marathon goal and unresolved discomfort follow-up is exported and imported
- **THEN** the 21.0975 km distance and unresolved state remain intact

### Requirement: Confirmed deletion
The app SHALL offer delete-all with confirmation, remove local runner state and pending reminders, return to onboarding, and explain that previously exported copies remain at their chosen destinations.

#### Scenario: Delete all confirmed
- **WHEN** the runner confirms deletion
- **THEN** local profile, plans, reports and settings are cleared, reminders are cancelled, and onboarding is shown without claiming external copies were erased

### Requirement: Reliable local changes
The app SHALL make related state changes atomic, retain explanatory history and stable identities, and prevent duplicate submissions or retries from creating duplicate records or compounded adjustments.

#### Scenario: Retry after interruption
- **WHEN** report submission is retried after an interruption
- **THEN** the runner sees one report and one coherent plan revision rather than duplicate effects

### Requirement: Public development and private runtime data
Project records and synthetic verification fixtures SHALL be suitable for the public repository, while actual runner records, exported backups, credentials, signing keys and machine-specific settings SHALL remain outside version control.

#### Scenario: Private APK development
- **WHEN** project source and verification artifacts are published
- **THEN** the repository records the implementation without including actual runner exports or signing material
