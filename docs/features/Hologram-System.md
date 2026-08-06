# Hologram System

The Hologram System renders lightweight, player-scoped visual guidance for previews, selection bounds, project markers, and placement alignment. It is rendering capability, not a placement or persistence system.

Render requests carry owner, scope, detail level, expiry, and cleanup token. Use distance/detail budgets, batching, visibility filtering, and event-driven refreshes. Clean up on disconnect, world change, cancellation, module disable, and expiry. Rendered content must not reveal inaccessible resources or imply placement authorization.

`wolbuild.preview.use` controls personal preview rendering; staff marker management is separately governed. Planned.

## Engineering Specification

### Overview and purpose

Holograms are a bounded renderer for visual guidance, separate from preview authorization and world mutation.

### Goals

Show accurate context without entity leaks, excessive packets, or persistent clutter.

### User workflow and GUI interactions

A builder starts a preview or selection action; the relevant control panel exposes visibility/detail and Cancel. Staff marker actions use a distinct administrative route.

### Technical design and data model

`RenderRequest {id, ownerUuid, scope, sourceId, worldKey, detailLevel, expiresAt}` resolves to ephemeral viewer state. Renderers consume immutable models and hold no authority.

### Commands and configuration

No dedicated command is required; `/preview` opens the controlling workflow. Configure enabled renderers, view distance, update interval, per-player/global budgets, and expiry.

### Permissions, events, and integrations

Require preview or staff-marker authority. Publish lifecycle events such as requested, rendered, expired, and failed; providers may supply optimized visualization but not placement rights.

### Security and performance

Filter by viewer access and world; clean up on every lifecycle exit. Use culling, batching, distance caps, and event-driven updates rather than tick-wide scans.

### Future expansion

Additional render backends must implement the same request/cleanup contract.
