# Known Issues

## Java toolchain: resolved — Java 25+ is the confirmed target

Previously flagged as an open owner decision: the documented "Java 21+" target conflicted with the real `paper-api:26.2.build.98-stable` artifact, which requires a Java 25 toolchain. The owner confirmed **Java 25+** as the real target (2026-08-06). All documentation now reads Java 25+. No further action needed.

## Hook classes must never mix detection with real provider-API calls — fixed in Phase 3, watch for regressions

Phase 1/2 originally had `LuckPermsHook`/`WorldEditHook` mixing safe Bukkit-only `probe()` with real provider-API methods in the same class. Phase 3 proved empirically that JVM class verification is eager per-class at link time (resolves every type referenced in any method, including lambda bodies, merely from `new SomeHook()`) -- this would `NoClassDefFoundError`-crash `WOLBuildBootstrap.enable()` if a required provider's jar is genuinely absent, not just disabled. Fixed by splitting into detection-only hooks + separately-constructed capability classes (`WorldEditAdapter`, `LuckPermsPermissionResolver`), only instantiated after `probe()` confirms availability -- see memory/decisions.md "Phase 3" for the full explanation. **Any future integration adapter (FAWE, WorldGuard, PlaceholderAPI, ItemsAdder, Citizens, WeGo in Phase 9) must follow this same split from the start**, not repeat the Phase 1/2 mistake.

## `copySelectionToClipboard`/`paste` success path is unverified against a real WorldEdit runtime

`WorldEditAdapter`'s actual `Operations.complete(...)` block-copy/paste execution isn't unit-tested (not practically mockable -- see memory/decisions.md). Every other path (absence, exceptions, undo/redo, session cleanup, region-bounds mapping) is tested. Needs live-server verification once a compatible MockBukkit or real Paper+WorldEdit test environment exists -- same category as the next item.

## No MockBukkit-equivalent live-server test yet

There's no MockBukkit (or similar) release for this Paper API version. Lifecycle/integration logic is verified against fakes and mocked provider APIs instead of a real/simulated server. Revisit once a compatible MockBukkit release exists.

## sqlite-jdbc native-access JVM warning

`./gradlew test` and any real run print a JVM warning about `System::load` / restricted native access from `org.sqlite.SQLiteJDBCLoader`. Harmless today; future JDKs will block restricted native access by default. Revisit if/when a JDK enforces this (a Paper/launcher-level JVM flag, not something WOLBuild's own build controls).

## Resolved: /build, /schematic, /assets, /project, /wego commands and their GUIs are now wired (player-experience layer)

Every "no command/menu entry point yet" gap previously tracked here (for `BuilderService`, `SchematicService`, `AssetService`, `ProjectService`, `WeGoMappingService`) is closed. `/build`, `/schematic`, `/assets`, `/project`, `/wego` are real thin `CommandExecutor`s in the `plugin` package calling their service through `WOLBuildBootstrap.services()`; the corresponding `SchematicMenu`/`AssetMenu`/`ProjectMenu`/`WeGoMenu`/`FavoritesMenu`/`SettingsMenu` classes are wired into `MainMenu` via `GuiModule`, which was reordered to enable **last** so it can look up every other module's service optionally (`ServiceRegistry#get`, not `#require`) and only register a menu when its backing service is actually present -- an unhealthy integration hides that menu's `MainMenu` slot instead of showing a dead entry. See memory/decisions.md "Player-experience layer" for the full reasoning.

## `WolMenu.render()` bodies are not unit-testable -- real ItemStack construction needs a live Paper server

Confirmed empirically in Phase 5: `ItemStack.getItemMeta()` needs `Bukkit.getServer().getItemFactory()`, and `Bukkit.setServer(mock(Server.class))` itself throws (`ServerBuildInfo.buildInfo()` is only populated by a genuine Paper bootstrap). `MainMenuTest`/`BuilderMenuTest` therefore only test click-dispatch, not `render()`'s body -- same category of gap as `WorldEditAdapter`'s untested `Operations.complete` path, but for the GUI layer. **Any future menu implementation (Asset Browser, Schematic Browser, Project UI, etc.) inherits this same untestable-render limitation** -- don't spend time trying to work around it with `Bukkit.setServer` tricks; it's a confirmed dead end (see memory/decisions.md "Phase 5"). Revisit once a compatible MockBukkit release exists.

## Schematic serialize/deserialize success path is unverified against a real WorldEdit runtime

`WorldEditAdapter.captureSelectionAsSchematic`/`loadSchematicIntoClipboard`'s actual read/write against WorldEdit's Sponge Schematic format isn't unit-tested -- confirmed empirically in Phase 6 that even an all-air 1x1x1 in-memory clipboard throws `NoCapablePlatformException` from the real `ClipboardWriter`/`ClipboardReader` (needs a registered WorldEdit `Platform`, i.e. a real plugin bootstrap). Failure paths (no selection, malformed data) are tested. Same category as `Operations.complete`'s untested success path (Phase 3) -- both need live-server verification once tooling allows it. **Any future feature serializing/deserializing a real clipboard (Asset Library, if it also captures structures) will hit the same wall.**

## `SchematicService`'s storage-touching methods block on `CompletableFuture.join()`

`SchematicManager.save/get/listByOwner/load` all block the calling thread waiting for the underlying async `SchematicRepository` write/read to finish, rather than returning a future themselves. Deliberate consistency choice (every other service in this codebase is synchronous) documented in memory/decisions.md "Phase 6", but it's a real scalability concern: a large schematic payload write could noticeably block the main thread. Not an issue yet at foundation-phase scale; revisit if actual schematic sizes in testing/production show it matters -- likely fix is either genuinely async service methods (a bigger, cross-cutting API-shape change) or moving only the potentially-large payload I/O off the blocking path while keeping the metadata call synchronous.

## Item Browser still not built (unrelated to the player-experience layer)

The Item Browser (vanilla + ItemsAdder-provider catalog, docs/features/Item-Browser.md) was never built -- it needs its own optional-integration adapter (ItemsAdder), which no phase has scheduled yet. Not a regression; see docs/ARCHITECTURE_REVIEW.md "Post-Phase-7 clarification" and memory/decisions.md "Phase 7" for why it was deliberately out of scope. The player-experience layer's Main Menu has no Items slot for the same reason.

## SQLite `assets` table tag search does linear `LIKE` scans, not an index

`SqliteAssetRepository.search`'s tag filter uses `(',' || tags || ',') LIKE '%,tag,%'` per requested tag, which can't use an index (leading wildcard). Fine at foundation-phase data volumes; if asset catalogs grow large, a normalized `asset_tags(asset_id, tag)` join table with an index on `tag` would be the fix -- not built now since ADR-004/Phase 7 didn't call for query-performance work at scale, only "large libraries remain paginated" (which pagination itself already satisfies via `LIMIT`/`OFFSET`).

## `ProjectSession` (active-project UX) not built -- needs an owner decision

docs/features/Project-Sessions.md's title feature -- temporal tracking of which project a player is "actively working in" (`ProjectSession {id, actor, projectId, startedAt, endedAt, context}`) -- was not built in Phase 8. It depends on a UX decision no prior doc resolves: how does a player select or switch their active project? Until that's decided, `BuilderSession.projectId` (an unused placeholder since Phase 4) also stays unwired, since wiring it would mean guessing at the same undecided workflow. See docs/ARCHITECTURE_REVIEW.md "Post-Phase-8 clarification".

## Project collaboration conflict/approval workflows, and scoped worlds/regions, remain open

docs/features/Project-Sessions.md documents invitation/approval semantics and world/region-scoped policy beyond the `scope`+`projectId` model Phase 8 actually built. Judged as a refinement layer on top of a working core (create/roles/membership/permission-layering), not a blocker -- consistent with how every other "needs owner input for a refinement" item in docs/ARCHITECTURE_REVIEW.md's "Remaining decisions" list is treated. Also still open: LuckPerms group-to-project-role auto-mapping (direct role assignment only today).

## `WeGoMapping.authorityMode` is stored but not wired into any authorization or sync path

Phase 9 built the field (`LOCAL`/`EXTERNAL`, defaults to `LOCAL`) exactly as docs/features/WeGo-Integration.md's data model specifies, but no module reads it -- there is no consumer that changes behavior based on a mapping's authority mode, and docs/ARCHITECTURE_REVIEW.md's "Remaining decisions" list already flags "WeGo mapping direction and whether any future write-back... is ever permitted" as an open owner decision. Wiring this into `AuthorizationService` (the way Phase 8 layered project role atop base permission) needs both a concrete consumer and that owner decision first -- building it speculatively now would mean guessing at semantics nobody has approved. See docs/ARCHITECTURE_REVIEW.md "Post-Phase-9 clarification".

## WeGo has no capability-adapter class -- confirmed structural difference, not a gap to fix

Unlike `WorldEditHook`/`LuckPermsHook` (each paired with a real capability-adapter class importing the provider's own API types), `WeGoHook` stands alone: there is no WeGo Maven artifact anywhere in `build.gradle.kts` to compile against, so `WeGoMappingManager` never imports a WeGo type at all -- confirmed empirically by checking the dependency block, not assumed. This is the correct, permanent shape for this integration per docs/features/WeGo-Integration.md's "no source-code access assumption," not a placeholder waiting for a future adapter class. Don't add one later without a documented reason (e.g. a published WeGo API becoming available) -- see memory/decisions.md "Phase 9".

## No free-text input anywhere in the GUI framework -- a real, confirmed constraint on every new menu

`WolMenu.handleClick(MenuContext, int slot, Player)` carries no click-type (left/right/shift) and there is no chat/anvil text-capture mechanism anywhere in this codebase. This shaped every player-experience-layer menu: `SchematicMenu`'s Save button uses a generated `schematic-<timestamp>` name (custom names are command-only, `/schematic save <name>`); `AssetMenu`'s "categories/search/filter" are click-cycled buttons over a fixed type list, not a search box; `WeGoMenu` is read + click-to-remove only, defining a mapping is command-only (`/wego define`, five structured fields); `ProjectMenu` has no in-GUI add/remove-member action (no online-player picker exists), that's `/project addmember`/`/project removemember` only. Building any future menu that needs a name, search term, or arbitrary string from a player will hit this same wall -- there is no established pattern to reuse yet.

## Resolved (Phase 10): `GuiModule` no longer hard-requires BuilderService/WorldEdit

Previously `GuiModule.enable()` called `services.require(BuilderService.class)` first, so the entire GUI layer -- including Asset/Project/WeGo/Favorites/Settings menus, none of which need WorldEdit -- disappeared whenever WorldEdit was down. Fixed: `GuiModule` now only hard-requires `AuthorizationService` (the framework's own permission-recheck backbone, unrelated to any feature module); `BuilderMenu`/`SchematicMenu`/`AssetMenu`/`ProjectMenu`/`WeGoMenu` are each independently gated on their own backing service via `ServiceRegistry#get`, and `MainMenu`'s Builder slot is now presence-gated too (previously the only unconditional slot). `SettingsMenu` and `FavoritesMenu` depend on nothing WorldEdit-related (`FavoritesMenu` only truly needs `FavoritesService`; `SchematicService`/`AssetService` became optional display-name resolvers with a raw-id fallback) and stay available whenever the GUI framework itself does. Confirmed by `WOLBuildBootstrapTest#guiModuleStaysEnabledWithoutWorldEditSinceItNoLongerRequiresBuilderService` and several `GuiModuleTest` cases proving each menu's independent availability. The command layer never had this coupling (it always looked up services directly, not through `GuiService`).
