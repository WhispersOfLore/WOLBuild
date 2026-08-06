# ADR-004: Metadata-First Asset Catalog

## Problem

Reusable creator resources become unsearchable and unsafe when treated as loose files.

## Decision

Represent assets as catalog records with immutable IDs, typed payload references, metadata, ownership, scope, policy, and version data.

## Reasoning

This supports search, governance, sharing, provider adapters, and efficient paginated browsing.

## Alternatives considered

Filesystem-only browsing was rejected; duplicating schematic data inside every asset was rejected.

## Consequences

Assets may reference schematics but are not schematics. Metadata queries must not eagerly load large payloads.

## Engineering Implications

Asset records use opaque IDs, source type, owner/scope/policy, metadata revision, and payload references. Search repositories return paginated sanitized cards; mutations are audited and invalidate relevant caches. Asset providers normalize external data behind capability adapters and cannot bypass resource policy.
