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

## Permission model

LuckPerms is the sole permission/group authority; WOLBuild never reimplements group resolution. On top of that, WOLBuild evaluates its own layered decision (ADR-007, docs/PERMISSIONS.md): base/feature permission → project role → resource ownership/policy → configured limits → optional protection-provider (WorldGuard) input. A project role can only add scoped capability — it can never substitute for a missing server permission, and only administrators change global policy. Every execution path (menu click, command, API call, delayed commit) re-runs the same authorization check; GUI rendering is advisory only. Denials are audited without disclosing hidden resources. The permission node table in docs/PERMISSIONS.md is the canonical list — the differing, undocumented node names in the now-labeled "superseded" sections of several feature docs (e.g. `wolbuild.favorites.*`, `wolbuild.hud.*`, `wolbuild.tools.builder-wand`) should not be implemented; extend docs/PERMISSIONS.md's table first if a feature genuinely needs a node it doesn't yet list.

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
- LuckPerms group-to-project-role mapping policy (how a LuckPerms group translates to Owner/Manager/Builder/Reviewer/Viewer).
- WeGo mapping direction and whether any future write-back from WOLBuild to WeGo is ever permitted.
- Public extension loading/governance policy (trust model for third-party extensions) and supported legacy-Paper-version policy.
- **New:** whether the required-integration adapter pattern (WorldEdit, LuckPerms) warrants its own ADR alongside ADR-009's optional-integration pattern, so the fail-fast-vs-fail-soft distinction is a formal decision record rather than only prose in docs/DEPENDENCIES.md and docs/ARCHITECTURE_AUDIT.md.
- **New:** whether to fully trim the seven superseded-legacy feature docs now (cheap, removes ambiguity for whoever implements those modules) or defer the cleanup to whichever phase actually implements each feature (cheaper today, carries minor re-read risk until then).
