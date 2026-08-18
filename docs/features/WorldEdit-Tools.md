# WorldEdit Tools

## Status

Implemented (WorldEdit Tools Phase A, post-Phase-9). This is the first slice of the "full graphical WorldEdit GUI" expansion tracked as Phases A-D beyond the original 9-phase roadmap (docs/ROADMAP.md). WorldEdit remains the underlying execution engine throughout -- nothing here re-implements selection, pattern parsing, or block placement; every capability is a thin, provider-neutral call through `WorldEditService`, matching the rule that service already documents ("WOLBuild's sole entry point onto WorldEdit capability").

## What Phase A adds

* **Tool framework skeleton**: `WorldEditToolsMenu` is a thin category router (Selection / Patterns / Wand). New tool categories are added as a slot plus a menu, not by rewriting this class -- the `BuildTool`/extensibility goal from the product requirements is satisfied without introducing a runtime plugin/registry framework this phase doesn't need yet.
* **Selection GUI**: `SelectionMenu` -- set position 1/2 at the player's current location, clear the selection, see live dimensions/volume, and launch Set/Replace.
* **Basic Set/Replace**: new `BuilderOperationType` values (`SET_POSITION_1`, `SET_POSITION_2`, `CLEAR_SELECTION`, `SET_BLOCKS`, `REPLACE_BLOCKS`) reuse `BuilderEngine`'s existing session/permission/event pipeline -- nothing new was invented for authorization, session-gating, or cancellable events.
* **Pattern Library**: a native, weighted-block pattern catalog (`PatternService`/`PatternManager`), stored in `patterns.yml`, independent of WorldEdit's own alias plugins. `PatternService#asWorldEditInput` is the only bridge to WorldEdit -- it composes a saved pattern into WorldEdit's own pattern syntax (e.g. `50%stone_bricks,50%cobblestone`), which `WorldEditService#setBlocks`/`#replaceBlocks` then parse exactly as if a player had typed it.
* **Selection Wand**: a WOLBuild-owned, persistent-data-tagged item (`WandService`/`WandManager`), configurable material and click-feedback settings, independent of WorldEdit's own default wand binding.
* **Visual selection boundaries**: `VisualizationService`/`ParticleVisualizationService` draws a temporary, non-destructive `END_ROD` particle wireframe around the current selection after every selection-changing operation, auto-expiring after 30 seconds or on session end (docs/adr/ADR-006).

## Tool framework

```
BuildTool (conceptual, not yet a runtime registry)
 ├── Selection  -- SelectionMenu (pos1/pos2/clear/info/set/replace)
 ├── Region     -- Set, Replace (Phase A); Copy/Cut/Paste/Stack/Move (Phase B); Smooth/Hollow/Walls/... (Phase C)
 ├── Terrain    -- not yet built (Phase C)
 ├── Brush      -- not yet built (Phase C)
 └── Schematic  -- existing SchematicMenu/SchematicService (pre-dates this phase)
```

`WorldEditToolsMenu` only routes to category screens that are actually registered (same "hidden modules produce no dead entry" rule `MainMenu` already follows). A future tool category is added by: (1) implementing its `WolMenu`, (2) registering it in `GuiModule` gated on its backing service, (3) adding one slot to `WorldEditToolsMenu`. No GUI framework rewrite required.

## Set/Replace workflow

```
SelectionMenu
   |
   +-- Set -----------------------------> PatternLibraryMenu (apply mode: SET_BLOCKS)
   |
   +-- Replace --> MaskMenu (choose a mask) --> PatternLibraryMenu (apply mode: REPLACE_BLOCKS)
```

`ToolActionTracker` is the small per-player pending-action state shared between these three menus (presentation-layer state only, same category as `SchematicMenu`'s own pending-placement map -- not builder/session state). Clicking a pattern while a pending action exists calls `BuilderService#submitOperation` immediately (no separate confirm step, unlike schematic placement) because Set/Replace only ever affect the actor's own current selection, never an arbitrary target elsewhere in the world.

Opening `PatternLibraryMenu` with no pending action is plain browse/manage mode: click a pattern to select it, then Duplicate/Delete (permission-gated on `wolbuild.patterns.manage`, checked inline via `AuthorizationService`, independent of the menu's own base `wolbuild.patterns.view`).

## Pattern format

Patterns are stored in `patterns.yml` in the plugin's data folder, one YAML section per pattern:

```yaml
patterns:
  <uuid>:
    name: Castle Wall
    category: Castle
    createdBy: <uuid or omitted>
    createdAt: <epoch millis>
    blocks:
      - block: stone_bricks
        weight: 50
      - block: cobblestone
        weight: 20
      - block: mossy_cobblestone
        weight: 20
      - block: mossy_stone_bricks
        weight: 10
```

`block` is WorldEdit block input syntax, never validated by WOLBuild itself -- `PatternService#asWorldEditInput` composes the blocks into a single WorldEdit pattern string and lets WorldEdit's own parser be the single source of truth for what's a valid block. Weights don't need to sum to 100; WorldEdit's weighted-pattern syntax normalizes them.

A fresh install seeds eight starter patterns (Stone Pat 1/2, Castle Wall, Dark Castle, Mossy Ruins, Path Mix, Ancient Stone, Nether Ruins) so the library isn't empty on first boot.

**GUI vs. command boundary**: the GUI's Pattern Library browses, applies, duplicates, and deletes patterns; it cannot author a pattern's name or block composition from scratch, because no WOLBuild menu has free-text/chat-capture input yet (same limitation `SchematicMenu`'s save-with-a-generated-name already documents). Creating and renaming a pattern's composition is a `/wolbuild patterns create <name> <category> <pattern>` command, for power users -- this mirrors `/schematic save <name>`'s same tradeoff.

**Not yet built**: pagination beyond 27 patterns per screen, per-block weight editing in the GUI, and category filtering in the GUI (the API supports `listByCategory`, nothing in the GUI calls it yet). Flagged as Phase B/C follow-ups, not oversights.

## Wand configuration

`wand:` in config.yml (typed via `WandSettings`/`ConfigManager#wand()`):

```yaml
wand:
  material: WOODEN_AXE
  show-selection: true
  show-coordinates: true
```

The wand item itself is a WOLBuild-tagged `ItemStack` (a `PersistentDataContainer` boolean flag under a WOLBuild-namespaced key), never recognized by material alone -- so re-skinning the wand never collides with a player's own identically-typed item, and `WandService#isWand` is the single source of truth `WandListener` checks before acting.

Left click sets position 1, right click sets position 2 -- WorldEdit's own convention, not made configurable this phase (a documented future extension point, not an oversight). Both go through `BuilderService#submitOperation`, inheriting the exact same session/permission/event gating as every other builder operation: a wand click with no active Builder session fails exactly like pressing "Select" in `BuilderMenu` would, with feedback sent via a plain chat message (not `NotificationService`, since `WandModule` deliberately registers before `GuiModule` -- see `WandListener`'s class javadoc).

`WandMenu` (GUI) and `/wolbuild wand [give|material <material>]` (command) both call the same `WandService`. Toggling `show-selection`/`show-coordinates` and cycling the wand material through a curated list (`WOODEN_AXE`/`STICK`/`BLAZE_ROD`/`DIAMOND_AXE`/`GOLDEN_HOE`) require `wolbuild.wand.manage`; giving yourself a wand only requires `wolbuild.wand.use`.

## Visual selection boundaries

`VisualizationService#showSelection` draws a wireframe box (`Particle.END_ROD`, one point every 0.5 blocks along all 12 edges) via a repeating `BukkitTask`, capped at 30 seconds, cancelled early by `#clear` or automatically when the viewing player goes offline. Never places a real block (ADR-006's explicit rejection of "temporary block placement").

`VisualizationListener` is the only thing that calls this service, and it's driven entirely by Bukkit events (`BuilderOperationCompletedEvent`, `BuilderSessionEndEvent`) rather than a direct dependency between `VisualizationModule` and `BuilderModule` -- consistent with the architecture's "modules should not directly depend on other modules" rule. A successful `SELECT`/`SET_POSITION_1`/`SET_POSITION_2` re-queries `WorldEditService#currentSelection` and redraws; a successful `CLEAR_SELECTION` or a session ending clears the render.

**Not yet built**: schematic/clipboard boundary visualization (ghost-preview before paste), which needs the same ephemeral-renderer contract but for a clipboard region rather than a live selection -- tracked as Phase B, see "Remaining phases" below.

## Safety

`Set`/`Replace` run synchronously on the main thread, exactly like WorldEdit's own `//set`/`//replace` and like every other WorldEdit call in this codebase (`WorldEditService`'s documented threading contract). To avoid a single huge selection blocking the server, `BuilderEngine` refuses to execute `SET_BLOCKS`/`REPLACE_BLOCKS` when the current selection's volume exceeds `tools.max-operation-volume` in config.yml (default 250,000 blocks), returning a clean `selection-too-large` failure instead of hanging the main thread. This is a hard cap, not a full async job queue with progress/cancellation -- that remains a later-phase concern (see "Remaining phases," Phase D).

## Permissions

| Permission | Capability |
| --- | --- |
| `wolbuild.tools.use` | Use the selection wand and position-setting tools (already existed; now also covers pos1/pos2/clear). |
| `wolbuild.tools.set` | Fill the current selection with a pattern. |
| `wolbuild.tools.replace` | Replace masked blocks in the current selection with a pattern. |
| `wolbuild.patterns.view` | Browse the pattern library. |
| `wolbuild.patterns.manage` | Create, edit, duplicate, and delete patterns. |
| `wolbuild.wand.use` | Receive and use the selection wand. |
| `wolbuild.wand.manage` | Change wand configuration (item, click feedback). |

Every one of these is actively enforced (not just declared): `wolbuild.tools.*` through `BuilderEngine#permissionFor`, `wolbuild.patterns.manage` inline in `PatternLibraryMenu` via `AuthorizationService`, `wolbuild.wand.*` inline in `WandMenu`/`WolBuildCommand`. `wolbuild.patterns.view` is enforced automatically by `GuiManager` (every menu's `requiredPermission()` is re-checked on every click, per ADR-003) but the underlying `PatternService` methods themselves take no actor/permission parameter -- patterns are a shared creative catalog, not per-player private data, matching how Favorites/Recents differ from Schematics/Assets.

## Commands

`/wolbuild wand [give|material <material>]` and `/wolbuild patterns [list|create <name> <category> <pattern>|delete <name>|duplicate <name> <newName>]` -- see docs/COMMANDS.md.

## Architecture

New modules, one service each (following the existing one-module-one-service convention: `BuilderModule` -> `BuilderService`, `SchematicModule` -> `SchematicService`):

* `pattern.PatternModule` -> `PatternService` (no WorldEdit/authorization dependency; always enables).
* `wand.WandModule` -> `WandService` (requires `BuilderService`; registers before `GuiModule`).
* `visualization.VisualizationModule` -> `VisualizationService` (requires `WorldEditService`; registers before `GuiModule`).

`WorldEditService` gained five capability methods (`setPosition1`, `setPosition2`, `clearSelection`, `setBlocks`, `replaceBlocks`), implemented against the real WorldEdit 7.4.4 API (`RegionSelector#selectPrimary/selectSecondary`, `EditSession#setBlocks/replaceBlocks`, `PatternFactory`/`MaskFactory#parseFromInput`) -- verified via `javap` against the actual dependency jar, not guessed. No WorldEdit type crosses the adapter boundary, unchanged from the existing rule.

`BuilderOperationType` gained five new cases, all routed through `BuilderEngine`'s existing `submitOperation` pipeline (session lookup, permission check, cancellable `BuilderOperationEvent`, `BuilderOperationCompletedEvent`) -- no new session/permission/event machinery was built for this phase.

## Remaining phases

Per the "don't overbuild blindly" instruction this phase followed, the rest of the original request is intentionally deferred:

* **Phase B**: richer Clipboard screen (copy/cut/paste with rotate/flip), schematic/clipboard ghost-preview visualization before paste.
* **Phase C**: brushes (smooth/sphere/cylinder/terrain/erode/etc.), terrain tools (raise/lower/flatten/naturalize), full mask system including a custom-mask entry point (needs a text-capture mechanism this GUI framework doesn't have yet).
* **Phase D**: presets (save/load a full tool configuration), a WorldEdit history browser GUI (undo/redo already exist as buttons; a named history list does not), async/queued execution with progress and cancellation for very large operations (today's safety net is a hard volume cap, not a job queue).
