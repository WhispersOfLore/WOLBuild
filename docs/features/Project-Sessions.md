# Project Sessions

Project Sessions bind active builder work to durable project context for team policy, resources, workflow status, and audit. A project has immutable ID, owner, member roles, scoped worlds/regions, resources, status, and retention policy. A session records actor, project, start/end, actions, and selected context; it grants no rights itself.

Managers create projects, invite members, set scoped policy, and review activity. Builders switch through clear context actions; leaving or losing access closes scoped views and previews. Planned; collaboration conflict/approval rules need owner approval.

## Engineering Specification

### Overview and purpose

Projects provide durable team context; sessions attach a player’s temporary activity to that context.

### Goals

Scope work, resources, roles, and audit history without turning project membership into global authority.

### User workflow and GUI interactions

Managers create/configure projects and invitations; builders open/select an authorized project before project-scoped work. Session exit or removal returns the player to neutral context.

### Technical design and data model

`Project {id, name, owner, roles, scopes, status, createdAt}` and `ProjectSession {id, actor, projectId, startedAt, endedAt, context}` use stable IDs and immutable audit snapshots.

### Commands and configuration

`/project` opens the workspace; create, invite, leave, and status are permission-checked subcommands. Configure role templates, scope limits, invitation expiry, session timeout, and audit retention.

### Permissions, events, integrations

Require project action permission and role policy. Emit created, membership-changed, session-started/ended, and scope-changed events. WeGo may supply mapped context through an optional adapter.

### Security, performance, future

Validate membership on every scoped action and invalidate menus/previews on change. Index membership and load audit history paginated. Approval workflows require owner-approved semantics.
