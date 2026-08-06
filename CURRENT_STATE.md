# WOLBuild Current State

## Status

WOLBuild is in the documentation-foundation phase. Product architecture, feature boundaries, UI workflows, API direction, ADRs, permissions, testing, release policy, and integration boundaries are documented; production implementation has not started.

## Target baseline

- Minecraft Java Edition / Paper: 1.26.2
- Runtime target: Java 21+
- Product posture: GUI-first, modular, permission-safe builder and staff platform

## Next implementation gate

Establish build tooling, Paper bootstrap, lifecycle/module service contracts, configuration validation, permission abstraction, storage boundary, and automated test harness before delivering builder or schematic features.

## Known decisions pending owner approval

Storage provider strategy, project collaboration/approval semantics, LuckPerms group-to-project-role mapping, optional WeGo authority mapping, extension loading policy, and supported legacy-version policy remain open. WeGo is not required for any core workflow.
