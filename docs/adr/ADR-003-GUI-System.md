# ADR-003: Shared GUI System

## Problem

Independent inventories produce inconsistent navigation and security defects.

## Decision

All WOLBuild menus use shared navigation, pagination, search, confirmation, notification, and state-expiry components.

## Reasoning

Consistency reduces training cost and centralizes click validation and performance behavior.

## Alternatives considered

Feature-owned ad-hoc inventories were rejected; a web UI is outside the in-game first release scope.

## Consequences

Feature UIs define content and workflow, not competing framework rules. Every action validates actor and context at execution.

## Engineering Implications

The shared UI layer owns inventory-holder identity, navigation stack, pagination cursor, search revision, confirmation patterns, and cleanup. Feature menus supply immutable view models and action handlers with documented permissions. UI tests cover stale clicks, disconnect, permission changes, and return-route preservation.
