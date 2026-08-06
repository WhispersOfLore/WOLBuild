# WOLBuild Product Requirements

## Product statement

WOLBuild is a standalone GUI-first platform for Minecraft Java Edition builder and staff teams. It targets Paper 1.26.2 on Java 21+ and must support professional, multi-team servers rather than small-server assumptions. WeGo is optional and no WOLBuild workflow may require WeGo source code or runtime presence.

## Primary users

| User | Outcome |
| --- | --- |
| Builder | Discover resources, work in a project, preview, and place approved content safely. |
| Project manager | Organize members, resources, milestones, and review workflow. |
| Staff administrator | Govern access, integrations, audit records, and server-safe limits. |
| Extension developer | Add supported capabilities through stable API contracts. |

## Functional requirements

1. Provide a permission-safe GUI entry point and command fallbacks.
2. Support Builder Mode, session context, HUD, managed tools, and project membership.
3. Catalog assets, schematics, custom items, favorites, and recent resources with searchable metadata.
4. Require a validated placement plan and confirmation path before sensitive world changes.
5. Connect clipboard, rotation/mirror, preview, placement, and cancellation workflows.
6. Require Paper, WorldEdit, and LuckPerms; support FAWE, WeGo, WorldGuard, PlaceholderAPI, Citizens, and ItemsAdder only through optional modular adapters.
7. Provide auditable staff administration and a future public developer platform.

## Non-functional requirements

- Paper-thread safety is mandatory; blocking storage and heavy transforms run off-thread while world interaction uses the correct scheduler context.
- Modules degrade safely when optional providers are absent.
- UI state is per-player, authorization is server-authoritative, and consequential actions require explicit confirmation.
- Pagination, caching, resource limits, and cleanup support large libraries and concurrent teams.
- Public API and persisted records require versioning and migration policy before stable release.

## Foundation acceptance criteria

Lifecycle, module enablement, configuration validation, permission evaluation, audit abstraction, GUI navigation contract, and integration discovery must be documented, testable, and observable before feature expansion.

## Current status

Requirements blueprint; implementation has not started.
