# UI/UX design interview

Status: discovery in progress. Rounds 1–2 direction is accepted; detailed flows and visual design remain open. Implementation waits for shared-understanding confirmation.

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
| Q5 | Workout-first home with a separate Dashboard destination; navigation destinations hidden in a hamburger menu | No bottom navigation bar. Clarify whether the existing Day/Week/All view controls are also included in “all tabs” |
| Q6 | One short logging screen for now | Future Grafana dashboard noted as an idea; no current integration or external data transfer is authorized |
| Q7 | Target pace, completed distance and effort trends | Target pace derives from the goal; distance period/completeness and effort-trend presentation remain open |
| Q8 | Follow system light/dark mode with a manual override in Settings | Both themes need readable, consistent components |

## Next frontier — round 3

| Question | Decision | Recommendation to discuss | Status |
|---|---|---|---|
| Q9 | Scope of hidden tabs | Hide main destinations; retain a compact Day/Next 7 days/All view selector inside the training plan | Open |
| Q10 | Dashboard reporting period | Last 7 days by default with 7/30/90-day choices; actual recorded distance with missing-measurement context | Open |
| Q11 | Effort-trend presentation | Individual reported RPE points with intended-effort context where available | Open |
| Q12 | Destination after saving a run | Return to Today, show the completed state and an edit action | Open |
| Q13 | Workout instruction detail | Summary followed by expanded warm-up/main/recovery/cooldown instructions and an always-accessible Log run action | Open |

Navigation scope will unlock exact menu entries and selection behavior. Dashboard period/trend decisions will unlock data completeness and empty states. Save destination and workout detail will unlock detailed daily states, interruption handling and alert placement. Onboarding, input controls, accessibility, visual tokens and usability-test criteria remain downstream interview branches.

## Decision log

- Round 1: the owner accepted a full UX/visual redesign with coaching rules preserved, emphasized run comprehension and fast logging, selected a performance-dashboard character, and chose English initially.
- Round 2: the owner chose a workout-first home plus Dashboard in a hamburger menu, confirmed a short logging screen, chose target pace/completed distance/effort trends, and accepted system theming with an override.
- Target pace is recorded in the domain glossary as desired goal pace, separate from prescribed training pace or measured actual pace. Completed distance and effort trend need further display definitions before becoming glossary entries.
- Future Grafana use is deferred. Its purpose, hosting and data-sharing implications remain undefined; existing phone-only constraints continue to apply. Navigation and styling choices so far are reversible and do not warrant an ADR.
- Recommendations in the open frontier are not accepted decisions. The confirmed design will later become an OpenSpec change before implementation.
