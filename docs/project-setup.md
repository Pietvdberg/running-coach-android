# Project Setup Record

Date: 3 December 2026.

## Confirmed setup

- Public repository: `Pietvdberg/running-coach-android`.
- GitHub Issues with the default five-role triage vocabulary; specifications use `ready-for-agent`.
- `AGENTS.md` and single-context glossary/ADR conventions.
- OpenSpec 2.1.0, spec-driven schema, project-scoped Codex workflows.
- Initial active change: `build-running-coach-v1` with proposal, five capability specifications, design and unchecked implementation tasks.
- Principal verification boundary: runner-facing application workflows, supplemented by necessary Android platform checks.

The original local Markdown tracker proposal was accepted before the owner explicitly requested public GitHub recording. GitHub Issues is now the sole work queue. The original product specification is preserved in `specification.md`, and interview decisions including superseded choices are preserved in `decisions.md`.

## Validation and development status

The setup uses the official OpenSpec CLI to check the resolved project root, inspect artifact instructions/status and validate the planning artifacts. GitHub Actions repeats strict OpenSpec validation for pushes and pull requests with the same pinned CLI version.

No Android application code, runner database or APK exists at this stage. All tasks in the initial change remain unchecked. Source material from Zoned is selected conceptually but is not yet imported; pinning and source conformance verification are explicit implementation tasks.

## Agent workflow

Read `AGENTS.md`, the current OpenSpec configuration and relevant requirements before work. Use OpenSpec's apply workflow only when implementation is explicitly requested. Record decisions and task completion in Git rather than leaving them solely in chat. Preserve the distinction between planning completion and delivered app behaviour.

The public repository contains project documentation and synthetic examples, not actual runner records, exported backups, credentials, signing keys or private account details.
