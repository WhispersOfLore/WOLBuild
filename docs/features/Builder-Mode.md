# Builder Mode

## Overview

Builder Mode is the foundation of the WOLBuild builder experience.

## Engineering Specification

### Purpose, goals, and workflow

Builder Mode establishes a managed session after `/build` or Builder GUI request: validate capability/scope, start session, apply approved tools/HUD, then remove managed state on exit, disconnect, timeout, or revocation.

### Technical design and data model

`BuilderSession {id, actor, state, projectId, permissionsRevision, inventoryHandle, startedAt}` is authoritative server state. State transitions are explicit: inactive, activating, active, restricted, ending, ended.

### GUI, commands, configuration, events, and integrations

Builder GUI is the primary controller; `/build on|off|info` is fallback. Configure session timeout, flight/inventory policy, default HUD, allowed worlds, and cleanup behavior. Emit enable/disable/session lifecycle events; optional WorldGuard and WeGo adapters may contribute scoped policy only.

### Permissions, security, performance, and future expansion

Require `wolbuild.builder.mode`; recheck on sensitive actions and invalidate stale session UI. Snapshot/restore managed inventory safely, avoid periodic heavy checks, and audit transitions. Future role tiers use policy, not duplicate modes.

## Superseded preliminary notes

The remainder of this document is retained as historical planning context only and predates the Engineering Specification above. It is not an implementation source. Where it conflicts with the Engineering Specification — the `/build mode enable|disable` command form (superseded by `/build on|off|info`), permission node names, or the session data model — the Engineering Specification governs.

It provides approved builders with a dedicated workflow containing:

* Builder tools
* Permissions
* Sessions
* Build utilities
* Project access

The goal is to create a controlled environment where builders can create efficiently while protecting server resources.

---

# Goals

Builder Mode should provide:

* A clear builder workflow
* Safe building permissions
* Access to builder tools
* Project awareness
* Integration with other WOLBuild systems

---

# Entering Builder Mode

Builders can enter Builder Mode through:

* Command
* GUI
* Server systems
* Administrative approval

Example:

```text id="q6ym8r"
/build mode enable
```

When enabled:

* Builder session starts
* Builder tools become available
* HUD activates
* Permissions are checked

---

# Leaving Builder Mode

Example:

```text id="e1x1m7"
/build mode disable
```

When disabled:

* Temporary tools are removed
* Session ends
* Builder-only features are closed

---

# Builder Session

Each Builder Mode activation creates a session.

A session tracks:

* Builder identity
* Start time
* Active project
* Tools used
* Changes made

Example:

```yaml id="v4zv0x"
session:

  builder:
    uuid: player_uuid

  started:
    timestamp

  project:
    Castle_Project

  status:
    active
```

---

# Builder Permissions

Builder Mode requires permission checks.

Examples:

```text id="48e0z6"
wolbuild.builder.use

wolbuild.builder.tools

wolbuild.builder.projects

wolbuild.builder.admin
```

---

# Builder States

A builder can have different states.

## Inactive

Normal player state.

---

## Active

Builder Mode enabled.

Access:

* Tools
* HUD
* Builder systems

---

## Restricted

Builder Mode active but with limited permissions.

Example:

* Trial builders
* New team members

---

## Admin

Full builder access.

---

# Builder Tools Integration

When Builder Mode activates:

Possible tools:

* Builder Wand
* Selection tools
* Preview tools
* Asset browser tools

Tools should be automatically managed.

---

# Builder Inventory

Builder Mode may provide a dedicated inventory layout.

Example:

```text id="k1eq9u"
[ Wand ]
[ Preview ]
[ Assets ]
[ Tools ]
[ Settings ]
```

Requirements:

* Prevent accidental loss
* Restore previous inventory
* Respect permissions

---

# Build Protection

Builder Mode should integrate with protection systems.

Possible protections:

* Allowed build zones
* Project boundaries
* Permission checks
* Region restrictions

---

# Builder HUD Integration

When active:

HUD displays:

* Builder status
* Active project
* Current tool
* Session information

---

# Project Integration

Builder Mode connects builders to projects.

Example:

Builder enters:

```text id="b9d3g7"
Medieval City Project
```

Systems loaded:

* Approved assets
* Team permissions
* Build area
* Project settings

---

# Events

Builder Mode should provide events.

Examples:

```java id="0ud8tb"
BuilderModeEnableEvent

BuilderModeDisableEvent

BuilderSessionStartEvent

BuilderSessionEndEvent
```

---

# Logging

Important actions should be recorded.

Examples:

* Entered Builder Mode
* Started project
* Used restricted tool
* Modified settings

---

# Configuration

Example:

```yaml id="xk7yq3"
builder-mode:

  enabled: true

  session-timeout: 30

  restore-inventory: true

  enable-hud: true
```

---

# Future Features

Possible additions:

* Builder ranks
* Builder experience levels
* Builder statistics
* Team permissions
* Build reputation
* Builder achievements

---

# Design Rules

Builder Mode should always prioritize:

* Safety
* Control
* Efficiency
* Simple workflow

A builder should enter the mode and immediately know how to create.

---

# Current Status

Status:

**Feature Design Phase**

Builder Mode specification is complete and ready for implementation planning.
