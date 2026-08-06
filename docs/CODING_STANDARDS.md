# WOLBuild Coding Standards

## Overview

This document defines the coding standards used throughout the WOLBuild project.

The purpose of these standards is to maintain:

* Clean code
* Consistent structure
* Easy maintenance
* Long-term scalability
* Developer readability

All contributors and automated development agents should follow these guidelines.

---

# General Principles

## Write Clear Code

Code should be easy to understand.

Prefer:

* Descriptive names
* Small focused classes
* Clear responsibilities
* Simple logic

Avoid:

* Unnecessary complexity
* Large classes
* Duplicate code

---

# Java Standards

## Java Version

WOLBuild targets:

```
Java 25+
```

Code should use modern Java features when appropriate.

---

# Naming Conventions

## Classes

Classes use PascalCase.

Example:

```java
public class BuilderManager {

}
```

---

## Methods

Methods use camelCase.

Example:

```java
public void loadSchematic() {

}
```

---

## Variables

Variables use camelCase.

Example:

```java
String playerName;
```

---

## Constants

Constants use uppercase snake case.

Example:

```java
public static final String PLUGIN_NAME = "WOLBuild";
```

---

# Package Structure

Packages should follow the project architecture.

Example:

```
com.wego.wolbuild
```

Recommended structure:

```
core
plugin
modules
api
integrations
storage
```

---

# Class Responsibilities

Classes should have one primary responsibility.

Good:

```
SchematicManager
    handles schematic operations

SchematicStorage
    handles saving/loading data
```

Bad:

```
SchematicEverythingManager
    handles saving
    loading
    menus
    permissions
    commands
```

---

# Managers

Managers control systems.

Examples:

```
BuilderManager
AssetManager
PermissionManager
ModuleManager
```

Managers should coordinate systems, not contain every piece of logic.

---

# Services

Services contain reusable business logic.

Example:

```
SchematicService

Responsible for:
- Creating schematics
- Processing schematic actions
- Validating operations
```

---

# Handlers

Handlers respond to specific situations.

Examples:

```
PlayerJoinHandler
CommandHandler
BuildEventHandler
```

---

# Listeners

Minecraft listeners should remain lightweight.

Good:

```java
public void onBlockPlace(BlockPlaceEvent event) {

    builderService.handlePlacement(event);

}
```

Bad:

```java
public void onBlockPlace(BlockPlaceEvent event) {

    // 200 lines of build logic

}
```

---

# Configuration Standards

Configuration values should never be hardcoded.

Bad:

```java
int radius = 50;
```

Good:

```java
int radius = config.getBuildRadius();
```

---

# Error Handling

Errors should provide useful information.

Good:

```
Unable to load schematic:
castle_main.schem
File not found.
```

Bad:

```
Error.
```

---

# Logging Standards

Logs should be meaningful.

Examples:

Startup:

```
[WOLBuild] Enabled successfully.
```

Warning:

```
[WOLBuild] Missing optional dependency: WorldEdit
```

Error:

```
[WOLBuild] Failed to load schematic system.
```

---

# Async Rules

Minecraft main-thread safety must always be considered.

Async operations:

Allowed:

* Database queries
* File operations
* Heavy calculations

Not allowed:

* Direct world changes
* Bukkit API calls requiring the main thread

---

# Dependency Rules

Features should communicate through:

* APIs
* Events
* Services

Avoid:

* Direct module access
* Circular dependencies

---

# Documentation Requirements

Every major system must include:

* Feature documentation
* Configuration details
* Usage examples
* Testing notes

---

# Testing Requirements

New features should include:

* Unit tests where possible
* Integration testing
* Manual testing instructions

---

# Code Review Standards

Before merging:

Check:

* Does it follow architecture?
* Is it documented?
* Is it tested?
* Does it affect performance?
* Is it maintainable?

---

# AI Development Rules

When using AI coding assistants:

AI generated code must still follow:

* Project architecture
* Naming standards
* Documentation requirements
* Testing expectations

AI assists development.

It does not replace engineering decisions.

---

# Final Rule

The goal of WOLBuild is not simply to create working code.

The goal is to create a professional, maintainable builder platform that can grow for years.
