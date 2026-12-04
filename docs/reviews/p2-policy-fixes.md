# P2 policy fixes review

Scope: `cadc424...bc264d6`, issue #4 and `fix-historical-review-and-unknown-volume`. Independent reviewers checked the two fixes requested after the full-main review.

## Standards

No findings. The changes follow the documented workflow boundary and historical-prescription separation. The default-empty snapshot supports older data, import validation reuses the existing workout validator, and regression tests exercise runner workflows. No actionable Fowler-baseline smells were introduced.

The previously reported validation-duplication judgment call remains outside this authorized scope.

Standards summary: 0 new findings.

## Spec

No findings. Unknown weekly volume selects walk/run while retaining supplied performance and null volume. Weekly reviews persist their historical schedule basis, with revision-history recovery for first catch-up reviews and older records without snapshots, including weeks emptied by later moves.

Completion and effort evidence use current reports and statuses, so late feedback remains usable. Advance withdrawals are excluded from recovered missed assignments. Backup validation checks snapshot identities, workout validity, block references and reviewed-week membership.

No scope creep identified. This was an independent read-only review; execution evidence is in `../verification.md`.

Spec summary: 0 findings; both P2 findings addressed.
