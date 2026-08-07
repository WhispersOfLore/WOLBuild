# WeGo Integration

WeGo integration is an optional capability adapter for ecosystem roles, creator resources, team/project context, and approved workflows. WOLBuild remains fully usable without it, makes no source-code access assumption, and retains local policy as the safe default unless an administrator explicitly configures authority mapping.

The adapter exposes version/health state, normalizes identifiers, prevents cyclic calls, and logs mapping decisions. It must not leak WeGo data through WOLBuild UI or API without a matching scope/permission decision.

**Implementation status (Phase 9)**: `WeGoHook` (detection-only, mirroring `WorldEditHook`/`LuckPermsHook`) reports presence/version/health through `IntegrationService`. `WeGoMappingService`/`WeGoMappingManager`/`SqliteWeGoMappingRepository` implement explicit, administrator-defined identity mapping (`WeGoMapping {id, externalType, externalId, localType, localId, authorityMode, createdAt}`) -- every method (including reads) is gated behind `wolbuild.admin`, since mapping data links to another ecosystem's identities and the leak-prevention requirement above is stronger than the unauthenticated-read precedent used elsewhere in this project. `authorityMode` defaults to `LOCAL` and is stored/audited but not yet wired into any authorization decision path -- see docs/ARCHITECTURE_REVIEW.md "Post-Phase-9 clarification" for why. **No live calls into WeGo exist anywhere in this codebase**: there is no `wego-api` compile dependency (confirmed absent from `build.gradle.kts`, unlike `worldedit-bukkit`/`luckperms-api`), satisfying "no source-code access assumption" literally rather than just in spirit -- mapping records are entirely local bookkeeping an administrator enters, not data fetched live from an installed WeGo. `/wolbuild integrations` already reports WeGo's health via the existing `IntegrationService` diagnostics path used by every other adapter.

**Player-experience layer (post-Phase-9)**: `/wego [list|define|remove]` and a read-only `WeGoMenu` (health banner, click-to-remove mapping list) are now wired. Defining a mapping is command-only (`/wego define <externalType> <externalId> <localType> <localId> [authorityMode]`) -- it needs five structured fields, and there is no free-text input mechanism in this GUI framework to collect them from a click.

## Engineering Specification

### Overview, purpose, and goals

This optional adapter aligns approved WeGo context with WOLBuild workflows while retaining explicit local safety boundaries.

### User workflow and GUI interactions

Builders see mapped project/resource context only when authorized; staff view adapter health and mapping diagnostics in Administration. `/wolbuild integrations` is the command fallback.

### Commands

`/wolbuild integrations` reports authorized adapter health; no command writes mappings without a separately approved staff workflow.

### Technical design, data, configuration, and API

`WeGoMapping {externalType, externalId, localType, localId, authorityMode}` is versioned and auditable. Configure enablement, mapping rules, sync policy, failure mode, and diagnostics. Capability/health events inform the IntegrationService.

### Permissions, security, performance, and future expansion

WOLBuild rechecks its own policy after mapping; external IDs are validated and never treated as authority by default. Cache bounded read models, avoid cyclic sync, and require owner approval for write-back or cross-server features.
