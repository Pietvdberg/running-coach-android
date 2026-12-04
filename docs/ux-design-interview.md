# UI/UX design interview

Status: discovery in progress. Rounds 1–3 direction is accepted; detailed flows and visual design remain open. Implementation waits for shared-understanding confirmation.

## Request and reference

On 4 December 2026 the owner requested a UI/UX design discussion using grill-with-docs, inspired by [Third Rock Techkno's mobile UI/UX practices](https://www.thirdrocktechkno.com/blog/mobile-app-ui-ux-design-best-practices/).

Candidate principles from the reference: clear primary actions, progressive disclosure, predictable Android navigation, accessible controls and purposeful feedback. These guide questions; they do not prescribe a layout or override the product's confirmed requirements.

## Existing context

- The first runner is the owner's brother; the app is an offline Android running coach distributed privately.
- Existing workflows cover setup, today's training, the next seven days/all-known training, run reports, progress/reviews, discomfort follow-up, reminders and manual data controls.
- The owner previously found Back navigation, starting-level input and discomfort resolution difficult to discover. Week now explicitly means today through today+6.
- Existing constraints and domain language remain in `specification.md`, `decisions.md` and the root glossary. The current prototype is a starting point for the interview, not a UX layout constraint.
- Read-only inventory: the current home places goal/settings controls above a scrolling block summary and review/follow-up cards, with workouts below them. There is no persistent bottom navigation. Reports use one long form and saving sends the runner to History.
- History combines run logs, scheduled sessions, prescription changes and review history. Settings combines reminders, test mode, data controls and policy explanations. These are observed arrangements, not accepted redesign choices.
- The current theme is light-only. Android accessibility, empty/error states, reporting effort and navigation discoverability need explicit treatment in later rounds. No real runner records or screenshots were accessed.

## Accepted direction — round 1

| Question | Accepted decision | Consequences / open detail |
|---|---|---|
| Q1 | Redesign navigation, screen hierarchy, forms and visual design together while preserving agreed coaching behavior | Screen structure and interaction patterns can change |
| Q2 | Prioritize understanding the prescribed run and logging it as quickly as possible | Workout comprehension and report-entry friction are the main usability goals |
| Q3 | Performance dashboard | Replaces the proposed calm-coach direction; clarify data-led styling versus analytics-heavy home content |
| Q4 | English initially | User-facing prototype copy will be English |

## Accepted direction — round 2

| Question | Accepted decision | Consequences / open detail |
|---|---|---|
| Q5 | Workout-first home with a separate Dashboard destination; navigation destinations hidden in a hamburger menu | No bottom navigation bar. Round 3 clarifies that view controls belong in Settings rather than the main screen |
| Q6 | One short logging screen for now | Future Grafana dashboard noted as an idea; no current integration or external data transfer is authorized |
| Q7 | Target pace, completed distance and effort trends | Target pace derives from the goal; distance period/completeness and effort-trend presentation remain open |
| Q8 | Follow system light/dark mode with a manual override in Settings | Both themes need readable, consistent components |

## Accepted direction — round 3

| Question | Accepted decision | Consequences / open detail |
|---|---|---|
| Q9 | Hamburger handles screen navigation; Today/Week/All display selection moves to Settings | No view toggle on the main training screen. Which training screen the preference controls remains to be clarified |
| Q10 | Last 7 days by default, with 7/30/90-day choices | Completed distance uses recorded actual kilometres, with missing-distance context |
| Q11 | Plot RPE in relation to pace over distance | This replaces the proposed RPE-by-run presentation; graph axes, run comparison versus within-run curve, and data requirements remain open |
| Q12 | Saving returns to Today with completed state, saved confirmation and Edit log | Translate this into the final home/navigation structure |
| Q13 | Workout summary followed by the full workout sequence; Log run remains accessible while scrolling | Summary includes run type, total planned time and intended effort |

## Next frontier — round 4

| Question | Decision | Recommendation to discuss | Status |
|---|---|---|---|
| Q14 | Meaning of RPE/pace/distance plot | Compare completed runs: distance on X, whole-session average elapsed pace on Y, RPE represented with labelled colour/markers | Open |
| Q15 | Scope of training-view preference | One Training home obeys the Settings range, defaults to Today, and focuses today's run after saving | Open |
| Q16 | RPE entry control | Tappable 1–10 choices with no preselected effort and a concise explanation | Open |
| Q17 | Follow-up visibility | Compact actionable alert near the workout; suspended training is clearly identified, with detailed follow-up on demand | Open |
| Q18 | Setup flow | Focused Goal → Starting level → Days and limits steps, followed by a plan preview | Open |

Graph semantics will unlock comparisons, filters and chart empty/missing-data states. Home scope will unlock final menu labels and training ordering. RPE controls, follow-up placement and setup choice will unlock detailed forms, interrupted edits and actionable error states. Visual tokens, accessibility and usability-test criteria remain downstream interview branches.

## Decision log

- Round 1: the owner accepted a full UX/visual redesign with coaching rules preserved, emphasized run comprehension and fast logging, selected a performance-dashboard character, and chose English initially.
- Round 2: the owner chose a workout-first home plus Dashboard in a hamburger menu, confirmed a short logging screen, chose target pace/completed distance/effort trends, and accepted system theming with an override.
- Round 3: view-range selection belongs in Settings; analytics use 7/30/90-day periods; the owner requested an RPE/pace/distance plot, accepted return-to-Today after saving, and accepted full workout instructions with a persistent Log run action.
- Target pace is recorded in the domain glossary as desired goal pace. Completed distance is recorded as actual measured distance in the selected period, excluding inferred values for unmeasured completions. Effort-chart semantics remain unresolved.
- Existing reporting stores whole-session distance, total elapsed time and one overall RPE. No per-kilometre RPE or pace samples are part of the current contract. A within-run graph would require a separately agreed data-capture change; no such change is accepted yet.
- Future Grafana use is deferred. Its purpose, hosting and data-sharing implications remain undefined; existing phone-only constraints continue to apply. Navigation and styling choices so far are reversible and do not warrant an ADR.
- Recommendations in the open frontier are not accepted decisions. The confirmed design will later become an OpenSpec change before implementation.
