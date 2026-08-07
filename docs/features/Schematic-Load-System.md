# Schematic Load System

Loading is a request to use a schematic, not immediate placement. The system resolves the record, validates format/checksum, access, world and region policy, transform support, size limits, and provider capability, then creates a placement plan for preview or controlled commit.

Failures preserve the source and explain unavailable, denied, invalid, or incompatible states. Parsing and payload preparation occur off-thread; only provider-safe world work occurs on the server scheduler. Requires `wolbuild.schematics.load` and placement policy. **Foundation implemented as of Phase 6** (`SchematicService#load`/`#confirm`): resolves the record, loads its payload into the actor's WorldEdit clipboard via `WorldEditService`, and produces a `SchematicPlacement` -- never a paste. `WorldEditService.paste(...)` is only ever called from `#confirm`, gated by `wolbuild.preview.confirm` and ownership. No transform support yet (rotation/flip/scale are a later phase).

## Engineering Specification

### Overview, purpose, and goals

Loading resolves an authorized schematic into a validated placement plan; it never means an immediate paste.

### User workflow, commands, and GUI interactions

From Schematic Browser detail, a builder chooses Load, target, and transform, reviews diagnostics, then enters Preview Mode. `/schematic load <id>` opens the same path.

### Technical design, data, configuration, events, and integrations

`LoadRequest {actor, schematicId, target, transform, projectId}` yields diagnostics or a plan. Configure formats, checksum enforcement, dimension/volume caps, and provider priority. Emit requested/validated/rejected events; required WorldEdit parses the supported baseline while optional FAWE may provide a compatible path.

### Permissions, security, performance, and future expansion

Require load, preview, placement, and scoped policy. Treat inputs as untrusted; validate size/path/checksum before async parsing and cancel stale work. Remote sources require signed manifests and owner approval.
