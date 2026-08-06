# WOLBuild

## Standalone Paper Builder Platform

WOLBuild is a professional standalone Minecraft/Paper builder platform. It can optionally integrate with the WeGo ecosystem, but it does not require WeGo or access to WeGo source code.

Its purpose is to provide builders with a powerful, organized, and expandable environment for creating, managing, previewing, and deploying builds.

WOLBuild focuses on giving builders the tools they need without unnecessary complexity:

* Builder mode management
* Advanced building tools
* Schematic management
* Asset libraries
* Hologram previews
* Custom item browsing
* Optional WeGo server integration
* Permission-controlled builder workflows

---

# Vision

Building should feel like creating, not fighting the tools.

WOLBuild aims to become a complete builder operating system inside Minecraft — a place where builders can:

* Enter a dedicated creative workflow
* Access organized building resources
* Preview structures before placement
* Save and share creations
* Collaborate with other builders
* Work faster and more accurately

The goal is not just another Minecraft plugin.

The goal is a complete builder experience.

---

# Core Features

## Builder Mode

A dedicated environment for approved builders.

Features:

* Builder permissions
* Building sessions
* Protected build areas
* Specialized tools
* Builder utilities
* Workflow management

---

## Building Tools

WOLBuild provides enhanced tools to improve construction speed and accuracy.

Planned tools include:

* Selection tools
* Copy/paste utilities
* Placement helpers
* Build assistants
* Undo/redo support
* Construction utilities

---

## Schematic System

A complete system for saving, loading, and managing structures.

Features:

* Save builds
* Load builds
* Organize schematics
* Preview structures
* Share creations

---

## Asset Library

A centralized collection of reusable building resources.

Examples:

* Structure templates
* Decorative builds
* Building components
* Design references
* Community creations

---

## Hologram Preview System

Builders can preview content before committing changes.

Features:

* Structure previews
* Placement visualization
* Build guides
* Location markers

---

## Custom Item Browser

A system for discovering and managing building resources.

Features:

* Searchable items
* Categories
* Builder favorites
* Custom asset support

---

# Project Structure

WOLBuild is organized into modular systems.

```
core/
    Main systems and framework

plugin/
    Minecraft plugin implementation

modules/
    Feature-based extensions

api/
    Developer API

integrations/
    External plugin connections

database/
    Persistent storage

assets/
    Builder resources

docs/
    Project documentation
```

---

# Design Principles

## Modular

Every major feature should exist as an independent module.

New systems should be able to be added without rewriting the foundation.

---

## Expandable

WOLBuild is designed to grow.

Future systems may include:

* Builder marketplaces
* Team workflows
* Build competitions
* Automated build assistance
* AI building helpers
* Optional ecosystem creator tools

---

## Performance First

WOLBuild should remain lightweight.

Goals:

* Minimal server impact
* Efficient storage
* Safe asynchronous operations
* Scalable architecture

---

## Developer Friendly

WOLBuild should be easy to extend.

Developers should have access to:

* Clear APIs
* Events
* Documentation
* Integration points

---

# Requirements

## Server

Recommended:

* Minecraft Paper
* Java 25+
* Modern Paper API

---

## Dependencies

Required integrations:

* WorldEdit
* LuckPerms

Optional integrations:

* PlaceholderAPI
* WeGo systems

---

# Installation

1. Download the latest WOLBuild release.
2. Place the plugin jar into the server plugins folder.
3. Restart the server.
4. Configure permissions and settings.
5. Begin building.

---

# Permissions

Permissions will follow a structured format.

Example:

```
wolbuild.builder
wolbuild.admin
wolbuild.assets
wolbuild.schematic
```

---

# Commands

Planned commands:

```
/build
/schematic
/assets
/wolbuild
```

Command documentation will expand as features are implemented.

---

# Development Roadmap

## Phase 1 - Foundation

* Project structure
* Core framework
* Configuration system
* Documentation

## Phase 2 - Builder Tools

* Builder mode
* Tools
* Permissions
* Workflow systems

## Phase 3 - Content Systems

* Schematics
* Assets
* Item browser
* Previews

## Phase 4 - Optional WeGo Integration

* Optional ecosystem context mapping
* Standalone-safe adapter health
* No source-code assumptions

## Phase 5 - Advanced Features

* Automation
* AI assistance
* Creator ecosystem

---

# Contributing

WOLBuild is built with the goal of creating the best possible builder experience.

Contributions should focus on:

* Clean architecture
* Performance
* Stability
* Documentation
* User experience

---

# License

License information will be added as the project develops.

---

# Project Status

Current Status:

**Phase 2 complete — Configuration, Storage, Permissions**

Phase 1 (Core Plugin Foundation) and Phase 2 (Configuration, Storage, Permissions) are implemented and tested; see docs/ROADMAP.md's "Current Project Status" for the authoritative, up-to-date phase tracking (the "Development Roadmap" phase list above is an early sketch superseded by docs/ROADMAP.md's Final implementation sequence).
