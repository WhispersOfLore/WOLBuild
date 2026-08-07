# Recent Items

Recent Items offers a personal return path to recently selected assets, schematics, items, and projects. Records store opaque resource ID, type, last-used time, and minimal display context—not copied payloads. Access is resolved again at display and execution, removing deleted or inaccessible entries.

Recents are per-player, bounded, configurable, and clearable. Updates are batched and never block placement or UI interaction. **Foundation implemented as of Phase 7** (`RecentsService`/`SqliteRecentsRepository`): record/list/clear, opaque `(resourceType, resourceId)` pointers, re-using a resource updates its `lastUsedAt` in place rather than growing an unbounded history. `list(limit)` bounds the read; no configured max-entry write-time cap yet.

**Player-experience layer (post-Phase-9)**: `AssetMenu`'s Recent tab is the first real consumer -- browsing an asset records it, and the Recent tab lists a player's recently-used assets (filtered to `resourceType == "asset"`), resolving display names live through `AssetService#get`. Schematics/items/projects don't record recents yet -- only Asset Library wires this in so far.

## Engineering Specification

### Overview and purpose

Recents is a personal navigation aid, never an access grant or shared activity feed.

### Goals

Reduce repeated search while respecting deleted, private, or revoked resources.

### User workflow and GUI interactions

Players open Recent from relevant browsers, select a resolved item, or clear an entry/list from Settings.

### Technical design and data model

`RecentEntry {playerUuid, resourceType, resourceId, lastUsedAt, ordinal}` stores opaque IDs only; resource metadata resolves live.

### Commands and configuration

`/wolbuild recent` is a fallback. Configure maximum entries, types, retention, clear-on-delete behavior, and update batching.

### Permissions, events, integrations

Existing resource permission is checked when rendering and acting; emit personal-history-cleared only for audit/privacy policy. All resource providers may contribute opaque references.

### Security, performance, future

Do not store sensitive display data or cross-player history. Use capped writes and indexed ordering. Optional project recents require explicit shared-visibility policy.
