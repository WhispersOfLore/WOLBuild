# Settings

Settings separates personal preferences (HUD, hotkeys, notification density, accessibility) from staff policy (modules, limits, integrations, retention). Personal changes apply safely to the current session; staff changes show scope, validation, reload/restart requirements, audit impact, and confirmation. Hidden/unauthorized settings are not rendered. Planned.

## Engineering Specification

### Workflow and model

`/wolbuild settings` opens personal tabs; authorized staff enter a separate policy area. `PreferenceChange` is validated, persisted, applied, and reported with an explicit restart/reload state.

### Permissions, configuration, events, security, performance

Personal settings need ownership; staff settings need named administrative capability and audit. Schema validation rejects unknown/unsafe values; secrets never render in UI. Debounce persistence and emit changed/rejected events. Future import/export needs privacy review.
