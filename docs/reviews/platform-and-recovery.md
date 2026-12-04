# Platform and recovery review

Scope: `168afdb...96a8723`, covering local notifications, state publication, manual backup/import/delete and integrated verification. Standards and Spec were reviewed independently. Earlier adaptive-policy findings were fixed before this baseline.

## Standards

**Documented standards**

- **Private-export guardrail gap:** `DataControls.kt` exports `running-coach-….coach-backup.json`, while `.gitignore` ignored only `*.runner-backup.json`. `AGENTS.md` requires keeping exported runner data outside version control. Add the actual export suffix to the ignore rules. No actual private backup was found committed.

**Judgement call — Duplicated Code with observed validation drift**

- `BackupValidation.kt` deduplicated affected areas using `area.areaKey()`, whereas `TrainingCoach.kt` used `area.trim().lowercase(ROOT)`. Because `areaKey()` also collapses internal whitespace, the workflow permitted flags named `left knee` and `left  knee` but rejected its own exported backup on import.
- Share the existing record-identity normalization between live validation and backup validation, preserving previously valid labels. Keep broader recurrence matching separate. Verify a whitespace-distinct flag round trip.

Standards summary: 1 private-data guardrail gap and 1 duplicated-validation finding. Validation drift was the more important correctness issue at the reviewed commit.

**Resolution:** Both validators now use `areaRecordKey()` for the existing record identity rule, preserving original labels; recurrence continues to use broader matching. The new workflow failed before the fix and passed afterward. The produced backup suffix is ignored, verified with `git check-ignore` on a synthetic filename.

## Spec

One known failure at the fixed checkpoint, with no additional material findings.

- **[P2] Some app-created backups cannot be restored:** the affected-area validation drift described above accepted/exported both `left knee` and `left  knee` but rejected that file on import. This violated “Backup export and import SHALL preserve … unresolved flags” and the accurate round-trip contract. The shared record-key correction and regression address the finding.

No scope-creep finding. The documented API-33-only coverage, injected document-picker results and unavailable physical phone accurately state verification limits.

Spec summary: 1 round-trip finding, corrected. The two axes independently identified the same issue; their findings are retained separately.
