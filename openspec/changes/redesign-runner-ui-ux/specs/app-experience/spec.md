# App Experience

## ADDED Requirements

### Requirement: Hamburger screen navigation
The app SHALL use a hamburger menu for primary screen destinations, provide a separate Dashboard, and retain visible Back navigation in nested flows. It SHALL NOT add a bottom navigation bar.

#### Scenario: Reach performance information
- **WHEN** the runner opens Dashboard from the menu
- **THEN** performance information appears without replacing the workout-first Training destination

### Requirement: Focused setup and preview
Setup SHALL use Goal, Starting level, Days and limits, and Plan preview steps, retaining existing optional-input, beginner and availability rules. Preview SHALL NOT create duplicate blocks or imply goal achievement.

#### Scenario: Review setup before creation
- **WHEN** the runner edits an earlier step from the preview
- **THEN** input remains available and no additional training block is committed

### Requirement: System-based paired themes
The app SHALL follow system light/dark mode with a Settings override, use the owner's blue light and orange/slate dark colour families, and choose contrasting text for each surface.

#### Scenario: Change appearance
- **WHEN** the runner selects a theme override and restarts
- **THEN** the chosen appearance remains and content/actions stay readable

### Requirement: Accessible and recoverable states
The UI SHALL support scalable text, meaningful screen-reader interaction and at least 48dp touch targets. Saved, draft, invalid, missing, empty and failed operations SHALL have distinct messages and recovery actions.

#### Scenario: Save failure
- **WHEN** report persistence fails
- **THEN** the app retains input, does not claim success and offers retry or recovery
