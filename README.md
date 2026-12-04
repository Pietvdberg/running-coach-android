# Running Coach Android

An offline Android running coach for goals at **5 km, 10 km, and half marathon**. Plans begin with Zoned training material and adapt to the runner's availability, reported performance, overall session RPE, and contextual feedback.

**Project state:** the working native prototype includes workout-first Training, hamburger navigation, stepped setup, short logging with recoverable drafts, an actual-only performance Dashboard, grouped discomfort follow-ups and paired light/dark themes. Zoned-based planning, explainable adaptation, constrained moves, local reminders and manual backup/import remain offline. Local verification passes **57 core workflows and one Android-module input test**. All **24 Android tests**, including **200 visual comparisons**, pass on Waydroid API33, plus a separate denied-notification check. The training policy is provisional; the recipient's physical phone has not been tested. See [verification evidence](docs/verification.md) for precise coverage and limitations.

## Product

- Goal finishing time and optional deadline; unknown fitness starts with walk/run training.
- Daily workout instructions, local notification reminders, and configurable plan detail.
- Short run reporting, intentional-exit save with distance, interruption-safe drafts, optional explicit completion-only reports, and explainable provisional adaptation rules.
- Phone-only data, manual backup/import, and no accounts, backend, AI, GPS, email or SMS in v1.
- Private APK distribution even though the development repository is public.

## Start here

- [Complete v1 specification](docs/specification.md): 61 user stories, accepted rules and acceptance scenarios.
- [Decision record](docs/decisions.md): interview decisions and superseded scope.
- [Domain glossary](CONTEXT.md).
- [Architecture and workflow decisions](docs/adr/0001-local-first-openspec-workflow.md).
- [OpenSpec proposal](openspec/changes/build-running-coach-v1/proposal.md), [design](openspec/changes/build-running-coach-v1/design.md), [requirements](openspec/changes/build-running-coach-v1/specs), and [implementation tasks](openspec/changes/build-running-coach-v1/tasks.md).
- [GitHub Issues](https://github.com/Pietvdberg/running-coach-android/issues): work queue and specification issue.
- [Build and development](docs/development.md), [private APK updates](docs/private-apk.md).
- [Testing strategy, coverage and screenshot references](docs/testing.md), [setup analysis](docs/testing-analysis.md).
- [Interactive Test / Admin mode and starting level](docs/test-environment.md).
- [Reminders](docs/notifications.md), [backup and recovery](docs/backups.md).
- [Project setup record](docs/project-setup.md).

## UI/UX redesign

The [confirmed UX specification](docs/ux-specification.md) and [OpenSpec change](openspec/changes/redesign-runner-ui-ux) govern the workout-first redesign: hamburger navigation, stepped setup, short logging with recoverable drafts, discomfort check-ins, actual-only Dashboard and paired themes. Implementation and verification are complete; the change remains unarchived for owner review.

## OpenSpec workflow

Use OpenSpec **2.1.0**, which initialized this repository. Installation options are in the [official OpenSpec documentation](https://github.com/Fission-AI/OpenSpec#installation).

```sh
openspec --version
openspec list
openspec status --change build-running-coach-v1
openspec validate build-running-coach-v1 --strict --no-interactive
```

Codex workflows are committed under `.agents/skills/`. In Codex, invoke `$openspec-apply-change` when explicitly ready to implement `build-running-coach-v1`. Keep task completion and requirements synchronized with implementation; archive only after verification. Main specifications are intentionally empty until the first implementation is complete and its change is archived.

The initial change is a plan for the whole v1, ordered in increments. Begin with the first unchecked task; do not mark later tasks complete merely because planning files exist.

## Training sources

[Zoned](https://github.com/alarboulletmarin/zoned) is the selected training foundation. Its code is MIT-licensed; its workout/plan data is CC BY 4.0 with attribution. The selected workout subset and notices are pinned, and the native pace model matches the source reference fixture. See [integration details](docs/zoned-integration.md) for native recipe selection and deliberate source differences.

The app's adaptation thresholds are provisional prototype rules, not validated coaching thresholds. A block completion date is not a predicted goal-achievement date. See the specification for the complete policy.

## Public repository hygiene

Commit source, specifications, decisions and verification evidence. Use synthetic fixtures in tests. Keep actual runner records, exported backups, credentials, signing keys and machine-specific settings private. Select a project-wide license before distributing original app code; this setup does not choose one on the owner's behalf. Generated OpenSpec workflows retain their upstream license metadata.
