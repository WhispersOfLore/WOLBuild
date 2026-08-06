# WOLBuild Release Process

## Purpose

Releases are compatibility and trust commitments. A feature is not releasable merely because it works once; it must meet documentation, migration, permission, performance, and integration expectations.

## Lanes

| Lane | Contract |
| --- | --- |
| Snapshot | Internal validation; no compatibility guarantee. |
| Beta | Opt-in validation with documented known limits and upgrade path. |
| Stable | Production contract, release notes, compatibility statement, and migration policy. |
| Hotfix | Narrow corrective release with regression coverage only. |

## Stable release gate

1. Validate Paper/Minecraft 1.26.2 and Java 25+ baseline.
2. Run unit, integration, Paper-server, manual GUI, permission-denial, migration, and relevant performance checks.
3. Review public API/events, optional-provider fallback, configuration defaults, and upgrade behavior.
4. Update changelog, feature/API/permission/configuration documents, known issues, backup/rollback instructions, and artifact integrity information.
5. Obtain maintainer approval for security, storage, public API, or breaking changes.

## Compatibility

Stable releases use semantic versioning. Public API, event behavior, permission nodes, configuration keys, and schema changes require deprecation/migration documentation before removal. Destructive migrations require verified backup and restore instructions.

## Status

Policy defined; CI, publication, signing, and migration tooling are planned.
