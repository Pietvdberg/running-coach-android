# Local Data

## ADDED Requirements

### Requirement: Compatible UX-state persistence
Drafts, check-in episodes and any new classification/preferences SHALL remain on-device, preserve existing records through supported migration, and participate in deliberate versioned backup/replacement/delete behavior. Automatic external transfer SHALL remain disabled.

#### Scenario: Upgrade and restore
- **WHEN** existing records or an older supported backup lack the new optional UX state
- **THEN** they remain usable with compatible defaults and their unknown measurements/history are preserved

### Requirement: Real and test isolation
The redesigned flows and persistent UX state SHALL remain isolated between real and Test/Admin environments. Real notification navigation SHALL select real data, while test mode SHALL send no real reminders.

#### Scenario: Resume a test draft
- **WHEN** a draft is resumed in Test/Admin
- **THEN** real runner data and real draft state remain unchanged
