# Next Session

Phase 7: Asset Library (docs/ROADMAP.md) -- do not start without explicit approval; the standing instruction is to stop after each phase and wait.

Scope per docs/ROADMAP.md: metadata catalog, search, categories, favorites, recents, asset-to-schematic linkage, and permission-safe browser. Exit criteria: large libraries remain paginated and scoped. Per docs/ARCHITECTURE_REVIEW.md's module layout, Asset Library and Item Browser are **one module, not two** (ADR-004: "share the same catalog-record pattern").

Still-open question the owner should confirm before or during Phase 7: where do the `/build` and `/schematic` commands (and any menu entry points beyond `BuilderMenu`) actually get wired in? Both `BuilderService` and `SchematicService` are fully implemented and waiting; neither has a command or full menu yet. See memory/known-issues.md.

Relevant existing code to build on, not replace:
- **ADR-004's catalog-record pattern directly parallels `SchematicRecord`/`SqliteSchematicRepository`** built in Phase 6 -- same shape (opaque ID, owner/scope/policy, metadata revision, payload reference, paginated search over metadata without eagerly loading payloads). Phase 7's `AssetRecord`/`AssetRepository` should very likely follow the exact same pattern: metadata in SQLite, payload as a separate file, one combined `DatabaseProvider.execute()` call for both. Add the new repository's `Migration` to `WOLBuildBootstrap`'s existing `database.connect(List.of(...))` list (now two entries: audit, schematics) -- see docs/ARCHITECTURE_REVIEW.md "Post-Phase-6 implementation note on migrations".
- **"Assets may reference schematics but are not schematics"** (ADR-004) -- the asset-to-schematic linkage goal likely means an `AssetRecord` can carry an optional `schematicId` (a `UUID`, referencing `SchematicRecord.id()`) rather than duplicating schematic data. `SchematicService#get(UUID)` already exists for resolving it.
- **Known, confirmed-real limitation carried forward**: any asset type whose payload needs WorldEdit clipboard serialization will hit the same `NoCapablePlatformException` wall Phase 6 found -- unit tests can cover failure paths only, not the real serialize/deserialize success path, until a live server or MockBukkit-equivalent exists.
- **`GuiService`/`MenuRegistry`** (Phase 5) -- if Phase 7 adds a browser menu, remember `WolMenu.render()` bodies aren't unit-testable (confirmed dead end: `Bukkit.setServer` trick doesn't work). Test click-dispatch only, same as `MainMenuTest`/`BuilderMenuTest`.
- Required-integration policy: an `AssetModule` (if built the same way as `BuilderModule`/`GuiModule`/`SchematicModule`) should require whatever it actually needs from the registry and let `ModuleManager`'s existing failure-isolation handle absence -- no bespoke handling required.

No other open owner decisions are currently blocking Phase 7.
