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

**Phase 2 complete — Configuration, Storage, Permissions** (this status uses the Final implementation sequence numbering above, not the superseded preliminary numbering below)

Completed:

* Repository structure and documentation created
* Phase 1: Core Plugin Foundation (Gradle/Paper bootstrap, module system, service registry, configuration framework, logging, WorldEdit/LuckPerms detection, API foundation)
* Phase 2: Configuration, Storage, Permissions (typed `database` config, SQLite repository/migration boundary, audit log, real LuckPerms permission resolution, layered authorization service per ADR-007)

Next:

* Phase 3: WorldEdit Integration
