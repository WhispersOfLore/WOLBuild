# WOLBuild Plugin Hooks

## Purpose

Hooks are optional adapters for ecosystem plugins. A feature requests a capability—selection, protection query, custom item resolution—rather than calling a provider directly.

| Provider | WOLBuild capability | Fallback |
| --- | --- | --- |
| WorldEdit | required selections, clipboards, schematic transforms, and execution baseline | WOLBuild does not enable operational building modules when unavailable. |
| LuckPerms | required permission and group resolution | WOLBuild does not enable operational modules when unavailable. |
| FAWE | optional optimized WorldEdit-compatible execution | Use the supported WorldEdit path. |
| WorldGuard | region/protection decisions | WOLBuild scope policy only; never assume permission. |
| PlaceholderAPI | read-only placeholders | No placeholder registration. |
| ItemsAdder | custom item lookup and metadata | Vanilla catalog only. |
| Citizens | optional workflow NPC entry points | No NPC functionality. |
| WeGo | optional ecosystem roles/projects/resources | Local WOLBuild policy remains authoritative unless explicitly configured otherwise. |

Hooks detect, validate versions, expose health state, and can be disabled independently. They may not make WOLBuild startup fail merely because an optional provider is missing.

## Current status

WorldEdit and LuckPerms have real adapter implementations as of Phase 3 (`WorldEditAdapter`/`WorldEditService`, `LuckPermsPermissionResolver`/`PermissionResolver`) -- detection-only hook plus a separately-constructed capability class, matching this document's "capability, not direct provider access" rule. As of Phase 9, WeGo also has a real implementation, but with a notable shape difference: `WeGoHook` is detection-only exactly like the required-integration hooks, but there is no companion capability-adapter class importing WeGo's own API types at all -- WeGo has no published API artifact this project compiles against, so the real capability (`WeGoMappingService`/`WeGoMappingManager`) is pure local identity-mapping bookkeeping that never calls into WeGo, satisfying "no source-code access assumption" literally. FAWE, WorldGuard, PlaceholderAPI, ItemsAdder, and Citizens adapter contracts remain planned for their respective later phases.

## Engineering Contract

### Discovery and lifecycle

Each hook probes provider presence, compatible API/version, required capabilities, and health during enable and on relevant provider lifecycle changes. It reports `available`, `degraded`, or `unavailable` state through IntegrationService.

### API and data model

Capability requests and results use provider-neutral types such as `SelectionRef`, `ProtectionDecision`, and `ItemDescriptor`. Provider objects remain inside the adapter and are never persisted or returned by public services.

### Configuration, commands, and GUI

Administrators configure provider enablement, priority, strict/fallback policy, and diagnostics. Health appears in Administration; `/wolbuild integrations` is the command fallback. Builder screens show capability limits without exposing sensitive provider detail.

### Security and performance

Provider errors fail according to explicit policy and are audited. Calls respect provider scheduler requirements, use bounded timeouts/caches where safe, and never allow a provider success to bypass WOLBuild/project authorization.

### Future expansion

New providers implement existing capabilities first; new capability types require ADR/API review.
