# Training Dashboard

## ADDED Requirements

### Requirement: Actual performance summary
Dashboard SHALL show current goal target pace and actual recorded completed distance for the last 7 local dates by default, with 30/90-date alternatives. Unknown measurements SHALL remain identifiable and not be replaced by prescribed values.

#### Scenario: Distance-only report
- **WHEN** a completed report has distance but no elapsed time
- **THEN** its distance contributes to recorded kilometres while no average pace is invented

### Requirement: Cross-run distance pace effort plot
The chart SHALL compare actual whole-session distance on X with average whole-session elapsed pace on Y, and show RPE through labelled colour/markers. It SHALL disclose whole-session meaning and SHALL NOT imply within-run samples or achievement prediction.

#### Scenario: Select a point
- **WHEN** a plotted run is selected
- **THEN** its date, type and actual measurements or unknown states are available with access to the report

### Requirement: Missing effort and missing pace
A run with distance/time but no RPE SHALL remain visible with a distinct No RPE recorded label colour and accessible description. Runs without calculable pace SHALL be omitted from plotting with an explanatory count and recovery path.

#### Scenario: No effort measurement
- **WHEN** elapsed time and distance are present but RPE is absent
- **THEN** a neutral labelled point appears without representing effort as zero

### Requirement: Run type filtering
Dashboard SHALL default to all run types and permit intent-based filtering including fartlek, fast and long sessions. Type classification SHALL NOT be inferred solely from actual pace or confer invented expected effort on a manual run.

#### Scenario: Manual classification
- **WHEN** a manual run is assigned a display type
- **THEN** filtering can use it without treating the run as a prescribed comparable workout
