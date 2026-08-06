# Builder GUI

The Builder GUI is the in-session workspace: active project, tool state, selection summary, quick resource access, preview state, and safe exit from Builder Mode. It emphasizes the next actionable step and routes detailed work to specialist menus. Every action revalidates Builder Mode, project access, and permission. Planned.

## Engineering Specification

### Workflow and navigation

Opened from Builder Mode or `/build`; it summarizes one active session and routes to tools, resources, project, and preview controls. Exit requires explicit confirmation when a managed inventory/preview exists.

### Data, permissions, configuration, and events

`BuilderViewModel {sessionId, projectId, toolState, selectionSummary, previewState}` is read-only and event-refreshed. Configure quick actions/HUD linkage; every action checks builder/project capability. Emit UI-opened/closed only for diagnostics, never as authority.

### Security, performance, future

Do not disclose project data after role change; close stale views. Refresh deltas, not full selection payloads. Future task/review cards use the same context contract.
