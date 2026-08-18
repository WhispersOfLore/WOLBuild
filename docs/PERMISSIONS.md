# WOLBuild Permissions

## Model

WOLBuild uses least-privilege, action-based permissions. A menu is never authority: every command, click, API call, preview confirmation, and world-changing job must re-check authorization server-side.

| Permission | Capability |
| --- | --- |
| `wolbuild.use` | Open the permitted WOLBuild entry point. |
| `wolbuild.builder.mode` | Enter and leave Builder Mode. |
| `wolbuild.builder.hud` | Use personal Builder HUD controls. |
| `wolbuild.tools.use` | Use approved standard builder tools (selection wand, position setting). |
| `wolbuild.tools.set`, `.replace` | Fill or replace-in-selection with a pattern (docs/features/WorldEdit-Tools.md). |
| `wolbuild.patterns.view`, `.manage` | Browse, or create/edit/duplicate/delete, patterns in the Pattern Library. |
| `wolbuild.wand.use`, `.manage` | Receive/use the selection wand, or change its configuration. |
| `wolbuild.assets.view`, `.use`, `.manage` | Browse, use, or curate assets. |
| `wolbuild.schematics.view`, `.save`, `.load`, `.manage` | Browse, create, place, or manage schematics. |
| `wolbuild.clipboard.copy`, `.paste` | Copy or submit a clipboard placement. |
| `wolbuild.preview.use`, `.confirm` | Create a preview or commit an approved placement. |
| `wolbuild.projects.view`, `.create`, `.manage` | View, create, or administer projects. |
| `wolbuild.items.use` | Open and obtain approved browser items. |
| `wolbuild.staff.audit.view` | View audit data. |
| `wolbuild.admin` | Administrative configuration and cross-scope management. |
| `wolbuild.reload` | Reload supported configuration after validation. |

## Scope and roles

Project roles—Owner, Manager, Builder, Reviewer, and Viewer—add project-scoped capability. A project role never overrides a missing server permission, resource policy, configured limit, or external protection rule. Only administrators can change global policy.

## Evaluation order

1. Verify that WOLBuild and the relevant module are enabled.
2. Verify base and feature-specific permissions.
3. Resolve project role, ownership, world/region, resource policy, and limits.
4. Ask a protection integration when applicable.
5. Record sensitive allow/deny decisions and execute only after all checks pass.

Denied actions must not expose hidden resources or staff metadata. Temporary elevation expires with its session. Delayed jobs and preview confirmation repeat authorization to prevent time-of-check/time-of-use bypasses.

## Current status

Enforced today: `wolbuild.use`, `.reload`, `.admin`, `.builder.mode`, `.tools.use`/`.set`/`.replace`, `.clipboard.copy`/`.paste`, `.schematics.*`, `.preview.confirm`, `.patterns.manage` (checked inline via `AuthorizationService` in `PatternLibraryMenu`), and `.wand.use`/`.manage` (checked inline in `WandMenu`/`WolBuildCommand`). `.patterns.view` is enforced automatically by the GUI framework's per-click permission recheck (ADR-003), even though `PatternService` itself takes no actor parameter. The rest of this table remains a stable naming blueprint for LuckPerms/staff to configure roles ahead of full feature enforcement.
