# UI/UX design interview

Status: discovery in progress. Rounds 1–4 direction is accepted; detailed flows and visual design remain open. Implementation waits for shared-understanding confirmation.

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
| Q3 | Performance dashboard | Replaces the proposed calm-coach direction; later answers establish workout-first home plus a separate analytics destination |
| Q4 | English initially | User-facing prototype copy will be English |

## Accepted direction — round 2

| Question | Accepted decision | Consequences / open detail |
|---|---|---|
| Q5 | Workout-first home with a separate Dashboard destination; navigation destinations hidden in a hamburger menu | No bottom navigation bar. Round 3 clarifies that view controls belong in Settings rather than the main screen |
| Q6 | One short logging screen for now | Future Grafana dashboard noted as an idea; no current integration or external data transfer is authorized |
| Q7 | Target pace, completed distance and effort trends | Target pace derives from the goal; rounds 3–4 establish reporting periods and the cross-run chart |
| Q8 | Follow system light/dark mode with a manual override in Settings | Both themes need readable, consistent components |

## Accepted direction — round 3

| Question | Accepted decision | Consequences / open detail |
|---|---|---|
| Q9 | Hamburger handles screen navigation; Today/Week/All display selection moves to Settings | No view toggle on the main training screen; round 4 assigns this preference to the Training home |
| Q10 | Last 7 days by default, with 7/30/90-day choices | Completed distance uses recorded actual kilometres, with missing-distance context |
| Q11 | Plot RPE in relation to pace over distance | This replaces the proposed RPE-by-run presentation; round 4 confirms a cross-run distance/average-pace/RPE chart |
| Q12 | Saving returns to Today with completed state, saved confirmation and Edit log | Round 4 translates Today into focusing today’s run on the Training home |
| Q13 | Workout summary followed by the full workout sequence; Log run remains accessible while scrolling | Summary includes run type, total planned time and intended effort |

## Accepted direction — round 4

| Question | Accepted decision | Consequences / open detail |
|---|---|---|
| Q14 | Compare completed runs: distance on X, whole-session average elapsed pace on Y, RPE shown by labelled colour/markers | Uses existing whole-session data; no within-run curves or new tracking capability |
| Q15 | One Training home follows the Settings range, defaults to Today, and focuses today's run after saving | Preserves the selected range while returning focus to the saved run |
| Q16 | RPE slider | Replaces the proposed numbered buttons. Existing optional-reporting semantics still require unknown effort to remain unknown when no value is entered |
| Q17 | Compact actionable follow-up banner near the workout, plus a post-run popup while prior discomfort remains unresolved | Popup verifies whether discomfort is still present; resolution scope, evidence semantics and dismissal behavior remain open |
| Q18 | Goal → Starting level → Days and limits → Plan preview setup | Optional information and beginner-path explanations remain part of the flow |

## Next frontier — round 5

| Question | Decision | Recommendation to discuss | Status |
|---|---|---|---|
| Q19 | Meaning of Still present in the popup | Keep prior flags open; only count new-run discomfort when explicitly reported as affecting that run | Open |
| Q20 | Scope of a Resolved answer | Group by affected area, show the linked reports and explicitly confirm which flags are being resolved | Open |
| Q21 | Popup interruption and repeat behavior | Save the run first; allow Later; prompt once for prior unresolved areas not already addressed in the new report, not after edits/import/retries | Open |
| Q22 | Leaving an unfinished log | Keep a local draft, resume it on the next Log run, and provide explicit Discard; no completion until Save | Open |
| Q23 | Rest-day Training state | Show Rest day and next training date, with an unscheduled-log action | Open |

The follow-up questions distinguish current-status acknowledgement from new run evidence and from resolution of historical flags. Their answers will unlock exact prompts, follow-up sequencing and any consequential domain/data decisions. Draft and rest-day decisions will unlock interrupted/empty daily states. Chart filtering/missing-data states, visual tokens, accessibility and usability-test criteria remain downstream interview branches.

## Decision log

- Round 1: the owner accepted a full UX/visual redesign with coaching rules preserved, emphasized run comprehension and fast logging, selected a performance-dashboard character, and chose English initially.
- Round 2: the owner chose a workout-first home plus Dashboard in a hamburger menu, confirmed a short logging screen, chose target pace/completed distance/effort trends, and accepted system theming with an override.
- Round 3: view-range selection belongs in Settings; analytics use 7/30/90-day periods; the owner requested an RPE/pace/distance plot, accepted return-to-Today after saving, and accepted full workout instructions with a persistent Log run action.
- Round 4: the owner confirmed the cross-run distance/pace/RPE chart and Training home behavior, chose a slider for RPE, accepted the banner and added a post-run discomfort-status popup, and accepted stepped setup.
- Target pace is desired goal pace. Completed distance uses recorded actual distance. Recorded average pace is total actual elapsed duration divided by actual distance, including the whole session. These resolved meanings are in the glossary.
- The new post-run discomfort popup is accepted as a UX requirement, but it does not yet authorize automatic new pain evidence or bulk resolution. The existing per-report resolution behavior remains the baseline until the owner settles the new popup semantics.
- Existing reporting stores whole-session distance, total elapsed time and one overall RPE. No per-kilometre RPE or pace samples are part of the current contract. A within-run graph would require a separately agreed data-capture change; no such change is accepted yet.
- Future Grafana use is deferred. Its purpose, hosting and data-sharing implications remain undefined; existing phone-only constraints continue to apply. Navigation and styling choices so far are reversible and do not warrant an ADR.
- Recommendations in the open frontier are not accepted decisions. The confirmed design will later become an OpenSpec change before implementation.
