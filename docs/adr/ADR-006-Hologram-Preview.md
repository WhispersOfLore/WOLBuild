# ADR-006: Ephemeral Preview Layer

## Problem

Builders need placement confidence without temporary world mutations or leaked entities.

## Decision

Preview is an ephemeral, player-scoped rendering of a validated placement plan with an explicit lifecycle.

## Reasoning

It preserves the distinction between visualization and commit, permits cancellation, and controls resource use.

## Alternatives considered

Temporary block placement and permanent hologram entities were rejected for safety and cleanup risk.

## Consequences

Previews expire on disconnect, context change, cancellation, module disable, or commit; detail is configurable by performance budget.

## Engineering Implications

Renderer handles are viewer-scoped and tracked by preview ID. Configuration constrains distance, density, update frequency, and expiry. Preview events carry IDs and sanitized context. Tests verify cleanup on all lifecycle exits, visibility policy, and lack of world mutation.
