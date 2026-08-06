# Schematic Browser

The Schematic Browser is a metadata-first library view for personal, project, and server schematics. It supports pagination, search, scope filters, details, save/load routes, and explicit archive/delete confirmation for managers. “Load” opens placement planning; it never pastes immediately. Planned.

## Engineering Specification

### Workflow

`/schematic` opens scoped search; detail supports preview/load/save/management according to policy. Archive/delete uses a named confirmation and returns a clear result.

### Data, policy, performance, and events

Use paginated `SchematicRecord` cards, never payload data. Configure scopes, page size, retention and destructive confirmation. Recheck permissions/resource revision at action; publish/archive events invalidate query caches. Future revision history is a detail tab.
