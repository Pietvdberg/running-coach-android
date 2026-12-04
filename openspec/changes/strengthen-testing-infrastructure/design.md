## Context

The app has a pure Kotlin workflow module and a Compose Android shell. Existing JUnit4 workflows and isolated Android tests are the accepted behavioral seams. Manual constructor injection exists, but no framework, coverage plugin or visual comparison harness is configured.

## Goals / Non-Goals

Goals: preserve existing suites; make platform dependencies replaceable with Hilt; publish coverage and business-logic review tasks; add actual SQLite and screenshot checks; retain test/production separation.

Non-goals: AGP migration, replacing workflow tests with private helper tests, increasing coverage via meaningless assertions, backend integrations or production-data fixtures.

## Decisions

- Pin Hilt/KSP compatible with Kotlin 2.2.10. A Hilt production application subclasses the existing runtime application; the custom Hilt test application subclasses the isolated synthetic application. Existing consumers retain their application interface.
- Keep existing Compose tests in androidTest. Robolectric and LayoutLib screenshot plugins are not installed because a functioning device-based stack already exists. The legacy Compose screenshot plugin is deprecated; test-suite screenshot configuration requires AGP 9.5.0-alpha03+, a separate upgrade decision.
- Add JaCoCo to tested modules. Core HTML/XML reports cover business workflows; Android local reports are separately labeled and must not imply instrumented coverage.
- Use fake StateStore/Clock/ReminderSink through Hilt test bindings. Exercise persistence failure and retry at TrainingCoach. Use real in-memory SQLite for engine semantics and existing file-backed restart tests for durability.
- Use Dropshots with synthetic scenes, a 400/610/900 by 400/500/1000 dp matrix, theme/font variations and component cases. DeviceConfigurationOverride controls local configuration; reference images are reviewed, versioned and tied to the recording environment.
- Preserve notification tests and a small set of broad end-to-end journeys. Add no UIAutomator dependency unless new system-UI interaction requires it.

## Risks / Trade-offs

Hilt test setup must never initialize the real runner database. Screenshot baselines vary by renderer/API/density/fonts and need a pinned environment; recording is an explicit action, not CI behavior. Existing screenshot captures are evidence only until real compare assertions pass.

## Migration Plan

Preserve application ID, signing certificate, coach.db and schema. Validate all existing workflow and Android tests after changing construction. Restore original notification permission and restart the normal app after device checks.
