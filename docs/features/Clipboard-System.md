# Clipboard System

## Overview

The WOLBuild Clipboard System provides builders with a controlled way to copy, store, move, and reuse building selections.

## Engineering Specification

### Purpose, goals, and workflow

Copy validates a selection and captures temporary session/project data; Paste creates a transformed placement plan, optionally previews it, then delegates confirmation to Placement. Clear destroys the session handle.

### Technical design and data model

`Clipboard {id, owner, projectId, origin, dimensions, payloadRef, checksum, expiresAt}` is temporary by default; durable reuse is promoted through Schematic Save, not hidden clipboard persistence.

### GUI, commands, configuration, events, and integrations

Builder GUI exposes copy/paste/clear; `/clipboard copy|paste|clear` are fallbacks. Configure max volume, TTL, memory/disk staging, project sharing, and transform support. Emit copied, cleared, plan-created events; required WorldEdit captures/transforms, while optional FAWE may optimize compatible operations.

### Permissions, security, performance, and future expansion

Require copy/paste plus project/region policy; never share clipboard payload by default. Stream/cap payloads and clean expired handles. Shared clipboards require explicit ownership/audit design.

## Superseded preliminary notes

The remainder of this document is retained as historical planning context only and predates the Engineering Specification above. It is not an implementation source. In particular, "Paste" never means an immediate world change — Paste always creates a placement plan routed through Preview/Placement confirmation (see ADR-005 and Placement System) — and permission node names and the clipboard data model follow the Engineering Specification, not the legacy examples below.

The system is designed to support:

* Build duplication
* Structure movement
* Temporary storage
* Schematic workflows
* Asset creation

The Clipboard System acts as a bridge between building tools and larger content systems.

---

# Goals

The Clipboard System should provide:

* Reliable structure copying
* Safe placement
* Efficient storage
* Integration with schematics
* Integration with previews

---

# Core Concept

A clipboard stores a selected build area.

Example:

```text id="8y3xq1"
World Selection

        |
        v

Clipboard

        |
        v

New Location
```

---

# Clipboard Data

A clipboard should contain:

```yaml id="6v8d3a"
clipboard:

  owner:
    uuid: player_uuid

  size:
    x: 50
    y: 20
    z: 50

  origin:
    world: build_world
    x: 100
    y: 64
    z: 100

  blocks:
    stored_data

  metadata:
    created_time
```

---

# Clipboard Actions

## Copy

Purpose:

Copy a selected area.

Example:

```text id="c9y4k2"
/clipboard copy
```

Requirements:

* Valid selection
* Builder permission
* Available memory

---

## Paste

Purpose:

Place clipboard contents.

Example:

```text id="q2m7z0"
/clipboard paste
```

Possible options:

* Rotation
* Mirror
* Preview
* Confirm

---

## Clear

Purpose:

Remove current clipboard data.

Example:

```text id="t4x8b9"
/clipboard clear
```

---

# Preview Integration

Clipboard placement should support preview mode.

Workflow:

```text id="9m4w6p"
Copy Build

      |

Move Location

      |

Preview Placement

      |

Confirm

      |

Paste
```

---

# Rotation Support

Clipboard data should support rotation.

Possible rotations:

```text id="w4k7s8"
0°
90°
180°
270°
```

---

# Mirror Support

Builders should be able to mirror structures.

Options:

```text id="6f2q9n"
Mirror X

Mirror Z
```

---

# Undo Support

Clipboard actions should integrate with undo systems.

Example:

Builder pastes:

```text id="0j4m7s"
Castle Tower
```

Then:

```text id="4n8x2r"
/undo
```

Restores previous state.

---

# Storage

Clipboard data may be stored:

## Temporary Memory

Used for:

* Active sessions
* Quick operations

---

## Persistent Storage

Used for:

* Saved templates
* Shared content
* Projects

---

# Permissions

Possible permissions:

```text id="k9m5v2"
wolbuild.clipboard.copy

wolbuild.clipboard.paste

wolbuild.clipboard.admin
```

---

# Performance Requirements

Large clipboard operations must be handled carefully.

Requirements:

* Avoid blocking the main thread
* Validate large selections
* Provide progress feedback
* Prevent server lag

---

# Integration With Other Systems

## Builder Tools

Provides clipboard controls.

---

## Schematic System

Clipboard data can become schematics.

---

## Preview System

Displays paste locations before changes.

---

## Project Sessions

Tracks clipboard usage within projects.

---

# Future Features

Possible additions:

* Clipboard history
* Shared team clipboard
* Cloud clipboard storage
* Blueprint conversion
* AI-assisted placement

---

# Design Rules

Clipboard operations must prioritize:

* Safety
* Predictability
* Performance
* Builder control

A builder should always understand what will happen before changes are applied.

---

# Current Status

Status:

**Feature Design Phase**

Clipboard System specification is complete and ready for future implementation.
