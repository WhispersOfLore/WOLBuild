# Asset Library

## Overview

The WOLBuild Asset Library is a centralized system for managing reusable building resources.

## Engineering Specification

### Purpose, workflow, and data

Assets are scoped catalog records: `Asset {id, type, owner, scope, metadata, policy, payloadRef, revision}`. Builders browse/search, inspect detail, optionally favorite, then create a placement/load request; managers publish, edit, archive, or restore through explicit review screens.

### Technical, command, GUI, configuration, and API contract

`/assets` opens Asset Browser; no command grants unrestricted payload access. Configure sources, categories, quotas, search/pagination, retention, and provider enablement. AssetService exposes paginated metadata and typed mutations; events cover publish/update/archive/use. Asset records may reference schematics but do not duplicate payloads.

### Commands

`/assets` is the documented command entry point; management operations remain GUI-confirmed unless a future audited staff command is specified.

### Permissions, integrations, security, performance, and expansion

Require view/use/manage plus project/resource policy. Providers normalize external assets via adapters. Enforce ownership, revision/conflict checks, sanitization, and audit; cache metadata, stream payloads, and cap queries. Community sharing is future and needs explicit moderation policy.

### Implementation status

**Foundation implemented as of Phase 7** (`AssetService`/`SqliteAssetRepository`): `save`/`get`/`search` with pagination, tag/type/scope/owner filtering, and an optional `linkedSchematicId` reference. No provider adapters (external asset sources), revision/conflict handling, or archive/restore. The Item Browser (a separate, provider-adapter-backed catalog for vanilla/ItemsAdder items) was **not** built this phase despite docs/ARCHITECTURE_REVIEW.md's module-layout note that Assets and Items eventually share one module -- it needs its own optional-integration adapter (ItemsAdder) and still isn't scheduled.

**Player-experience layer (post-Phase-9)**: `/assets` command (no-args opens `AssetMenu`; `list`/`favorites` subcommands) and `AssetMenu` itself (browse with category/scope filters, favorite-on-click, a Recent tab) are now wired. No free-text search box -- there is no chat/anvil text-input mechanism anywhere in this GUI framework, so filtering is button-driven (category cycle, scope cycle), matching this doc's own "Prefer GUI" philosophy from docs/COMMANDS.md rather than a `/assets search <text>` command.

The remainder of this document is retained as historical planning context only and predates the Engineering Specification above. It is not an implementation source. Where it conflicts with the Engineering Specification — permission node names or the catalog data model — the Engineering Specification governs.

The purpose of the Asset Library is to allow builders to quickly discover, organize, and reuse high-quality building components.

The system transforms scattered building resources into an organized creator workspace.

---

# Goals

The Asset Library should provide:

* Easy resource discovery
* Organized categories
* Fast searching
* Personal collections
* Community resources
* Integration with builder workflows

---

# Asset Types

The Asset Library may contain:

## Structures

Examples:

* Houses
* Towers
* Castles
* Buildings
* Landmarks

---

## Decorative Assets

Examples:

* Trees
* Statues
* Furniture
* Landscaping elements

---

## Terrain Assets

Examples:

* Mountains
* Rivers
* Islands
* Terrain templates

---

## Design Components

Examples:

* Walls
* Bridges
* Roads
* Interior sections

---

# Asset Organization

Assets should support categories.

Example:

```text
Assets

├── Structures
│
├── Decorations
│
├── Terrain
│
├── Interiors
│
├── Templates
│
└── Community
```

---

# Asset Metadata

Each asset should contain information about itself.

Example:

```yaml
asset:

  name: Castle Entrance

  author: BuilderName

  category: Structures

  version: 1.0

  description: Medieval castle entrance design

  tags:
    - medieval
    - castle
    - entrance
```

---

# Asset Browser

The Asset Browser is the primary way builders interact with assets.

Features:

* Search
* Categories
* Favorites
* Recent items
* Preview
* Import

---

# Search System

Builders should be able to search using:

* Name
* Category
* Tags
* Author
* Materials

Example:

Search:

```text
castle
```

Results:

```text
Castle Gate
Castle Tower
Castle Wall
Castle Interior
```

---

# Favorites System

Builders should be able to save commonly used assets.

Features:

* Personal favorites
* Quick access
* Organization

Example:

```text
Favorites

★ Oak Tree Pack
★ Medieval Wall
★ Market Stall
```

---

# Recent Assets

Recently used assets should be tracked.

Purpose:

Allow builders to quickly return to frequently used resources.

---

# Asset Permissions

Access should be permission controlled.

Possible permissions:

```text
wolbuild.assets.use

wolbuild.assets.manage

wolbuild.assets.import

wolbuild.assets.admin
```

---

# Asset Loading

Assets should load efficiently.

Requirements:

* Avoid unnecessary memory usage
* Load resources when needed
* Cache frequently used assets
* Clean unused resources

---

# Asset Sources

Future asset sources may include:

## Server Assets

Created and managed by the server team.

---

## Builder Assets

Personal creations saved by builders.

---

## Community Assets

Shared resources from the creator community.

---

# Integration With Other Systems

The Asset Library should integrate with:

## Builder Mode

Builders can access assets while building.

---

## Schematic System

Assets may contain saved structures.

---

## Preview System

Assets can be previewed before placement.

---

## Project Sessions

Projects can use approved asset collections.

---

# Future Features

Possible expansions:

* Asset marketplace
* Asset ratings
* Creator profiles
* Asset versioning
* AI asset recommendations
* Automatic categorization

---

# Design Rules

The Asset Library should always prioritize:

* Organization
* Speed
* Simplicity
* Quality control

Builders should be able to find what they need quickly.

---

# Current Status

Status:

**Feature Design Phase**

The Asset Library specification is complete and ready for future implementation.
