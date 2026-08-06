# ADR-005: Validated Schematic Pipeline

## Problem

Structure capture and placement can create large, destructive, provider-dependent world changes.

## Decision

Use a pipeline of selection/capture, validation, durable schematic record, placement plan, optional preview, confirmation, commit, and audit.

## Reasoning

Separating intent from execution makes policy, transforms, recovery, and integrations explicit.

## Alternatives considered

Immediate paste was rejected; delegating all lifecycle ownership to WorldEdit was rejected.

## Consequences

Every commit re-validates permission, scope, limits, and provider availability. Async payload work never performs unsafe Bukkit calls.

## Engineering Implications

Save stages payload before publishing metadata. Load returns diagnostics or an immutable plan. Preview only renders a plan. Commit has a correlation ID, queue/cancellation state, result, and audit record. Configuration sets size, queue, confirmation, retention, and provider policy; integration tests cover provider absence/failure.
