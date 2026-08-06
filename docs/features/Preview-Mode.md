# Preview Mode

Preview Mode lets a builder inspect a validated placement plan before a world change. Controls show resource, project, destination, rotation/mirror, size, policy warnings, and explicit Confirm/Cancel actions. Transforming or moving replaces the existing preview.

One preview per player is the default. It expires on timeout, disconnect, world/project change, source invalidation, cancellation, or commit. Confirmation repeats authority checks; detail is reduced or refused outside configured budgets.

Requires `wolbuild.preview.use`; commit requires the relevant placement permission. Planned.

## Engineering Specification

### Overview and purpose

Preview Mode is the review state between validated placement intent and commit.

### Goals

Make transforms, destination, risk, and consequence inspectable and cancellable.

### User workflow and GUI interactions

Builders create a plan, adjust it with controls, inspect warnings, then Confirm or Cancel; closing controls cancels by default.

### Technical design and data model

`PreviewSession {id, actorUuid, planId, rendererHandle, createdAt, expiresAt, state}` references—not duplicates—the immutable plan.

### Commands and configuration

`/preview`, `/preview confirm`, and `/preview cancel` are accessibility fallbacks. Configure expiry, detail, confirmation, and per-player limits.

### Permissions, events, integrations

Creation requires preview authority; confirmation delegates to Placement. Emit created, adjusted, expired, cancelled, and confirmation-requested events. Hologram/render adapters implement visualization.

### Security, performance, future

Recheck visibility and permission at each action, clean up renderer handles, and cap concurrent preview cost. Future shared review previews must be explicit and audience-scoped.
