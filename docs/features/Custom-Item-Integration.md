# Custom Item Integration

## Overview

The WOLBuild Custom Item Integration system allows builders to use custom Minecraft items and materials inside the WOLBuild ecosystem.

## Engineering Specification

### Purpose, goals, and workflow

Provider-backed item metadata is normalized into Item Browser records. Builders search/select an entitled item; WOLBuild resolves it lazily through the provider and records personal recent/favorite usage.

### Technical design and data model

`CustomItemDescriptor {providerId, externalId, canonicalId, display, category, tags, availability}` excludes provider runtime objects and is revisionable.

### Commands, GUI, configuration, events, and integrations

`/items` opens the browser; direct provider commands remain provider-owned. Configure enabled providers, ID allow/deny lists, categories, cache TTL, and fallback. Emit provider health and item-resolution events; ItemsAdder is optional, with future adapters using the same contract.

### Permissions, security, performance, and future expansion

Require item/resource policy at selection and grant; validate canonical IDs and inventory outcomes. Cache metadata only, isolate provider failures, and avoid synchronous provider scans. Asset-pack publishing needs moderation/ownership rules.

## Superseded preliminary notes

The remainder of this document is retained as historical planning context only and predates the Engineering Specification above. It is not an implementation source. Where it conflicts with the Engineering Specification — permission node names, data/storage shape, or third-party providers not listed in `docs/DEPENDENCIES.md` (e.g. Oraxen, which is not an approved dependency) — the Engineering Specification governs.

The goal is to make custom content feel like a natural part of the builder workflow.

This system allows integration with:

* Custom materials
* Decorative items
* Resource-pack systems
* External item plugins

---

# Goals

The Custom Item Integration system should provide:

* Easy access to custom items
* Compatibility with popular plugins
* Organized item browsing
* Builder-friendly workflows
* Future expansion support

---

# Supported Systems

Potential integrations:

## ItemsAdder

Purpose:

Support custom blocks, items, and resource-pack content.

Possible uses:

* Custom building materials
* Decorative blocks
* Furniture
* Special assets

---

## Oraxen

Purpose:

Support custom resource-pack items and blocks.

Possible uses:

* Building materials
* Decorative objects
* Creator assets

---

## Native Minecraft Items

Purpose:

Support standard Minecraft blocks and items.

Examples:

* Stone
* Wood
* Glass
* Decorations

---

# Item Registry

WOLBuild should maintain an internal item registry.

Example:

```yaml id="y2p6c8"
item:

  id:
    medieval:stone_wall

  name:
    Medieval Stone Wall

  provider:
    ItemsAdder

  category:
    Building

  tags:
    - stone
    - medieval
```

---

# Item Categories

Items should be organized.

Example:

```text id="w7c1mz"
Items

├── Building Blocks
├── Decorations
├── Furniture
├── Nature
├── Lighting
├── Custom
└── Favorites
```

---

# Item Browser Integration

Custom items should appear inside the Item Browser.

Features:

* Search
* Categories
* Preview
* Favorites
* Recently used items

---

# Builder Workflow

Example:

```text id="r8m3f4"
Builder Mode

      |

Open Item Browser

      |

Search:
"Medieval Lamp"

      |

Preview Item

      |

Use In Build
```

---

# Permissions

Possible permissions:

```text id="k5r9n2"
wolbuild.items.use

wolbuild.items.custom

wolbuild.items.manage

wolbuild.items.admin
```

---

# Compatibility Rules

External integrations should:

* Fail safely
* Detect availability
* Avoid hard dependencies
* Provide fallback behavior

Example:

```text id="j3x7v9"
ItemsAdder detected.

Custom items enabled.

```

Without plugin:

```text id="s6q1p8"
ItemsAdder not detected.

Using vanilla items only.
```

---

# Item Metadata

Custom items may contain:

* Creator
* Source plugin
* Category
* Version
* Tags
* Permissions

---

# Preview Support

Custom items should work with:

* Hologram previews
* Asset previews
* Build previews

---

# Storage

Possible stored information:

* Item definitions
* Categories
* Favorites
* Usage history

---

# Future Features

Possible additions:

## Custom Asset Packs

Servers can create themed collections.

---

## Community Libraries

Builders can share custom materials.

---

## AI Recommendations

Future systems may suggest:

* Matching blocks
* Color combinations
* Building styles

---

# Design Rules

Custom Item Integration should:

* Feel native
* Remain modular
* Avoid forcing dependencies
* Protect server stability

---

# Current Status

Status:

**Feature Design Phase**

Custom Item Integration specification is complete and ready for implementation planning.
