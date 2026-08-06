# Builder HUD

## Overview

The WOLBuild Builder HUD is a real-time information interface designed to help builders stay informed while creating.

## Engineering Specification

### Purpose, workflow, and data

HUD presents a read-only `HudState {session, project, tool, selectionSummary, preview}` while Builder Mode is active. Builders adjust personal visibility/layout in Settings; contextual changes refresh affected fields rather than polling every tick.

### Technical design considerations

The HUD renderer consumes immutable snapshots and uses an event-coalesced scheduler; it never queries storage or mutable provider APIs on a display tick.

### Commands, GUI, configuration, API, and integrations

`/build hud` toggles permitted HUD visibility. Configure channels, sections, update rate, privacy, and default layout. Builder/session/preview events drive refresh; integrations may contribute sanitized optional fields through a registered provider.

### Permissions, security, performance, and expansion

Require `wolbuild.builder.hud`; never show inaccessible project or staff data. Rate-limit rendering and clear state on logout/world/project change. Future widgets must satisfy the same budget and privacy contract.

## Superseded preliminary notes

The remainder of this document is retained as historical planning context only and predates the Engineering Specification above. It is not an implementation source. Where it conflicts with the Engineering Specification — permission node names or the HUD data model — the Engineering Specification governs.

The HUD provides important information without interrupting the building workflow.

The goal is to give builders the tools they need while keeping the Minecraft experience clean and immersive.

---

# Goals

The Builder HUD should provide:

* Build information
* Active tools
* Project status
* Player information
* Quick controls

The HUD should improve workflow without becoming distracting.

---

# HUD Design Principles

## Minimal

The HUD should only display useful information.

Avoid:

* Excessive text
* Unnecessary notifications
* Screen clutter

---

## Customizable

Builders should be able to control:

* Enabled sections
* Position
* Visibility
* Update frequency

---

## Context Aware

The HUD should change based on what the builder is doing.

Examples:

* Building
* Selecting
* Previewing
* Managing assets

---

# HUD Components

## Builder Status

Displays current builder state.

Example:

```text id="e1v7v8"
Builder Mode: ACTIVE

Project:
Castle Expansion

Session:
01:42:15
```

---

## Active Tool

Shows currently equipped WOLBuild tool.

Example:

```text id="5q4m5d"
Tool:

Builder Wand

Mode:
Selection
```

---

## Selection Information

Displays current selection data.

Example:

```text id="h4g2xa"
Selection:

Position 1:
100, 64, 200

Position 2:
150, 80, 250

Size:
51 x 17 x 51
```

---

## Project Information

Displays active project information.

Example:

```text id="qv0t1p"
Project:

Medieval City

Status:
Building

Team:
4 Members
```

---

## Preview Status

Displays preview information.

Example:

```text id="e5cx6q"
Preview:

Castle Tower

Placement:
Ready

Confirm:
Shift + Click
```

---

# Display Methods

Possible display options:

## Boss Bar

Used for:

* Simple status
* Progress
* Temporary information

---

## Scoreboard

Used for:

* Persistent builder information

---

## Action Bar

Used for:

* Quick messages
* Tool states

---

## Custom GUI

Used for:

* Detailed information

---

# HUD Layout

Example:

```text id="8e6c0w"
+-------------------------+

WOLBuild

Mode:
Builder

Project:
Castle

Tool:
Selection Wand

Selection:
50x20x50

+-------------------------+
```

---

# Update System

The HUD should not constantly update unnecessarily.

Requirements:

* Efficient refresh system
* Configurable update rate
* Event-based updates when possible

Examples:

Update when:

* Tool changes
* Selection changes
* Project changes

Avoid:

* Updating every tick without reason

---

# Permissions

Possible permissions:

```text id="d1k3x5"
wolbuild.hud.use

wolbuild.hud.manage

wolbuild.hud.admin
```

---

# Configuration

Possible settings:

```yaml id="0m3q4u"
hud:

  enabled: true

  update-rate: 20

  show-project: true

  show-tool: true

  show-selection: true
```

---

# Integration With Other Systems

The Builder HUD connects with:

## Builder Mode

Displays current builder state.

---

## Builder Tools

Displays active tools.

---

## Project Sessions

Displays project information.

---

## Preview Mode

Displays preview controls.

---

# Future Features

Possible additions:

* Custom layouts
* Drag-and-drop HUD editor
* Team status
* Build progress tracking
* Performance monitoring
* Voice assistant integration

---

# Design Rules

The Builder HUD should:

* Help builders
* Stay out of the way
* Provide useful information
* Never slow down building

---

# Current Status

Status:

**Feature Design Phase**

Builder HUD behavior is documented and ready for implementation planning.
