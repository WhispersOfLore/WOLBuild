# ADR-007: Layered Authorization

## Problem

Global permission nodes alone cannot safely model project, resource, and region boundaries.

## Decision

Authorize actions through base permission, project role, resource policy, configured limit, and protection-provider decision.

## Reasoning

Layering supports professional teams while retaining server-owner control.

## Alternatives considered

Role-only authorization and UI-only checks were rejected.

## Consequences

Authorization is evaluated on every execution and re-evaluated for delayed commits; denials are auditable without leaking data.

## Engineering Implications

Authorization produces a typed decision and reason code, not a Boolean hidden in UI logic. Services accept actor/scope/resource context; UI and commands call the same policy. Configuration controls role templates and limits, while audit retention and denial-detail policy protect staff and private information.
