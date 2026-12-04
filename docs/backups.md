# Manual backups and recovery

Settings → Export backup opens Android's document destination picker. Export is an explicit action; the app has no network permission or server. Android automatic backup and device transfer exclude app data. A document provider you choose may store the exported file remotely; that choice belongs to the provider.

The backup is plain UTF-8 JSON, format version 1, with source revision and policy version. It includes precise distances, missing measurements, report and goal history, workout revisions, follow-ups, check-in history, partial run-log drafts, declared run types, decisions and display/theme preferences. Treat it as private runner data. Files above 64 MiB, incompatible versions and malformed or inconsistent nested data are rejected.

To restore after reinstalling, open Settings and choose Import backup, select the file, review the summary and confirm replacement. Import replaces the complete local state rather than merging it. Validation runs before replacement and the confirmation is tied to the selected content. Cancellation or invalid data leaves local records and reminder intentions unchanged. SQLite commits the replacement atomically; reminder reconciliation follows and can be retried if Android scheduling fails. Past reminders and restored new-run check-in popups are not replayed; unresolved flags remain available for review. A backup from an unsupported version needs a compatible app version; there is no automatic migration promise.

Delete all data requires confirmation, clears local runner state, cancels reminders and returns to onboarding. Previously exported copies remain wherever you saved them and must be deleted separately.

Synthetic tests verify record/history round trips (with imported popup delivery suppressed) through export/delete/import, invalid nested input without mutation, confirmation mismatch, restart, retry after reminder failure and the packaged Android exclusions. Android UI tests use real ContentResolver reads/writes and a synthetic Downloads document with injected picker results; they do not automate the system picker's visual interface.
