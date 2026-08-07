# Builder GUI

The Builder GUI is the in-session workspace: active project, tool state, selection summary, quick resource access, preview state, and safe exit from Builder Mode. It emphasizes the next actionable step and routes detailed work to specialist menus. Every action revalidates Builder Mode, project access, and permission. **Foundation implemented as of Phase 5** (`BuilderMenu`): session start/end, selection, copy, paste-request (at the player's current location -- no in-GUI target picker yet), undo, redo, all delegated to `BuilderService`. Tool state and preview state are placeholders (full tool system and preview/placement are later phases); project access still has no effect -- Projects exist as of Phase 8, but `BuilderSession.projectId` remains an unwired placeholder pending the active-project-selection UX decision (see docs/features/Project-Sessions.md). **Reachable as of the player-experience layer** via `/build` (no args) or the Main Menu's Builder slot.

## Engineering Specification

### Workflow and navigation

Opened from Builder Mode or `/build`; it summarizes one active session and routes to tools, resources, project, and preview controls. Exit requires explicit confirmation when a managed inventory/preview exists.

### Data, permissions, configuration, and events

`BuilderViewModel {sessionId, projectId, toolState, selectionSummary, previewState}` is read-only and event-refreshed. Configure quick actions/HUD linkage; every action checks builder/project capability. Emit UI-opened/closed only for diagnostics, never as authority.

### Security, performance, future

Do not disclose project data after role change; close stale views. Refresh deltas, not full selection payloads. Future task/review cards use the same context contract.
