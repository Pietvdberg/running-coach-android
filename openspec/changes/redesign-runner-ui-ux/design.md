# Design

## Context

UX interview A1–A28 selected a workout-first home, hidden screen navigation, short logging, a dedicated performance view and paired colour references. The full contract is `docs/ux-specification.md`; this change does not implement it yet.

## Goals / Non-Goals

Goals: quickly understand a run, record actuals with reliable save/draft feedback, discover follow-up, and inspect truthful performance data. Preserve existing local data and coaching rules. Non-goals: GPS, within-run telemetry, AI, Grafana/backend integration, cloud upload or altered training thresholds.

## Decisions

- Retain native Android presentation and the existing application workflow facade. Use the same previously confirmed workflow and Android integration seams.
- Put Training and Dashboard in hamburger navigation, with Run history, Goal & training and Settings as proposed labels. The Training range lives in Settings and defaults to Today; saving focuses today's run without changing the saved range.
- Use Goal → Starting level → Days and limits → Plan preview, preserving unknown-input and constraint semantics. Preview is not persistence or an achievement forecast.
- Keep summaries, full workout structure, suspended state and accessible Log run together. Rest-day, ended-block, saved, draft, missing-data and failure states are explicit.
- Distinguish raw local drafts from committed reports. Stable entry identities and atomic transitions prevent duplicated saves, reviews and prompts. Compatible defaults/migrations and manual backup cover new persistent data.
- Distance is required for automatic completion; all supplied fields must validate. Proposed interpretation retains explicit completion with unknown measurements. Confirm whether the owner instead intends distance to be mandatory for every new completion.
- Proposed lifecycle interpretation: intentional Back/navigation can commit an eligible log; background/lock/call/restoration saves a draft. Confirm this before implementation. Explicit Discard does not trigger completion.
- Persist post-run check-in episodes separately from new-run discomfort evidence under ADR 0002. Grouped resolution targets exactly the confirmed record set and reevaluates policy coherently. Imports/edits/retries do not manufacture fresh popup episodes.
- Dashboard aggregates actual reports by occurrence date. Plot actual distance versus whole-session average elapsed pace; optional RPE has a distinct labelled unknown state. Type is declared intent/source metadata, not inferred from achieved speed. Manual type classification must not fabricate prescribed effort.
- Follow system theme with override. Use the candidate palette study while verifying actual component contrast, focus, scaling and accessible interactions. Exact component roles are reviewable design choices.

## Risks / Trade-offs

- Auto-save could falsely complete an untouched/interrupted form: explicit distance eligibility, valid-input checks, visible status, lifecycle distinctions and the initial owner-confirmation task address this.
- Repeated discomfort check-ins could manufacture recurrence: separate status acknowledgement from explicitly reported new-run evidence.
- Group resolution could clear unrelated/new flags: bind confirmation to a displayed target set, retain history and ensure idempotency.
- Whole-session pace mixes workout structures: disclose its meaning and provide type context/filtering without unsupported fitness claims.
- Photo-derived colours are approximate: verify flat text pairs and real component states, not the photograph's apparent brightness.
- New UI data could break backups/updates: test old supported states, unknown measurements, new drafts/check-ins and replacement/delete behavior with synthetic fixtures.

## Migration Plan

Preserve application/signing identity and production facts. Add or migrate draft/check-in/classification state without resetting records. Supported old backups retain missing values/defaults. Existing policies and historical prescriptions remain authoritative. Validate complete backups before replacement, suppress imported popup backlogs and rebuild reminders through the existing adapter.

## Open Decisions Before Implementation

1. Is positive distance required only for automatic completion, or also for explicit completion?
2. Does leaving mean intentional navigation only, or also background/lock/call interruptions?

The full spec proposes conservative defaults and explicitly marks additional synthesis choices. Do not silently convert either material ambiguity into implemented behavior.
