# ADR-001: GUI-First Platform

## Problem

Builders and staff need a coherent command center rather than disconnected commands and plugin screens.

## Decision

WOLBuild is a GUI-first Paper platform with command entry points and API automation surfaces.

## Reasoning

Menus make context, permissions, resources, and irreversible actions visible; commands remain valuable for speed and accessibility.

## Alternatives considered

Command-only tooling was rejected for poor discoverability. Replacing all existing ecosystem tools was rejected as unnecessary scope.

## Consequences

Shared navigation, authorization-on-click, pagination, and UI lifecycle contracts are foundational. GUI state is never security authority.

## Engineering Implications

Commands open or accelerate documented workflows; they do not create a separate authority path. Menus carry expiring context, render permission-filtered actions, and revalidate all requests. Product telemetry/audit records measure workflow outcomes without exposing private resources. Performance budgets apply to every dashboard query and menu refresh.
