# Running Coach Android

## Agent skills

### Issue tracker

Use GitHub Issues in `Pietvdberg/running-coach-android` for the work queue. Read `docs/agents/issue-tracker.md` before publishing a specification, updating an issue, or creating tickets.

### Triage labels

Use the default five-role vocabulary in `docs/agents/triage-labels.md` when triaging or publishing work.

### Domain docs

Read `CONTEXT.md` and relevant ADRs before changing domain behaviour. Follow `docs/agents/domain.md` for the single-context layout.

## OpenSpec

Use OpenSpec for proposals, requirements, design, tasks, validation, and archiving. Read `openspec/config.yaml` before drafting or applying a change. Consult `docs/specification.md` and `docs/decisions.md` for the confirmed v1 scope and its provenance. Change specifications describe proposed behaviour until implementation is verified and archived.

## Verification

For test selection, coverage reporting, screenshot recording/comparison or Waydroid runs, read `docs/testing.md` before changing the test infrastructure.

Exercise runner-observable workflows through the application boundary. Supplement them with Android integration checks for persistence, notifications and backup controls. Read the active change's design and tasks for acceptance details.

Keep production runner records, credentials, signing keys, build outputs, and local machine settings out of version control. Preserve attribution when importing Zoned material.
