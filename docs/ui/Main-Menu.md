# Main Menu

The Main Menu is the permission-filtered WOLBuild command center. It shows active project/session context and routes to Builder, Projects, Assets, Schematics, Items, and Settings; staff-only Administration is shown only when authorized. It preserves context on return, uses shared Back/Close controls, and never loads full libraries synchronously. **Foundation implemented as of Phase 5** (`MainMenu`): routes to Builder only, since Projects/Assets/Schematics/Items/Settings/Administration don't exist yet -- their slots stay empty rather than showing a dead entry, per this doc's "hidden modules produce no dead entry" rule.

**Player-experience layer (post-Phase-9)**: `MainMenu` now also routes to Builder, Schematics, Assets, Projects, Favorites, and Settings, each gated on its backing menu actually being registered in `MenuRegistry` (still "no dead entry" when a module is unhealthy); the WeGo slot additionally checks live WeGo plugin health through `IntegrationService`, not just service presence, since `WeGoMappingService` is registered whenever LuckPerms is healthy regardless of whether WeGo itself is installed. Items/Administration entries remain unbuilt (no Item Browser, no dedicated Administration menu -- staff use `/wolbuild debug`).

**Phase 10 cleanup**: the Builder slot is now presence-gated too, not unconditional as originally shipped -- `GuiModule` no longer hard-requires `BuilderService`, so a WorldEdit outage hides the Builder (and Schematic) slot without taking down Assets/Projects/Favorites/Settings/WeGo alongside it. See docs/ARCHITECTURE_REVIEW.md "Post-Phase-10 clarification".

## Engineering Specification

### Workflow and navigation

`/wolbuild` opens the menu. Header shows session/project; entries route to bounded views and return to this menu. Hidden modules produce no dead entry; disabled modules show an authorized explanatory state only in staff diagnostics.

### Interaction, permissions, and configuration

Render actions from capability and permission snapshots, then recheck on click. Configure landing sections, enabled modules, and staff-admin visibility; personal favorites never alter authorization.

### Data, events, security, performance, future

`MenuContext {player, projectId, returnRoute, revision}` expires on disconnect/context change. Emit navigation telemetry only under configured audit policy. Paginate/lazy-load summaries, validate holder/session IDs, and reserve dashboard widgets for future approved modules.
