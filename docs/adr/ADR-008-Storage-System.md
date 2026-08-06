# ADR-008: Repository and Migration Boundary

## Problem

Platform data must grow from local servers to larger deployments without feature code tied to a database.

## Decision

Modules depend on repository contracts; storage providers own persistence, migrations, transactions, and payload handling.

## Reasoning

This makes storage replaceable, testable, and safe to evolve.

## Alternatives considered

Direct YAML access in features and a database-only first release were rejected.

## Consequences

Schemas and migrations are versioned; payloads are streamed/lazily loaded; backups and rollback are release concerns.

## Engineering Implications

Repository contracts express pagination, atomic publish, revision/conflict, retention, and cancellation. Storage work is asynchronous; results cross a scheduler boundary before Paper interaction. Configuration selects provider and credentials; secrets are never logged/UI-visible. Tests cover migration, corruption, rollback, and large payload limits.
