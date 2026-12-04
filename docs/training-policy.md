# Provisional training policy — prototype-1

This table is the reviewable implementation contract for the accepted rules. It is not a validated coaching policy. Implementation progress remains in OpenSpec; this document alone does not mean all rules run in the app.

| Decision | Required evidence | Result |
|---|---|---|
| Minimum weekly feedback | At least two reports in the Monday–Sunday week with actual distance, elapsed time and overall RPE; comparable prescription and answered unexpected-effort context | Necessary for an increase, never sufficient alone |
| Completion gate | At least 80% of that week's scheduled workouts explicitly completed | Two of three (66.7%) cannot increase; three of three can pass this gate |
| Expected versus actual effort | Use the expected overall-session RPE stored with the reported prescription; no invented range for manual runs or changed sessions | Compare each report with its own expected upper bound |
| Increases | All gates pass, effort within/below expected, no unresolved discomfort or unanswered unexpected-effort follow-up | Monday review can raise total prescribed duration by at most 5%; pace and frequency stay unchanged |
| Exceptional effort | RPE 9–10 AND at least two above expected upper bound; runner confirms effort itself while following the plan | Next demanding workout becomes easy and 20% shorter; rest dates retained |
| Repeated unexpected effort | Two of last three comparable reports at least two above their expected upper bounds; at least three comparable reports exist | Coming-week duration is 10% lower, instead of an increase |
| Isolated mild discomfort | One non-acute report; affected area/course follow-up captured | No reduction solely from this flag; unresolved follow-up blocks increases |
| Same-area recurrence | Two distinct session reports affecting the same area within 14 days | Ask follow-up and propose an easier week; await the runner's answer before changing load |
| Acute discomfort | One unresolved sharp, worsening or activity-limiting flag | Suspend demanding workouts and increases pending follow-up; no automatic weekly clearance |
| Insufficient information | Missing measurements, unknown expectation, unexplained deviation, or too few reports | Maintain level and request feedback; completion history remains valid |
| Competing actions | Pain restrictions, then reductions, then maintenance, then increases | Select the highest-priority applicable action; percentage reductions never stack |
| Report correction/retry | Re-evaluate the evidence against retained original prescriptions | Change future instructions only, retain history, and avoid repeated percentage compounding |

## Expected overall-session RPE mapping

These mappings are app-owned provisional settings, not claims that a Zoned pace zone equals an overall-session RPE. They refer to the full workout including warm-up, recovery and cooldown.

| Imported recipe | Expected overall RPE |
|---|---|
| REC-002 walk/run introduction | 2–4 |
| REC-001 recovery / END-013 easy | 3–4 |
| LR-014 / LR-013 longer run | 3–5 |
| FAR-010 introductory fartlek | 6–8 |
| TMP-002 (bundled but not currently generated) | Unmapped: cannot justify effort-based increases |

Changed workout structure, unfinished sessions and conditions/illness/time explanations are not automatically comparable. Manual runs have no presumed prescription. Area comparison normalizes case and surrounding whitespace; the runner must distinguish left/right and use consistent area names. The app does not infer a diagnosis or merge unrelated areas.

## Worked examples to verify

1. A 120-minute week with three completed sessions, three detailed comparable reports within expectations and no flags can become at most 126 minutes. An easy isolated run does not increase training immediately.
2. Three completions but only one full report maintain 120 minutes and ask for feedback.
3. Two detailed completions out of three scheduled sessions maintain 120 minutes because completion is below 80%.
4. RPE 8 against expected 6–8 does not count as unexpectedly hard.
5. RPE 9 against expected 3–4 first asks context. Confirmed effort changes the next demanding 40-minute session to 32 minutes easy. Heat or changed intervals do not establish the same comparison.
6. Comparable RPE 6, 4 and 7 against upper bounds of 4 establish two unexpectedly hard reports out of three. A maintained 120-minute coming week becomes 108 minutes; another applicable percentage reduction does not reduce it again.
7. One mild left-knee flag leaves duration unchanged and blocks increases while unresolved. Two separate left-knee reports within ten days prompt follow-up and an easier-week proposal; a right-shoulder report is not a second knee report.
8. A single unresolved worsening, sharp or activity-limiting flag suspends demanding workouts. Monday does not clear it.
9. Reprocessing an unchanged report or weekly review produces no duplicate decision or additional reduction. Editing away the evidence re-evaluates future consequences while performed prescriptions remain in history.

The block end prompts reassessment using actual reports. Insufficient evidence offers continuation at the current level and does not label the block end as goal achievement.
