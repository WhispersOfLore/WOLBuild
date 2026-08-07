# WOLBuild Architecture Review

## Purpose

This is the final documentation-validation and architecture sign-off pass before implementation begins. It was produced by reading README.md, CURRENT_STATE.md, docs/PROJECT_VISION.md, docs/PRODUCT_REQUIREMENTS.md, docs/ARCHITECTURE.md, docs/ARCHITECTURE_AUDIT.md, docs/DEPENDENCIES.md, docs/ROADMAP.md, docs/PERMISSIONS.md, docs/REPOSITORY_LAYOUT.md, docs/COMMANDS.md, docs/CONFIGURATION.md, every file under docs/features/, docs/ui/, docs/api/, docs/adr/, and docs/references/, as the engineer who will build from them. Documentation contradictions found during this pass have already been corrected in place (see "Fixes applied" below); this document records the resulting final state and what still needs an owner decision.

## Verdict: is this a buildable system?

**Yes, with the fixes below applied.** The architecture is unusually well specified for a pre-implementation repository: every module-level feature doc carries a concise "Engineering Specification" (data model, commands, permissions, events, security/performance rules) that is internally consistent with docs/PERMISSIONS.md, the ADRs, and docs/ARCHITECTURE_AUDIT.md. The core rules the task asked to protect were already correctly and consistently expressed almost everywhere:

- WorldEdit and LuckPerms are treated as required primary integrations, with fail-fast startup behavior, everywhere except one reference file (fixed — see below).
- WeGo is treated as strictly optional everywhere, with no source-code or compile-time class assumption, and no core workflow depends on it.
- Every optional integration (FAWE, PlaceholderAPI, WorldGuard, ItemsAdder, Citizens) is wrapped behind a capability adapter with documented fallback behavior.

The problems found were self-contradictions and stale leftovers from an earlier drafting pass, not architectural flaws.

## Fixes applied in this pass

1. **Java version error (build-blocking).** README.md, CURRENT_STATE.md, docs/PRODUCT_REQUIREMENTS.md, docs/ARCHITECTURE_AUDIT.md, and docs/DEPENDENCIES.md all stated the runtime as "Java 26.2" — not a real Java version identifier, and contradicted by CHANGELOG.md, docs/RELEASE_PROCESS.md, docs/FAQ.md, VISION_2030.md, and docs/references/Paper-1.21.6.md/Minecraft-1.21.6.md, which all correctly say **Java 21+**. This read as an accidental mirroring of the Paper version number (1.26.2 → "Java 26.2"). docs/ARCHITECTURE_AUDIT.md had already flagged this internally as an open question. Resolved: all five files now read Java 21+, and the audit's open question is closed and replaced with a concrete compatibility-matrix action item.
2. **WorldEdit misclassified as optional (dependency-model contradiction).** docs/references/WorldEdit.md described WorldEdit as "an optional provider" with a "limited native path" fallback — directly contradicting docs/DEPENDENCIES.md, docs/ARCHITECTURE.md, docs/ARCHITECTURE_AUDIT.md, docs/api/Plugin-Hooks.md, and every feature doc that touches placement, which all correctly require WorldEdit and fail startup of operational modules without it. Fixed to state required status and remove the fictitious native fallback.
3. **Command-namespace collision.** docs/features/World-Utilities.md claimed `/tools` as its command fallback, while docs/COMMANDS.md and docs/features/Builder-Tools.md already assign `/tools` to Builder Tools (give/remove/list). Two features cannot own the same top-level command. Resolved in favor of Builder Tools (the more developed spec); World Utilities is now documented as GUI/contextual-action only, matching its "convenience helper" scope.
4. **Duplicate, contradictory `/build` and `/preview` command forms in docs/COMMANDS.md.** COMMANDS.md listed both `/build on|off|info` and a separate, redundant `/build mode enable|disable` for the same action, and listed `/preview enable|disable` subcommands that appear nowhere in the canonical Preview Mode / Placement System specs (which are explicit that no direct-paste/enable path exists). Reconciled to the canonical forms used by the feature Engineering Specifications.
5. **Self-contradicting feature documents.** The seven largest feature docs (Builder-Mode, Builder-Tools, Builder-HUD, Clipboard-System, Asset-Library, Favorites-System, Custom-Item-Integration) each contain a correct, concise "Engineering Specification" followed by a much longer, older draft section with its own — different — permission node names, storage shapes, and (in Clipboard-System) language implying `/clipboard paste` places blocks immediately, which contradicts ADR-005's rejection of immediate paste. Custom-Item-Integration.md's legacy section also names "Oraxen" as a supported provider, which is not an approved dependency anywhere else in the documentation set. None of this legacy content was marked as superseded, unlike the equivalent situation already handled correctly in docs/ROADMAP.md. Fixed by adding an explicit "Superseded preliminary notes" marker to each file, in the same style ROADMAP.md already uses, stating that the Engineering Specification governs on conflict. No content was deleted — future-feature brainstorming (marketplaces, AI suggestions, etc.) is harmless and stays for context.
6. **Stale roadmap status footer.** docs/ROADMAP.md's "Final implementation sequence" (the authoritative 9-phase plan) and its old, explicitly-superseded "Phase 0–7" draft use two different numbering schemes, but the file's closing "Current Project Status" still reported "Phase 0" under the old scheme with no indication which scheme it meant. Reworded to state status against the final sequence.
7. **Missing optional-status label.** docs/DEPENDENCIES.md's WorldGuard entry was the only optional integration without an explicit "Status: Optional" line (every other optional entry has one). Added for consistency; no behavioral change, since the summary table and every other reference to WorldGuard already treat it as optional advisory input.

## Final approved architecture

WOLBuild is a standalone Paper plugin. It owns builder workflow, GUI/session state, project/team context, resource metadata (assets/schematics/items), placement policy, audit, and the public extension boundary. It must install, enable, and run every core workflow — Builder Mode, tools, HUD, asset/schematic browsing, clipboard, preview, placement — with only Paper + WorldEdit + LuckPerms present. WeGo, FAWE, PlaceholderAPI, WorldGuard, ItemsAdder, and Citizens are optional capability adapters that a healthy install never needs.

Layered architecture, one-way dependencies only:

```
Plugin (Paper bootstrap, commands, listeners, GUI)
   -> Modules (Builder, Schematic/Placement, Assets/Items, Projects)
        -> API (versioned services, events, extension contracts)
             -> Core (lifecycle, config, service registry, common contracts)
Integrations (WorldEdit/LuckPerms required; FAWE/WeGo/PlaceholderAPI/WorldGuard/ItemsAdder/Citizens optional)
   -> API only; never called directly by modules
Storage
   -> implements repository contracts used by Core/Modules; never leaks provider types upward
```

Modules never call another module's internals — only services, contracts, and events. Integrations are never referenced directly by module code; everything goes through a capability interface in the integration layer.

## Module layout recommendation

Use docs/ARCHITECTURE_AUDIT.md's module boundaries as final (docs/ARCHITECTURE.md's older "Planned Modules" list is superseded and has been annotated to point here):

| Module | Owns |
| --- | --- |
| Core | Lifecycle, configuration validation, service registry, common contracts, diagnostics |
| Plugin delivery | Paper bootstrap, commands, listeners, menus, scheduler boundaries |
| Builder | Builder Mode, sessions, tools, HUD, managed inventory state |
| Schematic and placement | WorldEdit-backed selection/capture/transform, immutable placement plans, preview, commit, audit — this is where Hologram rendering and Clipboard live, as capability providers to placement, not separate top-level modules |
| Assets and items | Metadata catalog, search, ownership/scope policy for both Asset Library and Item Browser — one module, not two, since they share the same catalog-record pattern (ADR-004) |
| Projects | Role-aware team context and scoped resources; a project role layers on top of, and never replaces, LuckPerms-resolved server permission |
| Storage | Repository contracts, migrations, metadata/payload persistence, retention |
| API/integrations | Versioned external contracts (Public-API, Events, Extensions) and provider adapters (Plugin-Hooks) |

Favorites and Recent Items are not modules; they are thin, personal, cross-cutting overlays (opaque resource-ID pointers) implemented as a shared service consumed by every catalog UI, per their own Engineering Specifications.

### Post-Phase-7 clarification: Asset Library built without Item Browser

Phase 7 implemented `AssetModule` (`AssetService`, plus `FavoritesService`/`RecentsService` as the first real "shared service consumed by every catalog" per the line above) but **not** the Item Browser half of the "Assets and items" module row. Item Browser's `CatalogItem` record is provider-adapter-backed (ItemsAdder, vanilla fallback) -- a genuinely different data shape and its own optional-integration adapter, not just another catalog table. Combining them into one module row was architectural guidance for *when* Item Browser is eventually built (share the module, don't duplicate the catalog-record pattern), not a mandate that both ship together. `AssetRecord` already supports `type` as a free-form string, so Item Browser can be added later without a redesign.

### Post-Phase-4 clarification: Clipboard ownership split

Phase 4 (Builder Engine) needed to resolve an ambiguity this table didn't spell out: "Clipboard" is listed under Schematic-and-placement, but Builder Mode's session-scoped copy/paste actions needed to exist before that module does (Phase 6). Resolved as a layered split, not a duplication: **Builder Engine owns the raw, immediate, policy-free clipboard primitives** (`BuilderOperationType.COPY`/`SELECT`/`UNDO`/`REDO`, each a thin pass-through to `WorldEditService`) plus **paste preparation** (`PASTE_REQUEST` validates and produces a `PreparedPaste`, but never calls `WorldEditService.paste(...)` -- ADR-005 forbids an immediate paste). **Schematic-and-placement (Phase 6) owns everything ADR-005 actually requires beyond that**: reading a session's `pendingPaste()` as its hand-off input, building the real placement plan, preview, confirmation, commit, and audit. Phase 6 should extend this hand-off, not reimplement session-scoped copy/select/undo.

## Dependency model

| Class | Dependency | Startup rule |
| --- | --- | --- |
| Required platform | Paper API | Cannot run without it |
| Required integration | WorldEdit | Fail clearly; do not enable operational (building/placement) modules without it |
| Required integration | LuckPerms | Fail clearly; do not enable operational modules without it |
| Optional | FAWE | Degrade to supported WorldEdit path |
| Optional | WeGo | Disable adapter only; core stays fully usable; no source/class assumption |
| Optional | PlaceholderAPI, WorldGuard, ItemsAdder, Citizens | Disable the specific capability only |

Loading order (already correctly specified in docs/DEPENDENCIES.md, confirmed consistent with docs/ARCHITECTURE_AUDIT.md): validate Paper runtime → validate WorldEdit + LuckPerms → load configuration/storage contracts → register core modules and primary adapters → discover optional adapters independently → publish health report → enable GUI/commands only once required services are ready.

## Integration strategy

All external integrations — required and optional alike — sit behind capability interfaces (`SelectionRef`, `ProtectionDecision`, `ItemDescriptor`, etc., per docs/api/Plugin-Hooks.md) so module code never imports a provider's classes. The distinction between required and optional integrations is purely about **failure policy**, not architecture:

- WorldEdit and LuckPerms adapters are healthy-or-disabled: their absence disables the operational modules that depend on them, but WOLBuild itself still starts and reports the failure in diagnostics.
- Optional adapters (FAWE, WeGo, PlaceholderAPI, WorldGuard, ItemsAdder, Citizens) are health-reported and independently toggleable; losing one degrades only its capability.

This is documented well by ADR-009 for the optional case; there is currently no equivalent ADR for the required-integration adapter pattern (see "Remaining decisions" below).

## Storage recommendation

Repository-contract abstraction (ADR-008) with **SQLite as the initial standalone default** for structured metadata: preferences, roles, project/membership records, favorites/recents, audit records, and migration tracking — consistent across docs/ARCHITECTURE_AUDIT.md, docs/ROADMAP.md Phase 2, and docs/CONFIGURATION.md's example. Large schematic/asset payloads are stored through a separate managed payload store referenced by immutable metadata and checksum, streamed off the Paper thread — never inline in the metadata database. Provider choice, backup, retention, and migration strategy stay configuration-driven so a production database (MySQL/PostgreSQL, both already named as future options in docs/CONFIGURATION.md) can be introduced without rewriting module code.

**Post-Phase-6 implementation note on migrations**: `DatabaseProvider.connect(migrations)` runs its migration list exactly once, before any module exists to contribute one. Every storage-owning feature's `Migration` (e.g. `SqliteAuditRepository.MIGRATION`, `SqliteSchematicRepository.MIGRATION`) is therefore listed explicitly in `WOLBuildBootstrap.enable()`'s single `database.connect(List.of(...))` call, in ascending version order, rather than modules registering their own migrations dynamically at enable time. Phase 7 (Asset Library) and any future storage-owning feature should follow the same pattern: add the new `Migration` constant to that same list. Schematic payloads specifically are one file per schematic under `plugins/WOLBuild/schematics/<id>.schem`, referenced by the metadata row but never read into memory by a query -- matching "never inline in the metadata database" exactly.

## Permission model

LuckPerms is the sole permission/group authority; WOLBuild never reimplements group resolution. On top of that, WOLBuild evaluates its own layered decision (ADR-007, docs/PERMISSIONS.md): base/feature permission → project role → resource ownership/policy → configured limits → optional protection-provider (WorldGuard) input. A project role can only add scoped capability — it can never substitute for a missing server permission, and only administrators change global policy. Every execution path (menu click, command, API call, delayed commit) re-runs the same authorization check; GUI rendering is advisory only. Denials are audited without disclosing hidden resources. The permission node table in docs/PERMISSIONS.md is the canonical list — the differing, undocumented node names in the now-labeled "superseded" sections of several feature docs (e.g. `wolbuild.favorites.*`, `wolbuild.hud.*`, `wolbuild.tools.builder-wand`) should not be implemented; extend docs/PERMISSIONS.md's table first if a feature genuinely needs a node it doesn't yet list.

### Post-Phase-8 clarification: project role is a second, explicit check, not a retrofit of `AuthorizationRequest`

Phase 8 implemented the "project role" layer this section describes, but not by extending the shared `AuthorizationRequest(actorId, permission)` contract every module (Builder, GUI, Schematic, Asset) already depends on. `ProjectService#addMember`/`#removeMember` check the base `wolbuild.projects.manage` permission through `AuthorizationService` first (as always), then separately check the actor's `ProjectRole` for that specific project via `ProjectRepository#roleOf` (`ProjectRole#canManageMembers()` gates Owner/Manager only). This matches "layers on top of, never replaces" without a cross-cutting change to already-shipped Phase 2 authorization code that every other module calls. A future phase that needs project role to influence a *generic* `wolbuild.*` permission check (not just project-membership actions) would need to actually extend `AuthorizationRequest` with optional scope/resource context -- not done yet, and not required for anything built so far.

`ProjectSession` (docs/features/Project-Sessions.md: temporal "actively working in project X" tracking, `{id, actor, projectId, startedAt, endedAt, context}`) was **not** built in Phase 8. It requires deciding how a player's active project gets selected (a UX/workflow question, e.g. a `/project switch` command or menu action) -- the same category of gap as the deferred `/build`/`/schematic`/`/assets` commands. `ProjectMembership` (durable, who-has-which-role) is fully implemented; `ProjectSession` (transient, what-is-a-player-actively-doing-right-now) is deferred.

## Implementation order

The 9-phase "Final implementation sequence" in docs/ROADMAP.md (identical to docs/ARCHITECTURE_AUDIT.md's "Implementation order") is confirmed as the build order:

1. Core Plugin Foundation
2. Configuration, Storage, Permissions
3. WorldEdit Integration
4. Builder Engine
5. GUI Framework
6. Schematic System
7. Asset Library
8. Project System
9. Optional WeGo Integration

WeGo never moves earlier than Phase 9 and never becomes a prerequisite for any earlier phase — this is stated repeatedly across the roadmap, audit, and every WeGo-touching feature doc, with no contradictions found.

### Post-Phase-9 clarification: WeGo needs no capability-adapter class, and mapping data is never wired into authorization

Phase 9 built `WeGoHook` (detection-only, mirroring `WorldEditHook`/`LuckPermsHook`) and `WeGoMappingService`/`WeGoMappingManager`/`SqliteWeGoMappingRepository` (explicit, administrator-defined `WeGoMapping` records). One structural difference from every other integration built so far: WorldEdit and LuckPerms each pair their detection-only hook with a separate capability-adapter class (`WorldEditAdapter`, `LuckPermsPermissionResolver`) that imports the real provider API once `probe()` confirms availability. WeGo has no such class, because it has no such API to import — docs/features/WeGo-Integration.md and this document's "Dependency model" both require "no source-code access assumption," and there is genuinely no `wego-api` Maven artifact in `build.gradle.kts` to compile against (contrast with `worldedit-bukkit`/`luckperms-api`, both real `compileOnly` dependencies). `WeGoMappingManager` therefore never calls into WeGo at all; it is pure local bookkeeping an administrator enters (define/remove/resolve/list a mapping), gated behind `wolbuild.admin` for every method including reads, since docs/features/WeGo-Integration.md's leak-prevention requirement ("must not leak WeGo data... without a matching scope/permission decision") is stronger than the unauthenticated-read precedent `AssetService#get`/`SchematicService#get` established in Phases 6/7.

`WeGoMapping.authorityMode` (`LOCAL`/`EXTERNAL`) is stored and administrator-configurable, but **no module reads it to change any authorization decision** — it is deliberately inert data today. Wiring it into `AuthorizationService`'s evaluation chain the way Phase 8 layered project role on top of base permission would be premature: unlike Phase 8's project-role layer (which had a concrete, immediately-consumed use case — gating `addMember`/`removeMember`), nothing in this codebase yet consumes a WeGo-mapped identity for anything, and the "Remaining decisions" item below ("WeGo mapping direction... write-back") is explicitly still open. Storing the administrator's explicit choice now, without guessing at its downstream semantics, keeps that future decision possible without building on an assumption nobody has approved.

`WeGoModule` requires `AuthorizationService` + `WeGoMappingRepository` only — not the `WeGoHook`'s probed health — matching `AssetModule`'s and `ProjectModule`'s precedent that a module's real dependency profile is decided by what it actually calls, not copied from its namesake integration. Mapping configuration is local admin tooling that should stay usable (e.g. pre-configuring a mapping before WeGo is installed) regardless of whether WeGo happens to be present at that exact moment — consistent with this document's Phase 9 exit criterion: "enabling/disabling or losing WeGo cannot prevent standalone WOLBuild workflows."

### Post-9-phase clarification: the player-experience layer (commands + GUI) required reordering `GuiModule`, not rewriting it

After all 9 roadmap phases, a follow-on layer added `/build`/`/schematic`/`/assets`/`/project`/`/wego` commands and six new menus (`SchematicMenu`, `AssetMenu`, `ProjectMenu`, `WeGoMenu`, `FavoritesMenu`, `SettingsMenu`) wired through `MainMenu`. This surfaced a real sequencing problem: `ModuleManager.enableAll()` runs every module's `enable()` in registration order, and `GuiModule` was registered second (right after `BuilderModule`, per the Phase 5 rule "GuiModule needs BuilderService"). That meant `GuiModule.enable()` ran before `SchematicModule`/`AssetModule`/`ProjectModule`/`WeGoModule` had a chance to enable -- so their services (`SchematicService`, etc.) could never be looked up from inside `GuiModule.enable()`, regardless of integration health.

**Fix**: `GuiModule` is now registered last in `WOLBuildBootstrap`'s module list (`BuilderModule -> SchematicModule -> AssetModule -> ProjectModule -> WeGoModule -> GuiModule`). At the time this was written it still hard-required `BuilderService`/`AuthorizationService` (unchanged Phase 5 contract -- `services.require(...)`, throws and gets isolated by `ModuleManager` exactly as before); the `BuilderService` half of that was resolved in Phase 10, see below. The five catalog services are each looked up with `services.get(...)` (`Optional`, not `require`) and their menu is only registered when present -- an unavailable integration (e.g. WorldEdit down, so `SchematicModule` failed) simply means that menu doesn't exist, and `MainMenu` checks `MenuRegistry#get(id).isPresent()` before showing that slot, extending the "hidden modules produce no dead entry" rule this document already stated for the Builder slot to every new one. The WeGo slot additionally checks live `IntegrationService` health, not just service presence, since `WeGoMappingService` registers whenever LuckPerms is healthy regardless of whether the WeGo plugin itself is installed (Phase 9 decision).

### Post-Phase-10 clarification: `GuiModule` decoupled from BuilderService/WorldEdit

The player-experience layer above shipped with one real, confirmed constraint: because `GuiModule.enable()` called `services.require(BuilderService.class)` first, and `BuilderService` itself requires WorldEdit, the *entire* GUI layer -- including `AssetMenu`/`ProjectMenu`/`WeGoMenu`/`FavoritesMenu`/`SettingsMenu`, none of which need WorldEdit themselves -- failed to register whenever WorldEdit was down. Only the command layer (`/assets`, `/project`, `/wego`) was independent of this, since each command looks up its own service directly rather than going through `GuiService`.

Phase 10 is a targeted fix, not an architecture change: `GuiModule` now only hard-requires `AuthorizationService` (the framework's own permission-recheck backbone, ADR-007 -- unrelated to any feature module) plus the always-registered `IntegrationService`/`WolLogger`. `BuilderMenu` moved from an unconditional registration to the same `services.get(BuilderService.class).ifPresent(...)` pattern every other feature menu already used, and `MainMenu`'s Builder slot is now presence-gated too (previously the only slot that wasn't). `FavoritesMenu`'s constructor now accepts nullable `SchematicService`/`AssetService` -- its real dependency is `FavoritesService` alone; the other two are optional display-name resolvers with a raw-id fallback -- so it (and `SettingsMenu`, which never depended on a feature service at all) register whenever the GUI framework itself does, independent of WorldEdit. No service interface, permission node, or command changed; this was purely a module-wiring fix confirmed by `WOLBuildBootstrapTest#guiModuleStaysEnabledWithoutWorldEditSinceItNoLongerRequiresBuilderService` and several new `GuiModuleTest` cases proving each menu's independent availability.

## Risks before coding

- ~~Paper 1.26.2 / Java 21+ toolchain has not been validated against the real Paper API.~~ **Resolved during Phase 1.** The real `paper-api:26.2.build.98-stable` artifact requires a Java 25 toolchain, not 21. Owner approved Java 25+ as the runtime target; all documentation has been updated accordingly (see "Post-Phase-1 correction" below).
- **WorldEdit/FAWE API and version behavior may constrain the schematic/async design.** Format support, cancellation, and scheduler interaction need to be verified against real WorldEdit versions, not assumed.
- **LuckPerms reload/unavailability behavior is unspecified.** The permission model assumes LuckPerms is always resolvable; what happens to in-flight sessions during a LuckPerms reload or brief outage needs a defined (likely fail-closed) behavior before Phase 2 is considered done.
- **Large payload and concurrent-placement budgets are named but not sized.** Multiple docs (Schematic Save/Load, Placement System, Preview Mode) require configurable volume/queue/concurrency limits without specifying starting numbers; Phase 3/6 implementation will need working defaults, not just the concept.
- **Optional-provider failure mid-session is a broad surface.** Every optional adapter must not leave stale menus, preview state, or authorization assumptions if it drops mid-use — this is stated as a requirement (ADR-009) but has no test-matrix document yet; needs one before Phase 9 and ideally before Phase 5 (GUI framework), since GUI stale-state handling is foundational.
- **The seven feature docs with superseded legacy sections are still large.** The supersession marker resolves the contradiction, but an implementer skimming quickly could still misread the legacy section as current. If time allows before Phase 4/6/7, trimming those files down to just the Engineering Specification (moving genuinely useful brainstorm items, like future-tool ideas, into docs/features/Future-Features.md) would remove the risk entirely rather than just labeling it.

## Post-Phase-1 correction

Phase 1 implementation (building against the real, live Maven artifacts) proved one assumption in this review wrong: `io.papermc.paper:paper-api:26.2.build.98-stable` and `worldedit-bukkit:7.4.4` only resolve against a Java 25+ Gradle toolchain, not Java 21+ as stated throughout the pre-implementation documentation (item 1 in "Fixes applied," above, and the now-resolved risk item). The owner confirmed Java 25+ as the real target rather than pinning to an older Paper build. All documentation (README.md, CURRENT_STATE.md, docs/PRODUCT_REQUIREMENTS.md, docs/ARCHITECTURE_AUDIT.md, docs/DEPENDENCIES.md, docs/RELEASE_PROCESS.md, docs/FAQ.md, docs/CODING_STANDARDS.md, VISION_2030.md, docs/references/Paper-1.21.6.md, docs/references/Minecraft-1.21.6.md, CHANGELOG.md) now reads Java 25+. This is the expected shape of "treat documentation as source of truth, update only when implementation proves an assumption incorrect" — the Java version was a factual claim about a real artifact, not a design choice, so it was corrected rather than preserved.

## Remaining decisions requiring owner input

These are carried forward from docs/ARCHITECTURE_AUDIT.md (still open) plus two new ones surfaced by this pass:

- Initial storage provider deployment details: backup location, retention window, and migration/rollback policy.
- WorldEdit/FAWE support matrix, and whether FAWE should be auto-preferred when present or require explicit opt-in.
- LuckPerms group-to-project-role mapping policy (how a LuckPerms group translates to Owner/Manager/Builder/Reviewer/Viewer). Still open as of Phase 8: `ProjectService#addMember` assigns roles directly (a Manager/Owner explicitly picks a role for each member) -- there is no automatic mapping from a player's LuckPerms group to a starting project role.
- WeGo mapping direction and whether any future write-back from WOLBuild to WeGo is ever permitted. Still open as of Phase 9: `WeGoMapping.authorityMode` is stored and auditable but not wired into any authorization or sync path -- see "Post-Phase-9 clarification" above.
- Public extension loading/governance policy (trust model for third-party extensions) and supported legacy-Paper-version policy.
- **New:** whether the required-integration adapter pattern (WorldEdit, LuckPerms) warrants its own ADR alongside ADR-009's optional-integration pattern, so the fail-fast-vs-fail-soft distinction is a formal decision record rather than only prose in docs/DEPENDENCIES.md and docs/ARCHITECTURE_AUDIT.md.
- **New:** whether to fully trim the seven superseded-legacy feature docs now (cheap, removes ambiguity for whoever implements those modules) or defer the cleanup to whichever phase actually implements each feature (cheaper today, carries minor re-read risk until then).
