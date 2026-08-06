# Main Menu

The Main Menu is the permission-filtered WOLBuild command center. It shows active project/session context and routes to Builder, Projects, Assets, Schematics, Items, and Settings; staff-only Administration is shown only when authorized. It preserves context on return, uses shared Back/Close controls, and never loads full libraries synchronously. Planned.

## Engineering Specification

### Workflow and navigation

`/wolbuild` opens the menu. Header shows session/project; entries route to bounded views and return to this menu. Hidden modules produce no dead entry; disabled modules show an authorized explanatory state only in staff diagnostics.

### Interaction, permissions, and configuration

Render actions from capability and permission snapshots, then recheck on click. Configure landing sections, enabled modules, and staff-admin visibility; personal favorites never alter authorization.

### Data, events, security, performance, future

`MenuContext {player, projectId, returnRoute, revision}` expires on disconnect/context change. Emit navigation telemetry only under configured audit policy. Paginate/lazy-load summaries, validate holder/session IDs, and reserve dashboard widgets for future approved modules.
