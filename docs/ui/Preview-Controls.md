# Preview Controls

Preview Controls expose the placement-plan review flow: resource, destination, rotation/mirror, dimensions, policy warnings, provider state, Confirm, and Cancel. Confirm is available only after valid plan creation and displays a final consequence summary. Controls expire with the preview and return the builder to their prior context after completion. Planned.

## Engineering Specification

### Workflow and actions

Opened by a preview session or `/preview`; adjustment actions update the plan then replace the preview. Confirm invokes Placement, Cancel tears down rendering, and Close behaves as Cancel.

### Data, permissions, configuration, and events

The view reads `PreviewSession` and immutable `PlacementPlan`; it stores no world payload. Configure confirmation, expiry, detail, and transform shortcuts. Recheck preview, source, placement, project, and protection policy at every action; lifecycle events update the view.

### Security, performance, future

Show sanitized warnings, never hidden resource detail. Debounce adjustment input and discard stale render results. Future reviewer approval appears as a separate state, not a bypass button.
