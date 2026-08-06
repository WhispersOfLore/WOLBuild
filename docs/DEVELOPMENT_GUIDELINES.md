# WOLBuild Development Guidelines

## Overview

This document defines the development workflow and standards used when building WOLBuild.

The purpose of these guidelines is to maintain:

* Consistent development
* Stable architecture
* Clear decision making
* Long-term maintainability

WOLBuild should be developed as a professional software project, not as a collection of disconnected features.

---

# Development Philosophy

## Documentation Before Implementation

Major systems should be designed before they are coded.

Before implementing a feature:

1. Define the purpose
2. Document expected behavior
3. Define architecture impact
4. Identify dependencies
5. Plan testing

Code follows design.

---

## Build Foundations First

WOLBuild development follows this order:

```text
Foundation
    |
    v
Core Systems
    |
    v
Feature Modules
    |
    v
Integrations
    |
    v
Advanced Features
```

Advanced features should not be built on unstable foundations.

---

# Development Workflow

## Step 1 - Planning

Before starting work:

Review:

* Project vision
* Architecture
* Existing documentation
* Related features

Questions:

* Does this feature belong in WOLBuild?
* Does it require a new module?
* Does it affect existing systems?

---

## Step 2 - Design

Create documentation for:

* Feature purpose
* User experience
* Technical approach
* Required systems

Large features should receive an ADR.

---

## Step 3 - Implementation

Implementation should follow:

* Coding standards
* Architecture rules
* Existing patterns

Avoid creating shortcuts that damage future development.

---

## Step 4 - Testing

Every feature should be tested.

Testing should include:

* Expected behavior
* Error handling
* Edge cases
* Performance impact

---

## Step 5 - Documentation Update

After completion:

Update:

* Feature documentation
* Changelog
* Current state
* Known issues

---

# Git Workflow

## Branch Structure

Recommended:

```text
main
 |
 └── dev
       |
       └── feature branches
```

---

## Feature Branches

Feature work should use descriptive names.

Examples:

```text
feature/builder-mode
feature/schematic-system
feature/hologram-preview
```

---

## Commit Messages

Commits should explain the change.

Good:

```text
Add builder session management system
```

Good:

```text
Fix schematic loading validation
```

Bad:

```text
updates
```

---

# Code Organization Rules

## Keep Features Modular

A feature should live in its own system.

Example:

```text
modules/

builder/
schematic/
assets/
holograms/
```

---

## Avoid God Classes

Do not create classes that control everything.

Bad:

```text
WOLBuildManager.java
```

containing:

* Commands
* Storage
* Menus
* Permissions
* Events

---

Better:

```text
BuilderManager
SchematicManager
AssetManager
PermissionManager
```

---

# Adding New Features

Before adding a new feature:

Check:

## Does it fit the vision?

If not, reconsider.

---

## Does it need a module?

Most major systems should.

---

## Does it require an ADR?

Architecture-impacting changes require documentation.

---

# Database Changes

Database changes require:

* Migration planning
* Backwards compatibility
* Testing

Never directly change storage structures without considering existing users.

---

# API Changes

Public API changes should be carefully controlled.

Breaking changes require:

* Documentation updates
* Migration notes
* Version consideration

---

# Performance Guidelines

Performance is a core requirement.

Developers should consider:

* Main thread usage
* Memory usage
* Large player counts
* Large builds
* Frequent events

Avoid:

* Unnecessary loops
* Excessive tasks
* Repeated calculations

---

# AI Development Guidelines

AI tools may assist development.

However:

AI-generated code must be reviewed.

Before accepting AI-generated changes:

Verify:

* Architecture compliance
* Security
* Performance
* Testing
* Documentation

AI should accelerate development, not replace engineering judgment.

---

# Issue Tracking

Issues should include:

* Description
* Expected behavior
* Actual behavior
* Steps to reproduce
* Environment details

---

# Feature Completion Checklist

A feature is complete when:

* Code exists
* Tests pass
* Documentation exists
* Configuration is documented
* Permissions are documented
* Changelog is updated

---

# Release Preparation

Before release:

Verify:

* Build succeeds
* Server testing completed
* Documentation updated
* Known issues reviewed
* Version updated

---

# Current Status

Status:

**Development Workflow Defined**

These guidelines establish how WOLBuild should be developed and maintained.
