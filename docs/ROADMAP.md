# WOLBuild Development Roadmap

## Final implementation sequence

This sequence is the implementation lock order. WOLBuild remains a standalone plugin throughout; optional integrations do not move a core phase or become prerequisites.

### Phase 1: Core Plugin Foundation

Paper bootstrap, lifecycle, service/module registry, diagnostics, scheduler boundary, build tooling, and test harness. Exit: plugin validates required runtime and has clean enable/disable behavior.

### Phase 2: Configuration, Storage, Permissions

Typed configuration, migrations/repositories, SQLite-default storage boundary, audit abstraction, LuckPerms adapter, layered authorization, and administrator diagnostics. Exit: validation, migration, permission denial, and reload/shutdown paths are tested.

### Phase 3: WorldEdit Integration

Required WorldEdit capability adapter for selections, clipboards, transforms, capture, and controlled execution. Exit: compatibility, absence handling, scheduler, and provider failure behavior are tested. FAWE remains optional.

### Phase 4: Builder Engine

Builder Mode, sessions, managed tools, HUD context, state cleanup, and core commands. Exit: permission-safe session lifecycle works without optional integrations.

### Phase 5: GUI Framework

Shared menu/session/navigation/pagination/search/confirmation/notification framework. Exit: authorization-on-click, stale-state handling, and workflow navigation are tested.

### Phase 6: Schematic System

Selection capture, save/library/load, immutable placement plans, transforms, preview, confirmation, commit, and audit using WorldEdit. Exit: no direct paste path bypasses validation.

### Phase 7: Asset Library

Metadata catalog, search, categories, favorites, recents, asset-to-schematic linkage, and permission-safe browser. Exit: large libraries remain paginated and scoped.

### Phase 8: Project System

Project roles, membership, scope, sessions, resource policy, and staff workflow/audit views. Exit: project context is layered on—not a replacement for—LuckPerms authorization.

### Phase 9: Optional WeGo Integration

Runtime-only WeGo capability adapter, health reporting, explicit mapping configuration, and no-source-code assumptions. Exit: enabling/disabling or losing WeGo cannot prevent standalone WOLBuild workflows.

---

## Superseded preliminary planning notes

The following material is retained as historical planning context only. It is not an implementation sequence and must be interpreted through the final nine-phase sequence above. In particular, WeGo is optional and cannot be a prerequisite for any prior phase.

### Preliminary overview

This roadmap defines the planned development path for WOLBuild.

The goal is to build a stable foundation first, then expand into advanced builder systems.

Development follows a phase-based approach:

1. Foundation
2. Core Builder Systems
3. Content Management
4. Optional integrations
5. Advanced Creator Tools

Each phase should be completed, tested, and documented before moving forward.

---

# Phase 0 - Project Foundation

## Goal

Create the foundation required for long-term development.

## Tasks

* Create project structure
* Setup build system
* Create documentation
* Establish coding standards
* Create plugin lifecycle
* Setup configuration system
* Create testing framework

## Completion Requirements

* Project builds successfully
* Plugin loads correctly
* Core systems initialize
* Documentation exists

Status:

**Planned**

---

# Phase 1 - Core Framework

## Goal

Create the internal engine that powers WOLBuild.

## Systems

### Main Plugin

Responsibilities:

* Startup
* Shutdown
* System registration
* Dependency loading

---

### Configuration System

Responsibilities:

* Load configuration
* Manage settings
* Provide defaults
* Handle updates

---

### Service Manager

Responsibilities:

* Register services
* Access shared systems
* Control lifecycle

---

### Module Manager

Responsibilities:

* Load modules
* Enable modules
* Disable modules
* Track module status

---

## Completion Requirements

* Core architecture functional
* Modules can register
* Configuration works
* Services communicate correctly

Status:

**Planned**

---

# Phase 2 - Builder System

## Goal

Create the primary builder experience.

## Features

### Builder Mode

Includes:

* Enter builder mode
* Exit builder mode
* Builder permissions
* Builder sessions

---

### Builder Tools

Includes:

* Building tools
* Utility items
* Faster placement
* Building assistance

---

### Build Protection

Includes:

* Protected areas
* Builder-only zones
* Permission checks

---

## Completion Requirements

* Builders can enter workflow
* Tools function correctly
* Permissions are secure

Status:

**Planned**

---

# Phase 3 - Schematic System

## Goal

Create a complete build saving and loading system.

## Features

* Save structures
* Load structures
* Organize schematics
* Preview schematics
* Manage permissions

---

## Future Possibilities

* Community sharing
* Schematic marketplace
* Build libraries

---

## Completion Requirements

* Reliable saving
* Reliable loading
* Storage system complete

Status:

**Planned**

---

# Phase 4 - Asset System

## Goal

Create a resource library for builders.

## Features

* Asset categories
* Asset browser
* Templates
* Building collections

---

## Asset Types

Examples:

* Structures
* Decorations
* Terrain designs
* Interior designs
* Redstone systems

---

## Completion Requirements

* Assets can be stored
* Assets can be searched
* Builders can access resources

Status:

**Planned**

---

# Phase 5 - Preview Systems

## Goal

Allow builders to visualize changes before placing them.

## Features

### Hologram Preview

* Structure previews
* Placement guides
* Location markers

---

### Build Assistance

* Alignment helpers
* Measurements
* Visual indicators

---

## Completion Requirements

* Preview system works
* Performance is acceptable

Status:

**Planned**

---

# Superseded preliminary phase - Optional WeGo Integration

## Goal

Provide an optional adapter to an installed WeGo ecosystem without source-code assumptions.

## Features

Potential integrations:

* Builder ranks
* Creator permissions
* Team systems
* Build approvals
* Server workflows

---

## Completion Requirements

* Secure API connections
* Standalone-safe optional mapping
* Optional compatibility validation

Status:

**Planned**

---

# Phase 7 - Advanced Creator Platform

## Goal

Transform WOLBuild from a plugin into a creator ecosystem.

Possible Features:

## AI Building Assistance

Examples:

* Build suggestions
* Design help
* Pattern generation
* Planning assistance

---

## Builder Collaboration

Examples:

* Teams
* Shared projects
* Build history
* Reviews

---

## Creator Marketplace

Examples:

* Sell creations
* Share designs
* Community libraries

---

## Automated Construction

Examples:

* Build assistants
* Template deployment
* Smart placement systems

---

Status:

**Future Development**

---

# Development Rules

## Do Not Skip Foundations

Advanced features should not be built before the systems they depend on exist.

---

## Stability Over Speed

A working system is better than a large unfinished system.

---

## Documentation Is Required

Every major feature should include:

* Documentation
* Configuration details
* Usage examples

---

## Testing Is Required

New systems should include:

* Unit tests
* Integration tests
* Performance checks

---

# Current Project Status

Current Phase:

**Phase 9 complete — Optional WeGo Integration. All 9 phases of the Final implementation sequence are now complete.** (this status uses the Final implementation sequence numbering above, not the superseded preliminary numbering below)

Completed:

* Repository structure and documentation created
* Phase 1: Core Plugin Foundation (Gradle/Paper bootstrap, module system, service registry, configuration framework, logging, WorldEdit/LuckPerms detection, API foundation)
* Phase 2: Configuration, Storage, Permissions (typed `database` config, SQLite repository/migration boundary, audit log, real LuckPerms permission resolution, layered authorization service per ADR-007)
* Phase 3: WorldEdit Integration (`WorldEditService` capability adapter -- selection, clipboard, paste, undo/redo, session management -- behind provider-neutral types; FAWE support unaffected since nothing outside the adapter touches WorldEdit types)
* Phase 4: Builder Engine (`BuilderModule` -- the first real feature module -- session lifecycle, permission-gated operations framework routed through `WorldEditService`/`AuthorizationService`, session-scoped selection/clipboard/paste-request/undo/redo, cancellable session/operation events; see docs/ARCHITECTURE_REVIEW.md "Post-Phase-4 clarification" for the Clipboard ownership split with the future Schematic/Placement module)
* Phase 5: GUI Framework (`GuiModule` -- shared menu lifecycle/registration/navigation/click-revalidation per ADR-003, `MainMenu` + `BuilderMenu` foundations, `NotificationDispatcher`, cancellable `MenuOpenEvent`/`MenuCloseEvent`; `/build` command wiring deliberately deferred to design together with this layer, per owner decision)
* Phase 6: Schematic System (`SchematicModule` -- `SchematicService` save/load/confirm/cancel, `SqliteSchematicRepository` metadata+payload storage, `WorldEditService` extended with schematic capture/load capability, cancellable `SchematicPlacementPlanEvent` plus observational `SchematicSavedEvent`/`SchematicPlacementCommittedEvent`; `WorldEditService.paste(...)` is only ever called from `SchematicService#confirm`, never from `#load` -- no destructive placement without confirmation, per ADR-005)
* Phase 7: Asset Library (`AssetModule` -- `AssetService` save/get/search with pagination and tag/type/scope/owner filtering, `linkedSchematicId` asset-to-schematic reference per ADR-004; `FavoritesService`/`RecentsService` as the first real shared cross-catalog overlays, both storage-backed; Item Browser deliberately not built this phase, see docs/ARCHITECTURE_REVIEW.md "Post-Phase-7 clarification")
* Phase 8: Project System (`ProjectModule` -- `ProjectService` create/get/listForMember, membership add/remove gated by both the base `wolbuild.projects.manage` permission and the actor's project role per ADR-007's layered-authorization principle, `PROJECT` scope added to Schematic/Asset via new non-destructive migrations; observational `ProjectStateChangedEvent`/`ProjectMemberAddedEvent`; `ProjectSession` and collaboration approval workflows deliberately not built this phase, see docs/ARCHITECTURE_REVIEW.md "Post-Phase-8 clarification")
* Phase 9: Optional WeGo Integration (`WeGoModule` -- `WeGoHook` detection-only health reporting; `WeGoMappingService`/`WeGoMappingManager`/`SqliteWeGoMappingRepository` implement explicit, administrator-defined identity mapping, `wolbuild.admin`-gated on every method including reads; no WeGo API dependency exists anywhere in this codebase, satisfying "no source-code access assumption" literally -- see docs/ARCHITECTURE_REVIEW.md "Post-Phase-9 clarification")

Next:

* No further roadmap phases remain. Open, owner-scoped follow-on work (commands/GUI entry points for every service built across Phases 4-9, `ProjectSession`, WeGo authority-mode wiring, and the other items in docs/ARCHITECTURE_REVIEW.md's "Remaining decisions") is tracked there and in memory/known-issues.md, not as a numbered phase.

## WorldEdit Tools expansion (post-Phase-9, lettered not numbered -- see docs/features/WorldEdit-Tools.md)

The GUI-driven WorldEdit tool suite (tool framework, Pattern Library, Selection Wand, visual selection, Set/Replace) is tracked as its own lettered sequence rather than folded into the nine numbered phases above, since it builds on top of an already-complete foundation rather than being part of it.

* **Phase A -- done**: tool framework skeleton, Selection GUI, wand configuration, position 1/2, non-destructive particle selection visualization, Pattern Library, basic Set/Replace, a hard-cap safety guard on operation volume.
* **Phase B -- not started**: richer Clipboard screen (copy/cut/paste with rotate/flip), schematic/clipboard ghost-preview visualization before paste.
* **Phase C -- not started**: brushes, terrain tools, full mask system (needs free-text mask entry, which needs a text-capture mechanism this GUI framework doesn't have yet).
* **Phase D -- not started**: presets, a WorldEdit history browser GUI, async/queued execution with progress and cancellation for very large operations.
