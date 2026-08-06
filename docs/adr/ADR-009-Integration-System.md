# ADR-009: Capability-Based Optional Integrations

## Problem

Servers use different ecosystem plugins and versions, but WOLBuild must remain reliable without any one of them.

## Decision

Use optional provider adapters behind capability interfaces with health reporting and safe fallback behavior.

## Reasoning

Features ask for capabilities, not concrete plugins, reducing coupling and hard dependencies.

## Alternatives considered

Mandatory integrations and provider calls embedded in modules were rejected.

## Consequences

Each release validates supported provider versions. Provider failure degrades the affected capability, not the entire platform.

## Engineering Implications

Adapters expose capability, health, version, and diagnostic state through an integration service. Configuration determines enablement, priority, and fallback/strict behavior. Builder UI presents actionable limitation states; staff UI presents diagnostics. Tests run each feature with provider absent, healthy, incompatible, and failing.
