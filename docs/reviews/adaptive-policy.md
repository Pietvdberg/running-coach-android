# Adaptive policy review

Scope: `6e12e83...c2e7368`, the adaptive checkpoint with 31/47 tasks checked. Two independent agents reviewed Standards and Spec separately. Platform rescheduling, notifications, backups and final integration were excluded from that checkpoint claim.

## Standards

**Documented-policy finding:** `easyReplacement()` hardcoded expected RPE 3–4 instead of reading the versioned `REC-001` mapping. The design requires expected RPE ranges to be represented as versioned data.

**Judgement call — Repeated Switches:** Winning-adjustment selection was repeated to choose explanation and evidence. A selected adjustment should carry its target, explanation and evidence together to prevent drift.

**Resolution:** Easy replacements now read the reviewed mapping, retaining unknown bounds when absent. A single selected adjustment carries target, explanation and evidence IDs.

Standards summary: 1 documented-policy finding and 1 maintainability finding, corrected.

## Spec

1. **[P2] Exceptional effort lost its required easy replacement when it also completed a pattern.** Suppressing an exceptional response whenever a pattern/proposal covered that week left the next demanding workout QUALITY at 90%, instead of EASY at 80%. This violated the requirement that a qualifying RPE 9–10 report replace the next demanding workout with a session 20% shorter.
2. **[P2] Resolving acute pain could leave the replacement suspended.** An exceptional response could capture an already-suspended target. Copying that baseline into an easy replacement preserved `suspended=true` after explicit resolution, leaving instructions hidden. This violated suspension being pending follow-up and the required replacement instructions.

No scope-creep finding. Pending platform work was excluded.

**Corrections and verification:** Targeted workflows reproduced both findings before their fixes. An exceptional easy replacement now wins for its affected session while other sessions can receive the separate weekly reduction; percentages are not multiplied on that session. Constructing the replacement after acute restrictions resolve explicitly clears suspension. The combined workflow verification passes, including unchanged-evidence deduplication and pending-reduction feedback edits. See `../verification.md`.
