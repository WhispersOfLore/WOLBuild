# Favorites System

## Overview

The WOLBuild Favorites System allows builders to save frequently used resources for quick access.

## Engineering Specification

### Purpose, goals, and workflow

Favorites are personal pointers to assets, schematics, items, tools, or projects. A builder toggles a favorite from a resource detail/context menu and opens it through a scoped Favorites filter; removal is immediate and recoverable only through re-add.

### Technical design and data model

`Favorite {playerUuid, resourceType, resourceId, createdAt, ordinal}` stores no copied resource metadata and resolves access live.

### Commands, GUI, configuration, events, and integrations

`/wolbuild favorites` is fallback; browsers provide the primary filter. Configure maximum entries, types, sort default, and sharing disabled-by-default. Emit added/removed/cleared events; all catalog providers may supply opaque resource IDs.

### Permissions, security, performance, and future expansion

Favorite ownership is personal; access is rechecked when displayed/used, preventing private-resource leakage. Use bounded indexed lists and batched writes. Team favorites need explicit visibility/role policy.

### Implementation status

**Foundation implemented as of Phase 7** (`FavoritesService`/`SqliteFavoritesRepository`): add/remove/list, opaque `(resourceType, resourceId)` pointers, no copied metadata, natural-key uniqueness (favoriting twice is a no-op). No dedicated permission node -- gated by the base `wolbuild.use` node per docs/ARCHITECTURE_REVIEW.md's "extend the table first" rule. No `ordinal` (manual reordering) or configured max-entries/sort-default/events yet -- newest-first ordering by `createdAt` is the only sort today.

**Player-experience layer (post-Phase-9)**: a cross-catalog `FavoritesMenu` (reachable from the Main Menu and `/assets favorites`) lists every favorite, resolving a display name through whichever catalog service owns that `resourceType` ("schematic"/"asset"); clicking an entry un-favorites it. `AssetMenu`'s own browse view separately favorites an asset on click, feeding the same underlying list.

## Superseded preliminary notes

The remainder of this document is retained as historical planning context only and predates the Engineering Specification above. It is not an implementation source. Where it conflicts with the Engineering Specification — permission node names or the per-favorite storage model — the Engineering Specification governs.

The purpose of this system is to reduce repeated searching and create a personalized builder workflow.

Favorites can include:

* Assets
* Schematics
* Items
* Tools
* Projects

---

# Goals

The Favorites System should provide:

* Fast access to commonly used resources
* Personal customization
* Improved building speed
* Integration with other WOLBuild systems

---

# Favorite Types

## Asset Favorites

Builders can save frequently used assets.

Examples:

* Trees
* Structures
* Decorations
* Templates

---

## Schematic Favorites

Builders can save frequently used schematics.

Examples:

* Castle walls
* Houses
* Roads
* Bridges

---

## Item Favorites

Builders can save commonly used materials.

Examples:

* Building blocks
* Custom items
* Decorative items

---

## Project Favorites

Builders can pin important projects.

Examples:

* Current builds
* Team projects
* Long-term creations

---

# Favorite Storage

Favorites should be stored per builder.

Example:

```yaml
favorites:

  player:
    uuid: player_uuid

  assets:

    - medieval_tree

    - castle_gate

  schematics:

    - city_wall

  items:

    - custom_lamp
```

---

# User Interface

Favorites should be accessible from:

* Asset Browser
* Item Browser
* Schematic Browser
* Main Builder Menu

Example:

```text
+----------------------+

Favorites

★ Castle Gate
★ Oak Tree Pack
★ Medieval Lamp

+----------------------+
```

---

# Adding Favorites

Builders should be able to add favorites through:

* Right-click menus
* Context actions
* Commands
* GUI options

Example:

```text
Add To Favorites ✓
```

---

# Removing Favorites

Builders should be able to remove items easily.

Example:

```text
Remove Favorite
```

---

# Sorting

Favorites may support sorting options.

Possible sorting:

* Recently added
* Recently used
* Alphabetical
* Category

---

# Recent Usage Integration

Favorites should work with the Recent Items system.

Example:

Builder uses:

```text
Castle Wall
```

System can suggest:

```text
Recently Used
Castle Wall
```

---

# Permissions

Possible permissions:

```text
wolbuild.favorites.use

wolbuild.favorites.manage

wolbuild.favorites.admin
```

---

# Configuration

Example:

```yaml
favorites:

  enabled: true

  max-favorites: 100

  allow-sharing: false
```

---

# Sharing

Future possibilities:

Builders may share favorites with:

* Teams
* Projects
* Communities

Example:

```text
Team Favorites

★ Medieval Collection
★ City Decorations
★ Terrain Pack
```

---

# Integration With Other Systems

## Asset Library

Provides favorite assets.

---

## Item Browser

Provides favorite items.

---

## Schematic Library

Provides favorite schematics.

---

## Builder HUD

May display quick favorites.

---

# Future Features

Possible additions:

* Favorite collections
* Team favorites
* Public favorites
* Recommended favorites
* AI suggested favorites

---

# Design Rules

Favorites should always prioritize:

* Speed
* Personalization
* Organization
* Simplicity

The system should reduce searching, not add another management task.

---

# Current Status

Status:

**Feature Design Phase**

Favorites System specification is complete and ready for implementation planning.
