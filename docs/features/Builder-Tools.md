# Builder Tools

## Overview

Builder Tools are the core interaction system that allows builders to work faster and more efficiently.

## Engineering Specification

### Purpose, goals, and workflow

Tools are registered actions available only in valid builder context. Builder selects a tool, receives HUD/visual feedback, supplies input, and is routed to selection, resource, preview, or utility workflows—never directly around placement policy.

### Technical design and data model

`ToolDefinition {id, capability, inputModes, permission, contexts}` and `ToolState {sessionId, toolId, mode, revision}` separate static definition from player state.

### GUI, commands, configuration, events, and integrations

Builder GUI/Hotbar selects tools; `/tools` is fallback. Configure enabled definitions, bindings, feedback, and limits. Emit activated/mode-changed/action-requested events; extensions contribute tools only through the public registry.

### Permissions, security, performance, and future expansion

Validate held control, session, scope, and permission for every input; prevent forged items from acting as tools. Rate-limit interactions and clean state on lifecycle exit. Tool packs require extension governance.

## Superseded preliminary notes

The remainder of this document is retained as historical planning context only and predates the Engineering Specification above. It is not an implementation source. Where it conflicts with the Engineering Specification — permission node names or the tool/state data model — the Engineering Specification governs.

The goal of WOLBuild tools is not to replace Minecraft building.

The goal is to enhance the builder workflow by providing professional creation utilities.

---

# Goals

Builder Tools should provide:

* Faster building workflows
* Better organization
* Safer editing
* Improved accuracy
* Integration with WOLBuild systems

---

# Tool Philosophy

## Easy To Access

Tools should be available when builders need them.

Access methods:

* Builder inventory
* Menus
* Commands
* Hotkeys

---

## Easy To Understand

Each tool should have:

* Clear purpose
* Simple controls
* Visual feedback

---

## Expandable

The tool system should support future additions.

New tools should be added without changing existing systems.

---

# Tool System

The tool system manages:

* Tool creation
* Tool permissions
* Tool behavior
* Tool states
* Tool settings

---

# Core Tools

## Builder Wand

Purpose:

Primary building interaction tool.

Possible features:

* Selection
* Area actions
* Build utilities
* Quick controls

Example:

```text id="f9x8re"
Right Click:
Select Point 1

Shift + Right Click:
Select Point 2
```

---

# Selection Tool

Purpose:

Create and manage build selections.

Features:

* Position selection
* Size calculation
* Region display
* Selection editing

Example:

```text id="r4r8xk"
Selection:

Point 1:
100,64,100

Point 2:
150,80,150

Volume:
125,000 blocks
```

---

# Preview Tool

Purpose:

Preview changes before applying them.

Features:

* Placement previews
* Structure visualization
* Confirm/cancel actions

Example:

```text id="b7t4j1"
Preview Active

Confirm:
Left Click

Cancel:
Right Click
```

---

# Asset Tool

Purpose:

Quick access to the Asset Library.

Features:

* Browse assets
* Search resources
* Place approved content

---

# Project Tool

Purpose:

Manage active projects.

Features:

* Project information
* Team access
* Build status

---

# Tool Inventory

Builder Mode may provide a dedicated tool layout.

Example:

```text id="z0v7jq"
Slot 1:
Builder Wand

Slot 2:
Selection Tool

Slot 3:
Preview Tool

Slot 4:
Asset Browser

Slot 5:
Project Tool
```

---

# Tool States

Tools may have different operating modes.

Example:

Builder Wand:

```text id="6i1k5t"
Mode:

Selection
Placement
Preview
Utility
```

---

# Visual Feedback

Tools should provide feedback through:

* Particles
* Sounds
* Messages
* HUD updates
* Visual markers

Feedback should remain configurable.

---

# Tool Permissions

Example permissions:

```text id="a0g6q8"
wolbuild.tools.use

wolbuild.tools.builder-wand

wolbuild.tools.preview

wolbuild.tools.admin
```

---

# Tool Safety

Tools should prevent accidental actions.

Examples:

* Confirmation prompts
* Undo support
* Permission checks
* Region validation

---

# Tool Configuration

Example:

```yaml id="v0px3k"
tools:

  builder-wand:

    enabled: true

    particles: true


  preview:

    enabled: true

    timeout: 60
```

---

# Integration With Other Systems

Builder Tools connect with:

## Builder Mode

Controls tool access.

---

## Builder HUD

Displays active tools.

---

## Schematic System

Uses tools for saving/loading.

---

## Preview System

Uses tools for visualization.

---

## Asset Library

Provides quick asset access.

---

# Future Tools

Possible additions:

## Terrain Tool

Advanced terrain shaping.

---

## Blueprint Tool

Create reusable build plans.

---

## Measurement Tool

Distance and size utilities.

---

## Lighting Tool

Manage build lighting.

---

## AI Builder Tool

Future assistance:

* Design suggestions
* Layout planning
* Material recommendations

---

# Development Rules

Tools should:

* Have one clear purpose
* Avoid unnecessary complexity
* Use shared systems
* Follow permission rules

---

# Current Status

Status:

**Feature Design Phase**

Builder Tools specification is complete and ready for future implementation.
