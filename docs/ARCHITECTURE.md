# WOLBuild Architecture

## Overview

WOLBuild is designed as a standalone, modular Minecraft/Paper builder platform. WeGo is an optional integration only and is not part of the core runtime architecture.

The architecture separates the project into independent systems that communicate through clearly defined interfaces.

The goal is to create a scalable builder ecosystem that can grow from a simple building toolkit into a complete creator platform.

---

# Architectural Goals

## Modularity

Each feature should operate as its own module.

Examples:

* Builder system
* Schematic system
* Asset system
* Hologram system
* Integration systems

Modules should be able to evolve independently without breaking the core.

---

## Stability

The core system should remain stable while features are added.

Core responsibilities:

* Plugin lifecycle
* Configuration
* Services
* Event handling
* Data management

---

## Performance

WOLBuild must be designed for multiplayer environments.

Performance requirements:

* Avoid blocking the main server thread
* Use asynchronous operations where appropriate
* Efficiently manage memory
* Minimize unnecessary calculations
* Clean up unused resources

---

# System Architecture

WOLBuild follows a layered architecture.

```
WOLBuild

│
├── Core Layer
│
├── Plugin Layer
│
├── Module Layer
│
├── API Layer
│
├── Integration Layer
│
└── Storage Layer
```

---

# Core Layer

Location:

```
core/
```

The Core Layer is the foundation of WOLBuild.

Responsibilities:

* Plugin initialization
* Service registration
* Configuration loading
* Module management
* Internal communication

The Core Layer should contain no Minecraft-specific feature logic.

It provides the framework that other systems use.

---

# Plugin Layer

Location:

```
plugin/
```

The Plugin Layer connects WOLBuild to Minecraft.

Responsibilities:

* Commands
* Listeners
* Permissions
* Menus
* Player interaction

This layer handles communication between Minecraft events and WOLBuild systems.

---

# Module Layer

Location:

```
modules/
```

Modules contain individual WOLBuild features.

Each module should contain:

* Logic
* Managers
* Services
* Configuration
* Events

Example:

```
modules/
└── schematic/
    ├── SchematicManager
    └── SchematicStorage
```

---

# Planned Modules

The module list below is preliminary design brainstorming. `docs/ARCHITECTURE_AUDIT.md` ("Module boundaries") is the authoritative, final module layout — it folds Hologram rendering into Schematic/placement and Item browsing into Assets, and adds a Projects module not listed here. Use the audit document's boundaries when implementing.

## Builder Module

Purpose:

Manage builder workflows.

Responsibilities:

* Builder mode
* Sessions
* Tools
* Restrictions
* Builder permissions

---

## Schematic Module

Purpose:

Manage saved structures.

Responsibilities:

* Saving builds
* Loading builds
* Organization
* Import/export

---

## Asset Module

Purpose:

Manage reusable building resources.

Responsibilities:

* Asset storage
* Categories
* Searching
* Browsing

---

## Hologram Module

Purpose:

Provide visual previews.

Responsibilities:

* Structure previews
* Placement guides
* Markers

---

## Item Module

Purpose:

Manage custom building resources.

Responsibilities:

* Item browsing
* Categories
* Custom items

---

# API Layer

Location:

```
api/
```

The API provides controlled access to WOLBuild systems.

External plugins should interact through the API instead of accessing internal classes directly.

Example:

```
External Plugin
        |
        |
    WOLBuild API
        |
        |
   Internal Systems
```

---

# Integration Layer

Location:

```
integrations/
```

Handles primary and optional external connections through isolated adapters.

Planned integrations:

## WorldEdit

Purpose:

Advanced building operations.

Status: **Required primary integration** for selection, clipboard, transform, schematic capture/load, and execution baseline.

---

## LuckPerms

Purpose:

Permission and group resolution for WOLBuild's layered authorization.

Status: **Required primary integration**. WOLBuild retains project, resource, and scope policy evaluation.

---

## PlaceholderAPI

Purpose:

Allow WOLBuild information to be displayed externally.

---

## Optional WeGo Integration

Purpose:

Optionally connect an installed WeGo ecosystem with WOLBuild through a runtime adapter.

Status: **Optional integration**. WOLBuild must start and run every core workflow when WeGo is absent; no WeGo source-code access is assumed.

Possible integrations:

* Builder ranks
* Creator systems
* Server permissions
* Build management

---

# Storage Layer

Location:

```
database/
```

Responsible for persistent information.

Potential stored data:

* Builder profiles
* Schematics
* Assets
* Preferences
* Build history

Storage should support future expansion.

---

# Event System

WOLBuild uses events for communication between systems.

Example:

```
Player enters Builder Mode

        |
        v

BuilderModule

        |
        v

BuilderModeEnabledEvent

        |
        v

Other systems respond
```

Events prevent unnecessary dependencies between modules.

---

# Service Pattern

Major systems should use services.

Example:

```
SchematicService

    |
    |
SchematicManager

    |
    |
Storage Provider
```

Benefits:

* Cleaner code
* Easier testing
* Replaceable systems
* Better organization

---

# Dependency Rules

The following rules apply:

## Core

Can depend on:

* Nothing outside core utilities

---

## Modules

Can depend on:

* Core
* API

Should not directly depend on other modules.

---

## Plugin Layer

Can depend on:

* Core
* API
* Modules

---

## Integrations

Can depend on:

* API
* Optional external plugins

---

# Development Rules

## Documentation First

Major systems should have documentation before implementation.

---

## Keep Systems Separate

Avoid creating large classes that handle everything.

Prefer:

```
Manager
Service
Handler
Listener
Repository
```

---

## Future Proofing

New features should be added through modules whenever possible.

The architecture should support future additions such as:

* AI building assistants
* Build marketplaces
* Team collaboration
* Creator tools
* Automated construction systems

---

# Current Architecture Status

Status:

**Initial Design Phase**

The structure has been created.

Implementation will begin with the Core Layer.
