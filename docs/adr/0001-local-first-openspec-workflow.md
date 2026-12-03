# ADR 0001: Local-first Android app with an OpenSpec workflow

Date: 3 December 2026.

Status: Accepted product constraints and workflow. Native-stack details remain proposed engineering choices in the initial change design.

## Context

The first runner needs an adaptive plan on his Android phone. There is no server available, and the owner explicitly chose phone-only storage, private APK distribution, OpenSpec and a public GitHub repository. The specification's primary test boundary was confirmed.

## Decision

- Store profiles, plans, reports and feedback on the phone and bundle training material for offline planning.
- Use local app notifications only in v1. The earlier SMS requirement is withdrawn; email is also out of scope.
- Keep automatic cloud backup disabled and provide deliberate manual export/import.
- Use Zoned as the initial plan/workout foundation, preserve attribution, pin its revision before import, and implement this app's accepted adaptation policy as explicit overrides.
- Exercise runner-observable application workflows as the primary test boundary, plus a small set of necessary Android integration checks.
- Use OpenSpec's spec-driven schema for proposal, capability specifications, design, tasks, verification and archiving. Keep the unimplemented v1 in an active change.
- Use the public GitHub repository for project artifacts and GitHub Issues for the work queue, with default triage labels and `AGENTS.md` for agent instructions.

## Consequences

Runtime needs no backend or account. A public development repository does not authorize committing actual runner records or secrets. Private APK installation remains the distribution method. Platform notification limits must be reflected in the app rather than hidden behind claims of guaranteed delivery. Provisional training rules and a training-block window must remain distinguishable from validated coaching or a predicted achievement date.
