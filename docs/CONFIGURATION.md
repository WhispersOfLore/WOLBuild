# WOLBuild Configuration

## Overview

This document defines the configuration system for WOLBuild.

The configuration system is designed to provide:

* Simple setup
* Safe defaults
* Easy customization
* Future expansion
* Clear separation between systems

Configuration should allow server owners to customize WOLBuild without modifying code.

---

# Configuration Philosophy

WOLBuild configuration follows these principles:

## Safe Defaults

A fresh installation should work immediately.

Default settings should provide:

* Stable performance
* Reasonable behavior
* Beginner-friendly setup

---

## Organized Settings

Configuration should be separated by system.

Example:

```text
config.yml

core:
builder:
schematics:
assets:
holograms:
integrations:
database:
```

---

## No Hardcoded Values

Values that may change should exist in configuration.

Examples:

* Limits
* Timers
* Messages
* Permissions
* Feature toggles

---

# Configuration Files

Future WOLBuild installations may contain:

```text
plugins/WOLBuild/

├── config.yml
├── messages.yml
├── permissions.yml
├── modules.yml
└── database.yml
```

---

# Main Configuration

File:

```text
config.yml
```

Purpose:

Contains primary WOLBuild settings.

---

Example Structure:

```yaml
core:

  debug: false

  language: en_US


builder:

  enabled: true

  session-timeout: 30


schematics:

  enabled: true

  storage-type: sqlite


assets:

  enabled: true


holograms:

  enabled: true
```

---

# Core Settings

## Debug Mode

Controls additional logging.

Example:

```yaml
debug: false
```

When enabled:

* Additional information is logged
* System diagnostics are available

---

## Language

Controls message language.

Example:

```yaml
language: en_US
```

Future support:

* en_US
* other community languages

---

# Builder Settings

Controls builder functionality.

Example:

```yaml
builder:

  enabled: true

  session-timeout: 30

  allow-flight: true
```

Possible settings:

## Enabled

Turns builder systems on or off.

---

## Session Timeout

Controls inactive builder sessions.

---

## Builder Flight

Controls whether builders receive flight abilities.

---

# Schematic Settings

Controls schematic behavior.

Example:

```yaml
schematics:

  enabled: true

  storage-type: sqlite

  max-size: 100000
```

Possible settings:

* Enable/disable system
* Storage provider
* Size limits
* Permissions

---

# Asset Settings

Controls asset library behavior.

Example:

```yaml
assets:

  enabled: true

  allow-downloads: true
```

Possible settings:

* Asset availability
* Categories
* Storage options

---

# Hologram Settings

Controls preview systems.

Example:

```yaml
holograms:

  enabled: true

  update-rate: 10
```

Possible settings:

* Enable previews
* Refresh rate
* Visibility settings

---

# Database Settings

Controls persistent storage.

Example:

```yaml
database:

  type: sqlite

  file: wolbuild.db
```

Future options:

* SQLite
* MySQL
* PostgreSQL

---

# Integration Settings

Controls external plugin connections.

Example:

```yaml
integrations:

  worldedit:

    enabled: true

  placeholderapi:

    enabled: true

  wego:

    enabled: true
```

---

# Messages Configuration

File:

```text
messages.yml
```

Purpose:

Store all player-facing messages.

Example:

```yaml
prefix: "&6[WOLBuild]"

messages:

  build-enabled: "&aBuilder mode enabled."

  build-disabled: "&cBuilder mode disabled."
```

---

# Module Configuration

File:

```text
modules.yml
```

Purpose:

Control individual WOLBuild modules.

Example:

```yaml
modules:

  builder:
    enabled: true

  schematic:
    enabled: true

  assets:
    enabled: true
```

---

# Configuration Validation

WOLBuild should validate configuration during startup.

Checks:

* Missing values
* Invalid values
* Unsupported options
* Dependency conflicts

---

Example:

```text
[WOLBuild] Configuration loaded successfully.

[WOLBuild] Warning:
WorldEdit integration enabled but dependency not found.
```

---

# Configuration Reloading

Reload command:

```text
/wolbuild reload
```

Reloadable:

* Messages
* Module settings
* Feature options

Not always reloadable:

* Database connections
* Core architecture
* External hooks

---

# Configuration Development Rules

## Document Every Setting

Every configuration option must include:

* Purpose
* Default value
* Accepted values

---

## Backwards Compatibility

Configuration updates should avoid breaking existing installations.

Migration systems should be used when necessary.

---

## User Friendly

Configuration should be understandable without developer knowledge.

---

# Future Configuration Systems

Possible additions:

* GUI configuration editor
* Per-world settings
* Builder group settings
* Project-specific settings
* Remote management

---

# Implemented sections (as of the WorldEdit Tools phase)

The rest of this document is preliminary design sketching (see its own "Current Status" below). What actually exists in `config.yml` today: `core:` (`debug`, `language`), `database:` (`type`, `file`), `tools:` (`max-operation-volume` -- docs/features/WorldEdit-Tools.md "Safety"), and `wand:` (`material`, `show-selection`, `show-coordinates` -- docs/features/WorldEdit-Tools.md "Wand configuration"). Every value is validated by `ConfigManager` at load/reload -- a present-but-wrong-typed value is a `ConfigValidationException`, never a silently-ignored default, per this document's own "Safe Defaults" principle. `builder:`, `schematics:`, `assets:`, `holograms:`, `messages.yml`, `modules.yml`, and per-setting GUI editing below are still speculative, not implemented.

`wand.material` changes persist back to `config.yml` via `ConfigManager#updateWand` (`WandMenu`/`WolBuildCommand wand material`), the first setting in this file that's ever been written back at runtime rather than only read.

# Current Status

Status:

**Configuration Design Phase**

The configuration framework is documented and ready for implementation.
