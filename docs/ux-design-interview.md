# UI/UX design interview

Status: discovery in progress. Rounds 1–6 direction is recorded; detailed flows and visual design remain open. Implementation waits for shared-understanding confirmation.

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
| Q17 | Compact actionable follow-up banner near the workout, plus a post-run popup while prior discomfort remains unresolved | Popup verifies prior discomfort status; round 5 separates status from new-run evidence and confirms grouped resolution and Later |
| Q18 | Goal → Starting level → Days and limits → Plan preview setup | Optional information and beginner-path explanations remain part of the flow |

## Accepted direction — round 5

| Question | Accepted decision | Consequences / open detail |
|---|---|---|
| Q19 | Still present keeps prior flags open; new-run evidence requires explicit confirmation that discomfort affected that run | A repeated check-in alone cannot manufacture recurrence evidence |
| Q20 | Group by affected area, show the linked reports and explicitly confirm resolving the selected group | Other areas stay unchanged; historical reports/revisions are preserved |
| Q21 | Save the run first; allow Later; prompt once for earlier unresolved areas not already addressed in the new report | No repeated prompt after edits/import/retries; Later leaves flags active |
| Q22 | Save if all required fields are filled, otherwise retain a draft | Round 6 selects distance as required and leaving the screen as the save trigger; scope of the distance rule and interruption handling still need clarification |
| Q23 | Rest-day Training shows Rest day, next training date and Log an unscheduled run | No fictitious prescription is created for the rest day |

## Accepted direction — round 6

| Question | Accepted decision | Consequences / open detail |
|---|---|---|
| Q24 | Distance is required | Elapsed time and RPE are not made required. Clarify whether distance is required only for automatic completion or also for explicit completion; legacy completion-only records remain valid |
| Q25 | Save when leaving the logging screen | No automatic commit merely because the last field was entered. Clarify app backgrounding/lock/call interruptions separately |
| Q26 | Default to all runs, with filtering by type such as fartlek, fast and long | Type vocabulary and manual-run classification remain open; current broad QUALITY kind does not distinguish every requested filter |
| Q27 | Keep pace points with missing RPE, using a distinct No RPE recorded label colour | Unknown effort is not zero; a pace point still requires actual distance and elapsed time |
| Q28 | Use the supplied light pale-blue/strong-blue and dark orange/slate references; choose contrasting text | Candidate samples, pairwise contrast calculations and neutral missing-RPE colours are in ux-theme-palette.md |

## Next frontier — round 7

| Question | Decision | Recommendation to discuss | Status |
|---|---|---|---|
| Q29 | Scope of required distance | Require positive actual distance for auto-completion; retain explicit completion with unknown measurements as previously agreed | Open |
| Q30 | Background/lock/call handling | Keep a draft during interruptions; auto-completion applies to intentional exit via Back/navigation | Open |
| Q31 | Meaning of fast and filter classification | Use declared workout intent, not an actual-speed threshold; retain distinct fartlek/long categories and permit explicit type for manual runs | Open |
| Q32 | Final menu contents | Training, Dashboard, Run history, Goal & training, Settings; view/theme/reminders/data/Test/Admin within Settings | Open |

Distance is needed to prevent untouched prefilled forms from auto-completing, but its scope must be reconciled with earlier explicit completion-only support. A distance-only completed report contributes recorded kilometres; without elapsed time it has no derived pace, and existing detailed-feedback gates remain unchanged. Other entered fields must still validate before committing. Navigation, failure/recovery states, accessibility and final usability criteria remain downstream interview branches.

## Decision log

- Round 1: the owner accepted a full UX/visual redesign with coaching rules preserved, emphasized run comprehension and fast logging, selected a performance-dashboard character, and chose English initially.
- Round 2: the owner chose a workout-first home plus Dashboard in a hamburger menu, confirmed a short logging screen, chose target pace/completed distance/effort trends, and accepted system theming with an override.
- Round 3: view-range selection belongs in Settings; analytics use 7/30/90-day periods; the owner requested an RPE/pace/distance plot, accepted return-to-Today after saving, and accepted full workout instructions with a persistent Log run action.
- Round 4: the owner confirmed the cross-run distance/pace/RPE chart and Training home behavior, chose a slider for RPE, accepted the banner and added a post-run discomfort-status popup, and accepted stepped setup.
- Target pace is desired goal pace. Completed distance uses recorded actual distance. Recorded average pace is total actual elapsed duration divided by actual distance, including the whole session. These resolved meanings are in the glossary.
- Round 5: the owner accepted status-only check-ins unless new-run discomfort is explicitly reported, grouped resolution with linked-report confirmation, postponable/deduplicated post-run prompts and rest-day logging. He requested conditional automatic completed-save versus draft; its eligibility/trigger remain open.
- The follow-up evidence boundary is recorded in ADR 0002 because conflating status check-ins with new report evidence would change historical recurrence meaning. Grouped resolution is explicit, never inferred from dismissal or silence.
- Round 6: the owner selected required distance, save on leaving the screen, default-all type filters, a distinct No RPE recorded label colour and two supplied theme palettes. Required-distance scope and background interruption behavior are not silently assumed.
- The current model has broad WALK_RUN/EASY/LONG_RUN/QUALITY categories; source templates further identify fartlek/tempo. Manual reports currently lack a declared type. The requested filter vocabulary needs a user decision rather than inferred classification from actual speed.
- The palette study uses approximate photo samples and computes contrasting text pairs; the chosen colour families and text-selection delegation are accepted, while detailed component application remains a later design step.
- Existing reporting stores whole-session distance, total elapsed time and one overall RPE. No per-kilometre RPE or pace samples are part of the current contract. A within-run graph would require a separately agreed data-capture change; no such change is accepted yet.
- Future Grafana use is deferred. Its purpose, hosting and data-sharing implications remain undefined; existing phone-only constraints continue to apply. Navigation and styling choices so far are reversible and do not warrant an ADR.
- Recommendations in the open frontier are not accepted decisions. The confirmed design will later become an OpenSpec change before implementation.
