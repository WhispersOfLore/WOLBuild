# WOLBuild Current State

## Status

WOLBuild has completed all 9 phases of the implementation roadmap (docs/ROADMAP.md): Phase 1 (Core Plugin Foundation), Phase 2 (Configuration, Storage, Permissions), Phase 3 (WorldEdit Integration), Phase 4 (Builder Engine), Phase 5 (GUI Framework), Phase 6 (Schematic System), Phase 7 (Asset Library), Phase 8 (Project System), and Phase 9 (Optional WeGo Integration). The plugin builds, boots, and passes its full automated test suite: Paper bootstrap, module/service registry, typed configuration (including the `database` section), a SQLite repository/migration boundary, an audit log, real LuckPerms permission resolution, a layered authorization service (ADR-007), a WorldEdit capability adapter (selection, clipboard, paste, undo/redo, session management, schematic capture/load) behind provider-neutral types, a Builder Engine module (session lifecycle, permission-gated operations, cancellable events), a GUI Framework module (shared menu lifecycle/registration/navigation/click-revalidation per ADR-003, a Main Menu and Builder Menu foundation, a notification dispatcher), a Schematic System module (save/load/confirm/cancel, SQLite metadata + one-payload-file-per-schematic storage, preview-first placement with no destructive paste before confirmation), an Asset Library module (paginated/filterable catalog, asset-to-schematic linkage, shared Favorites/Recents overlays), a Project System module (project create/get/listForMember, membership add/remove gated by both base permission and project role, `PROJECT` scope threaded through Schematic/Asset via additive migrations, observational membership/state-changed events), and a WeGo Integration module (`WeGoHook` detection-only health reporting, `WeGoMappingService` administrator-defined identity mapping with no WeGo API dependency anywhere in the codebase).

**Player-experience layer (post-Phase-9)**: `/build`, `/schematic`, `/assets`, `/project`, and `/wego` are real, thin commands calling their corresponding service (see docs/COMMANDS.md); the GUI framework now has a full Main Menu (Builder/Schematics/Assets/Projects/Favorites/Settings, plus a WeGo slot gated on live WeGo health) and six new menus (`SchematicMenu`, `AssetMenu`, `ProjectMenu`, `WeGoMenu`, `FavoritesMenu`, `SettingsMenu`), each only registered when its backing service is present so an unhealthy integration hides its slot instead of showing a dead entry. `GuiModule` was reordered to enable last so it can see every other module's service. No Item Browser, full tool system, `ProjectSession` (active-project UX), or free-text search/input anywhere in any GUI (no chat/anvil capture mechanism exists) yet.

**Phase 10 cleanup**: `GuiModule` no longer hard-requires `BuilderService` -- only `AuthorizationService`. The GUI framework (including Assets/Projects/WeGo/Favorites/Settings) now stays available even when WorldEdit is down; only Builder and Schematic menus disappear in that case. See docs/ARCHITECTURE_REVIEW.md "Post-Phase-10 clarification".

## Target baseline

- Minecraft Java Edition / Paper: 1.26.2
- Runtime target: Java 25+ (real, empirically-confirmed requirement of the `paper-api:26.2.build.98-stable` artifact -- corrected from an earlier documented "Java 21+" during Phase 1; see docs/ARCHITECTURE_REVIEW.md "Post-Phase-1 correction")
- Product posture: GUI-first, modular, permission-safe builder and staff platform

## Next implementation gate

None -- all 9 roadmap phases plus the player-experience layer (commands + GUI) are complete. Remaining work is Item Browser, `ProjectSession`, and the owner-scoped follow-on items listed below, not a numbered phase. See docs/ARCHITECTURE_REVIEW.md "Remaining decisions requiring owner input" and memory/known-issues.md for the full list.

## Known decisions pending owner approval

Storage provider deployment details (backup location, retention window, migration/rollback policy), project collaboration/approval semantics, `ProjectSession` active-project UX, LuckPerms group-to-project-role mapping, WeGo mapping direction/authority-mode wiring and any future write-back, extension loading policy, and supported legacy-version policy remain open. WeGo is not required for any core workflow.
