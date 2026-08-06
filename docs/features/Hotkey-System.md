# Hotkey System

Hotkeys provide configurable access to allowed WOLBuild actions while GUI workflows remain discoverable. Bindings use namespaced actions such as opening the builder menu, toggling HUD, opening the active project, rotating a preview, or cancelling it.

Bindings are context-aware, conflict-checked, and shown in relevant UI hints. They never commit destructive placement; every action re-checks permission, Builder Mode, scope, and preview state. Preferences are per-player while administrators can disable action categories. Planned after shared input infrastructure.

## Engineering Specification

### Overview and purpose

Hotkeys reduce navigation cost for repeat actions without creating a bypass around GUI safety.

### Goals

Provide discoverable, remappable, conflict-safe shortcuts that remain valid across modules.

### User workflow and GUI interactions

Players edit personal bindings in Settings; a conflict prompt requires a replacement choice. Contextual menus display the active binding only when its action is currently allowed.

### Technical design and data model

`HotkeyBinding {playerUuid, actionId, gesture, enabled}` maps to an action registry contract. Action availability is resolved at invocation, never cached as authorization.

### Commands and configuration

`/wolbuild hotkeys` is a fallback route. Configure globally disabled actions, allowed gestures, default bindings, and reset policy.

### Permissions, events, and integrations

The invoked action owns permission checks; emit binding-changed and action-invoked audit events. Integrations may register actions only through the extension API.

### Security and performance

Reject unregistered actions and ambiguous gestures; rate-limit repeated input. Binding lookup is in-memory and must not schedule expensive work on input events.

### Future expansion

Profiles and project-recommended layouts are future, opt-in preferences.
