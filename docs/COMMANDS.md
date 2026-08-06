# WOLBuild Commands

## Overview

This document defines the command structure for WOLBuild.

Commands should be:

* Simple
* Predictable
* Easy to remember
* Consistent with the builder workflow

The command system is designed around the idea that builders should spend more time creating and less time managing tools.

---

# Command Philosophy

WOLBuild commands should provide:

* Quick access to important systems
* Administrative controls
* Developer access points
* Integration support

Common actions should eventually be available through GUI systems instead of requiring commands.

---

# Primary Command

## `/wolbuild`

Main WOLBuild command.

Purpose:

Open the primary WOLBuild interface.

Usage:

```text
/wolbuild
```

Possible future subcommands:

```text
/wolbuild help
/wolbuild reload
/wolbuild admin
/wolbuild debug
```

---

# Builder Commands

## `/build`

Purpose:

Access builder tools and builder mode.

Usage:

```text
/build
```

Possible actions:

```text
/build on
/build off
/build tools
/build info
```

---

## Builder Mode

`/build on|off|info` (see Builder Mode Engineering Specification) is the authoritative toggle command. The `/build mode enable|disable` form below is a superseded early draft and must not be implemented alongside it.

Behavior:

When enabled:

* Builder tools become available
* Builder permissions are checked
* Builder session starts

When disabled:

* Temporary tools are removed
* Session closes

---

# Schematic Commands

## `/schematic`

Purpose:

Manage saved structures.

Usage:

```text
/schematic
```

Subcommands:

```text
/schematic save
/schematic load
/schematic list
/schematic delete
/schematic info
```

---

## Save Schematic

Example:

```text
/schematic save castle_main
```

Purpose:

Save the current build.

Requirements:

* Valid selection
* Builder permission
* Storage available

---

## Load Schematic

Example:

```text
/schematic load castle_main
```

Purpose:

Load a saved structure.

---

# Asset Commands

## `/assets`

Purpose:

Open the builder asset library.

Usage:

```text
/assets
```

Features:

* Browse assets
* Search resources
* View categories
* Access favorites

---

# Project Commands

## `/project`

Purpose:

Manage builder projects.

Usage:

```text
/project
```

Possible actions:

```text
/project create
/project open
/project close
/project info
/project members
```

---

# Preview Commands

## `/preview`

Purpose:

Control build previews.

Usage:

```text
/preview
```

Subcommands:

```text
/preview confirm
/preview cancel
```

Preview sessions are created implicitly by Load/Paste/placement workflows, not by an `/preview enable` command; there is no direct unrestricted paste path (see Placement System).

---

# Tool Commands

## `/tools`

Purpose:

Manage builder tools (Builder Tools feature). This is the sole owner of the `/tools` namespace; World Utilities has no dedicated command and is accessed through Builder GUI and contextual controls only.

Usage:

```text
/tools
```

Possible actions:

```text
/tools give
/tools remove
/tools list
```

---

# Administration Commands

## `/wolbuild admin`

Purpose:

Administrative controls.

Usage:

```text
/wolbuild admin
```

Features:

* Reload configuration
* Manage modules
* View system status
* Debug tools

---

# Reload Command

Example:

```text
/wolbuild reload
```

Purpose:

Reload configurable systems.

Reloadable:

* Configuration
* Messages
* Permissions
* Module settings

Systems requiring restart should clearly state so.

---

# Debug Command

Example:

```text
/wolbuild debug
```

Purpose:

Provide diagnostic information.

Possible output:

```text
WOLBuild Status

Version:
Modules:
Database:
Integrations:
Performance:
```

---

# Permission Command Reference

Commands will follow this format:

```text
wolbuild.<category>.<action>
```

Examples:

```text
wolbuild.builder.use
wolbuild.schematic.save
wolbuild.assets.use
wolbuild.admin.reload
```

---

# Command Development Rules

## Keep Commands Focused

Commands should trigger systems.

They should not contain large amounts of business logic.

---

## Prefer GUI

If an action is used frequently, it should eventually have a GUI option.

Example:

Instead of:

```text
/assets search castle
```

Future:

Open asset browser → Search → Select

---

## Provide Feedback

Every command should clearly communicate results.

Good:

```text
✓ Schematic castle_main saved successfully.
```

Bad:

```text
Done.
```

---

# Future Command Possibilities

Possible additions:

```text
/team
/workspace
/library
/history
/share
/publish
```

These depend on future WOLBuild ecosystem features.

---

# Current Status

Status:

**Command Design Phase**

Commands are documented before implementation to ensure consistent development.
