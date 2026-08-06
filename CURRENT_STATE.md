# WOLBuild Current State

## Status

WOLBuild has completed Phase 1 (Core Plugin Foundation) and Phase 2 (Configuration, Storage, Permissions) of the implementation roadmap (docs/ROADMAP.md). The plugin builds, boots, and passes its full automated test suite: Paper bootstrap, module/service registry, typed configuration (including the `database` section), a SQLite repository/migration boundary, an audit log, real LuckPerms permission resolution, and a layered authorization service (ADR-007). No builder, schematic, asset, or project features exist yet.

## Target baseline

- Minecraft Java Edition / Paper: 1.26.2
- Runtime target: Java 25+ (real, empirically-confirmed requirement of the `paper-api:26.2.build.98-stable` artifact -- corrected from an earlier documented "Java 21+" during Phase 1; see docs/ARCHITECTURE_REVIEW.md "Post-Phase-1 correction")
- Product posture: GUI-first, modular, permission-safe builder and staff platform

## Next implementation gate

Phase 3: WorldEdit Integration (required capability adapter for selections, clipboards, transforms, capture, and controlled execution).

## Known decisions pending owner approval

Storage provider deployment details (backup location, retention window, migration/rollback policy), project collaboration/approval semantics, LuckPerms group-to-project-role mapping, optional WeGo authority mapping, extension loading policy, and supported legacy-version policy remain open. WeGo is not required for any core workflow.
