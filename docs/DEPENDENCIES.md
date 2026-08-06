# WOLBuild Dependencies

## Final dependency rules

WOLBuild is a standalone Paper plugin. **Paper API, WorldEdit, and LuckPerms are required.** WOLBuild must never require WeGo, access WeGo source code, or expose WeGo as a prerequisite for builder, schematic, asset, project, permission, or GUI workflows.

| Classification | Dependency | Responsibility | Startup rule |
| --- | --- | --- | --- |
| Required platform | Paper API | Plugin lifecycle, commands, events, schedulers, worlds, inventories. | WOLBuild cannot run without Paper. |
| Required integration | WorldEdit | Selection, clipboard, transform, schematic capture/load, and placement-provider baseline. | Fail clearly and do not enable operational modules when absent/incompatible. |
| Required integration | LuckPerms | Permission/group resolution for WOLBuild authorization. | Fail clearly and do not enable operational modules when absent/incompatible. |
| Optional integration | FAWE | Compatible optimized WorldEdit execution adapter. | Degrade to the supported WorldEdit path. |
| Optional integration | WeGo | External ecosystem context adapter. | Disable adapter only; WOLBuild remains fully usable. |
| Optional integration | PlaceholderAPI | Read-only placeholders. | Do not register placeholders. |
| Optional integration | ItemsAdder | Custom-item catalog adapter. | Use vanilla catalog only. |
| Optional integration | Citizens | Optional NPC entry points. | No NPC workflow. |

## Required dependency rules

Required dependencies are explicit runtime requirements, version-validated at enable, and recorded in administrator diagnostics. WorldEdit is the required building-operation provider; WOLBuild coordinates workflow, policy, preview, and audit around it rather than replacing it. LuckPerms provides permission/group lookup; WOLBuild owns project/resource/scope decisions and never treats a group name as unrestricted authority.

## Optional dependency rules

Optional integrations use soft dependencies and capability adapters. Their classes are isolated to the integration layer, discovered at runtime, and never referenced by core/module public contracts. An unavailable, incompatible, or failing optional provider may not prevent startup, revoke unrelated capabilities, or leave stale player state. Health is shown to authorized staff and logged without secrets.

## Version and security rules

Target Paper/Minecraft version is 1.26.2; Java target is 21+. Pin and validate supported dependency API ranges before each release. Review license, maintenance, security, and scheduler requirements for every integration. Never load untrusted providers reflectively beyond the documented adapter boundary.

## Loading order

1. Validate Paper runtime.
2. Validate WorldEdit and LuckPerms availability/API compatibility.
3. Load configuration and storage contracts.
4. Register core modules and primary adapters.
5. Discover and register optional adapters independently.
6. Publish a health report and enable GUI/commands only after required services are ready.

---

## Overview

This document defines the dependencies used by WOLBuild.

Dependencies should be carefully selected.

Every dependency must provide clear value and should not introduce unnecessary complexity, performance issues, or security concerns.

---

# Dependency Philosophy

WOLBuild follows these rules:

## Minimal Dependencies

Only required libraries should become hard dependencies.

Optional features should use optional integrations whenever possible.

---

## Stability First

Dependencies should prioritize:

* Long-term support
* Active maintenance
* Compatibility
* Performance

---

## Avoid Dependency Bloat

A dependency should not be added when:

* The feature can be implemented internally
* The library provides only minor convenience
* It creates unnecessary server requirements

---

# Required Dependencies

## Paper API

Purpose:

Provides the Minecraft server platform API.

Used for:

* Plugin lifecycle
* Events
* Commands
* Players
* Worlds
* Server interaction

Target:

```text
Paper 1.26.2
```

---

## Java

Required Runtime:

```text
Java 25+
```

Purpose:

Provides the language runtime required by WOLBuild.

---

# Required Integrations

WorldEdit and LuckPerms are required primary integrations. Optional integrations are listed after them and never prevent standalone WOLBuild operation.

---

# WorldEdit

Purpose:

Advanced building operations.

Potential features:

* Selection handling
* Clipboard operations
* Build manipulation
* Schematic support

Integration:

```text
WorldEdit Hook
```

Status:

**Required primary integration.** WOLBuild does not enable operational building modules without a compatible WorldEdit provider.

---

# LuckPerms

Purpose:

Provides permission and group resolution for WOLBuild authorization.

Rules:

* Required primary integration
* WOLBuild still evaluates project, resource, world, and configured-limit policy
* Group mappings must be configured and auditable
* Missing or incompatible LuckPerms prevents operational modules from enabling

---

# Optional Dependencies

The following integrations are optional. Their absence must not prevent WOLBuild core workflows from starting.

---

# FastAsyncWorldEdit (FAWE)

Purpose:

Large-scale building operations with improved performance.

Potential features:

* Faster schematic placement
* Large build operations
* Async processing

Integration:

```text
FAWE Hook
```

Status:

**Optional.** FAWE may optimize a compatible WorldEdit path; it is not required.

---

# PlaceholderAPI

Purpose:

Allow WOLBuild information to be displayed externally.

Possible uses:

* Builder statistics
* Project information
* Build status

Examples:

```text
%wolbuild_builder%
%wolbuild_project%
```

Status: **Optional.**

---

# WorldGuard

Purpose:

Protection and region integration.

Possible uses:

* Protected build areas
* Builder zones
* Region permissions

Status: **Optional.** WOLBuild queries WorldGuard through an adapter for an advisory decision only; it is never treated as WOLBuild's own permission grant.

---

# ItemsAdder

Purpose:

Custom item integration.

Possible uses:

* Custom building materials
* Resource-pack items
* Builder assets

Status: **Optional.**

---

# Citizens

Purpose:

NPC integration.

Possible uses:

* Builder assistants
* Tutorial NPCs
* Asset vendors

Status: **Optional.**

---

# Optional WeGo Integration

Purpose:

Optionally connect an installed WeGo ecosystem with WOLBuild through a runtime adapter.

Possible integrations:

* Permissions
* Builder ranks
* Creator systems
* Project management

This integration is **optional** and remains modular. WOLBuild must not access WeGo source code, require WeGo classes at compile time, or delegate standalone core authority to WeGo.

---

# Dependency Management

Dependencies should be handled through:

* Soft dependencies
* Hooks
* Services
* Interfaces

Example:

```text
WOLBuild
    |
    |
WorldEdit Hook
    |
    |
WorldEdit API
```

---

# Soft Dependency Rules

Optional plugins should never prevent WOLBuild from starting. This rule does not apply to required WorldEdit and LuckPerms integrations.

Example:

Good:

```text
WorldEdit and LuckPerms found.
Operational modules enabled.
```

Good:

```text
FAWE not found.
Using supported WorldEdit execution path.
```

Bad:

```text
Optional provider missing.
Affected optional capability disabled.
```

---

# Version Compatibility

WOLBuild should clearly document supported versions.

Example:

```text
Minecraft:
1.26.2

Server:
Paper

Java:
21+
```

---

# Dependency Loading

At startup:

1. Detect available plugins
2. Register integrations
3. Enable supported features
4. Report status

Example:

```text
[WOLBuild]

Dependencies:

✓ Paper
✓ WorldEdit
✓ LuckPerms
○ FAWE not found
○ PlaceholderAPI not found
○ ItemsAdder not found
○ WeGo Integration not found (optional)
```

---

# Dependency Security

Dependencies should be reviewed for:

* Security issues
* License compatibility
* Maintenance status
* Performance impact

---

# Future Dependencies

Possible future integrations:

* ProtocolLib
* ModelEngine
* MythicMobs
* Custom resource systems
* AI service integrations

These should only be added when a real feature requires them.

---

# Current Status

Status:

**Dependency Planning Phase**

Dependencies have been documented before implementation.
