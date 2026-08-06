# Next Session

Phase 3: WorldEdit Integration (docs/ROADMAP.md).

Scope per docs/ROADMAP.md: required WorldEdit capability adapter for selections, clipboards, transforms, capture, and controlled execution. Exit criteria: compatibility, absence handling, scheduler, and provider failure behavior are tested. FAWE remains optional (docs/ARCHITECTURE_REVIEW.md: "Optional | FAWE | Degrade to supported WorldEdit path").

Relevant existing code to extend, not replace:
- `integrations/WorldEditHook.java` currently only detects presence (mirrors Phase 1 `LuckPermsHook` before Phase 2) -- Phase 3 is where it starts calling the real WorldEdit API, same pattern Phase 2 used for `LuckPermsHook` (`connect()` called only after `probe()` reports AVAILABLE, so `NoClassDefFoundError` risk stays isolated to methods that are never called when WorldEdit is absent).
- `docs/api/Plugin-Hooks.md` documents the capability-adapter contracts expected (`SelectionRef` etc.) -- module code should never import WorldEdit's own classes directly, only through this adapter.
- No feature modules exist yet (`ModuleManager.enableAll()` is still a no-op) -- Phase 3 delivers the adapter/capability layer only, not the Builder/Schematic modules that will consume it (those are Phase 4/6).

No open owner decisions are currently blocking Phase 3.
