# Reporting semantics

A report records actual whole-session distance and elapsed duration, including warm-up, recovery intervals and cooldown. These are optional and remain unknown when omitted. Completion alone supplies no actual pace, distance or effort. Planned intervals are assumed followed unless the runner specifies a deviation; the assumption supplies no measured splits.

Overall RPE is the runner's effort for the entire session on a consistent 1–10 scale: 1–2 very easy, 3–4 easy, 5–6 moderate/hard, 7–8 very hard, 9–10 near-maximal/maximal. Enter it shortly after finishing. Occurrence time, first entry time and edit time are distinct. Edits retain the previous report and its original prescribed workout.

Achievement needs recorded actual distance at least as long as the goal, and actual whole-session elapsed time no greater than the target. A half marathon means exactly 21.0975 km. The app offers confirmation; only the runner's acknowledgement records achievement. Corrections that invalidate the evidence revoke that claim and retain its history. No shorter-run extrapolation or planned interval pace establishes achievement.

Only synthetic report values belong in this repository. Exported real reports remain private.

Flags retain affected area, new/recurring/worsening course, sharp/activity-limiting characteristics and resolution state. Session context distinguishes effort itself, conditions, illness, lack of time and changed workouts. Unexpected effort is not comparable for automatic adjustment until the runner confirms that it reflects effort while following the plan. Unscheduled runs have no invented expected RPE. Skipping keeps the workout identity and any prior report without adding future make-up sessions.

Report submission now reviews feedback atomically with its future prescription changes. Correction workflows re-evaluate the evidence, preserve performed sessions and retain both report and prescription history. See `training-policy.md` for the versioned rules and verification mapping.

A workout with a completed-run report cannot be marked skipped: edit its report instead. This prevents a skipped session and active completed report from contradicting each other. Unreported sessions can be marked skipped without creating a backlog.

Unfinished sessions do not justify increases. After the runner confirms that effort itself explains stopping while attempting the planned session, a qualifying exceptional-effort report can support an easier replacement. Conditions, illness, lack of time and unexplained deviations do not establish that comparison. Suspended prescriptions have no usable expected-effort comparison or assumed interval structure; actual distance/time still independently support runner-confirmed achievement.

## Logging and drafts

Training keeps Log run accessible while the workout scrolls. Whole-session distance, elapsed time and an unrated 1–10 effort slider come first; pain/discomfort and unfinished-session controls are visible, with date/type/deviation details expandable. The slider starts unknown until adjusted and can be cleared.

Intentional Back or menu navigation records a run only when actual distance and every entered value are valid. Otherwise it keeps a draft. Explicit Save completed run can record completion without measurements. Backgrounding, calls/lock and screen restoration only checkpoint drafts. Discard bypasses automatic completion. Editing retains the prior report; retries use a stable report identity.

## Resolve a discomfort alert

On Training, choose **Review / Resolve**, select the named area and review the exact linked reports before **Confirm resolved**. Cancel keeps the flags unchanged. Confirmation marks only the displayed group; other areas and flags added after that selection remain unresolved.

After a newly recorded run, a check-in asks about prior unresolved areas not already addressed in that report. **Still present** updates follow-up status only; **I felt it during this run** explicitly adds new run-specific evidence. **Later** keeps the banner available without repeatedly prompting. Edits and imported backups do not create a backlog of new-run prompts.

The measurements, original entry and prescribed workout are retained, and the previous report is added to edit history. Existing training rules are reevaluated: a remaining acute flag still supports suspension, while unrelated unresolved flags still block increases. Resolution does not force an immediate increase. History → Edit report / follow-up can reopen a flag if needed.
