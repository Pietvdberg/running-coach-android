# Workout Experience

## ADDED Requirements

### Requirement: Rolling seven-day detail
Week mode SHALL display detailed workouts from today through six days after today, inclusive, and label the range as the next seven days. It SHALL NOT include earlier workouts or shift the window to calendar-week boundaries. Day and All modes and Monday training reviews SHALL retain their existing meanings. Training-day markers SHALL not duplicate dates shown in detail.

#### Scenario: Sunday across a year boundary
- **WHEN** Week is selected on Sunday 27 December 2026
- **THEN** detailed workouts cover 27 December through 2 January, including Tuesday 29 and Thursday 31 December, while Sunday 3 January remains outside the detailed window
