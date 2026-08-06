# WOLBuild Testing Strategy

Testing proves behavior and safety across service contract, Paper boundary, GUI journey, policy decision, storage behavior, and optional provider state.

| Level | Focus |
| --- | --- |
| Unit | Transforms, validation, search, role/permission evaluation, configuration parsing. |
| Integration | Lifecycle, repositories, migrations, event dispatch, provider adapters, scheduler boundaries. |
| Paper server | Commands, listeners, GUI, player state, world changes, startup. |
| Manual workflow | Builder/staff journeys, recovery, accessibility, confusing-state review. |
| Performance | Large catalogs, preview transforms, concurrent sessions, cache cleanup. |

Every world-changing feature tests allowed, denied, expired, cancelled, provider-unavailable, malformed-input, reload, and shutdown paths. GUI tests check authorization on execution, not only render. Use deterministic disposable fixtures; never use production data or secrets.

## Exit criteria

Documented acceptance criteria are covered, regressions accompany defects, performance impact is assessed, and manual notes identify Paper build and integrations. Stable releases also satisfy `RELEASE_PROCESS.md`.

## Status

Testing automation is planned; this is the governing test contract.
