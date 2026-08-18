# WOLBuild Architecture Audit

## Final architecture summary

WOLBuild is a standalone Minecraft Java Edition plugin for Paper. It owns builder workflows, GUI state, projects, resource metadata, placement policy, audit contracts, and public extension boundaries. It must start and provide its documented core experience without WeGo or any other optional ecosystem plugin.

The target baseline is Paper/Minecraft 1.26.2 with Java 25+. The Paper plugin layer composes core services, modules, storage, and integration adapters; modules communicate through contracts and events rather than direct internal dependencies.

## Dependency model

| Class | Dependency | Rule |
| --- | --- | --- |
| Platform | Paper API | Required server platform. |
| Primary integration | WorldEdit | Required for the documented selection, clipboard, transform, and schematic execution baseline. |
| Primary integration | LuckPerms | Required authority provider for permission/group resolution; WOLBuild retains action and scope policy. |
| Optional integration | FAWE | Optional WorldEdit-compatible performance adapter. |
| Optional integration | WeGo | Optional adapter only; no source-code access or compile-time assumption. |
| Optional integration | PlaceholderAPI, ItemsAdder, Citizens | Optional capability adapters with safe fallback. |

Startup fails clearly when a required dependency is absent or incompatible. Optional integration failure disables only that adapter/capability and is visible in staff diagnostics.

## Module boundaries

- **Core:** lifecycle, configuration validation, service registry, common contracts, diagnostics.
- **Plugin delivery:** Paper bootstrap, commands, listeners, menus, scheduler boundaries.
- **Builder:** Builder Mode, sessions, tools, HUD, managed state.
- **Schematic and placement:** WorldEdit-backed selection/capture/transform, immutable plans, preview, commit, audit.
- **WorldEdit Tools (docs/features/WorldEdit-Tools.md, post-Phase-9):** Pattern Library (`pattern.PatternModule`, no WorldEdit dependency), Selection Wand (`wand.WandModule`, requires Builder), and ephemeral selection visualization (`visualization.VisualizationModule`, requires WorldEdit) -- three modules, one service each, following the established one-module-one-service convention rather than a single combined module.
- **Assets and items:** metadata catalog, search, ownership/scope policy; no provider internals leak upward.
- **Projects:** role-aware team context and scoped resources; project role never becomes global permission.
- **Storage:** repository contracts, migrations, metadata/payload persistence, retention.
- **API/integrations:** versioned external contracts and provider adapters.

## Integration strategy

Integrations are isolated behind capability interfaces. WorldEdit and LuckPerms are primary adapters that must be healthy for normal operation. FAWE may replace or enhance compatible WorldEdit execution paths only after compatibility validation. WeGo is discovered only when installed and configured; WOLBuild never reads WeGo source, assumes its classes exist, or delegates core authority to it. Optional adapters expose health, version, capability, and diagnostics.

## Storage recommendation

Use a repository abstraction with SQLite as the initial standalone default for structured metadata, preferences, roles, audit records, and migration tracking. Store large schematic payloads through a managed payload store referenced by immutable metadata/checksums; stream payload work off the Paper thread. Keep provider choice, backup, retention, and migration strategy configurable so a production database provider can be introduced without module rewrites.

## Permission strategy

LuckPerms resolves server permission/group grants. WOLBuild evaluates a layered decision: feature permission, project role, resource ownership/policy, configured limits, world/region policy, and integration state. GUI rendering is advisory only; commands, clicks, plans, delayed jobs, and commits repeat the decision. Denials are auditable and do not disclose inaccessible data.

## Implementation order

1. Core Plugin Foundation
2. Configuration, Storage, Permissions
3. WorldEdit Integration
4. Builder Engine
5. GUI Framework
6. Schematic System
7. Asset Library
8. Project System
9. Optional WeGo Integration

## Known risks

- Paper 1.26.2 and Java 25+ toolchain compatibility must be verified against the actual Paper API before implementation.
- WorldEdit and FAWE API/version behavior may constrain schematic/async design.
- LuckPerms integration needs clear behavior during reload/unavailability.
- Large payloads, previews, and concurrent placements require enforced budgets and cleanup.
- Optional-provider failure must not leave stale menus, preview state, or authorization assumptions.

## Remaining owner decisions

- Approve the final Paper 1.26.2 / Java 25+ compatibility matrix (Paper API surface, toolchain, and CI target).
- Confirm initial storage provider, backup location, retention, and migration/rollback policy.
- Confirm WorldEdit/FAWE support matrix and whether FAWE may be preferred automatically.
- Confirm LuckPerms group-to-project-role mapping policy.
- Confirm WeGo mapping direction and whether any future write-back is permitted.
- Confirm public extension loading/governance policy and supported legacy-version policy.
