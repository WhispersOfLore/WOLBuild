# Schematic Library

The Schematic Library is the durable, searchable catalog of structural payloads. Each record has immutable ID, name, owner, project/global scope, format/version, dimensions, tags, access policy, checksum, retention state, and payload reference.

Builders browse paginated metadata, filter by scope/tags/author, inspect compatibility, then begin a placement plan. Libraries do not automatically expose a file because a record exists; resource policy and project scope are evaluated for each action. Payloads load lazily, metadata is indexed, and large payload retention is configurable. **Foundation implemented as of Phase 6**: `SchematicRecord`/`SqliteSchematicRepository` (metadata in SQLite, one payload file per schematic, never inline). No pagination/search/filter -- `SchematicService#listByOwner` is still a flat, unpaginated list (unlike `AssetService#search`'s `Page<T>`); that gap wasn't closed by the player-experience layer, since it's a service-layer change, not a GUI one. **`PROJECT` scope added in Phase 8** (`SchematicScope.PROJECT`, nullable `SchematicRecord.projectId`), alongside `PERSONAL`/`SERVER`.

**Player-experience layer (post-Phase-9)**: `/schematic [save|load|confirm|list|info]` and `SchematicMenu` (browse owned schematics, save with a generated name, prepare-then-confirm/cancel placement) are now wired -- the browse view shows every owned schematic up to what fits in the menu grid, since the underlying service still has no pagination.

## Engineering Specification

### Overview and purpose

The library governs durable schematic discovery and lifecycle; loading and placement own execution.

### Goals

Provide searchable, scoped, versioned resources without eager payload loading.

### User workflow and GUI interactions

Users browse personal/project/server tabs, search/filter, inspect detail, favorite, archive when authorized, or begin loading.

### Technical design and data model

`SchematicRecord {id, name, owner, scope, format, checksum, dimensions, tags, policy, payloadRef, version}` separates indexed metadata from payloads.

### Commands and configuration

`/schematic list` and `/schematic info` mirror the browser. Configure scopes, tag rules, pagination, retention, indexing, and payload quota.

### Permissions, events, integrations

Require view/manage plus resource policy resolved through LuckPerms and WOLBuild scope rules; emit published, updated, archived, restored events. Required WorldEdit provides the format baseline; optional FAWE may provide a compatible adapter.

### Security, performance, future expansion

Enforce ownership, scope, checksum, filename sanitization, and metadata visibility. Index metadata and stream payloads. Revision history requires retention policy.
