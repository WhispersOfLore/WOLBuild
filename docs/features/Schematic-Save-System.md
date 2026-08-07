# Schematic Save System

Saving captures a validated selection into a durable schematic record. The builder chooses name, scope, tags, and optional project; the service verifies ownership, selection/world rules, size limit, data compatibility, and storage capacity before writing payload and metadata atomically.

The audit record names actor, source scope, dimensions, and outcome. Payload capture/storage is bounded and asynchronous where safe; partial failure never publishes a usable record. Requires `wolbuild.schematics.save` and project/resource policy. **Foundation implemented as of Phase 6** (`SchematicService#save`): validates the selection, captures it via `WorldEditService` into Sponge Schematic bytes, then writes payload and metadata together (payload file, then the row referencing it, on the same storage thread -- a failed payload write means the metadata row is never inserted, so no partial record is ever visible). Project/resource policy has no effect yet since Projects don't exist until Phase 8.

## Engineering Specification

### Overview, purpose, and goals

Saving captures a permitted selection into an atomic, durable, cataloged schematic.

### User workflow, commands, and GUI interactions

Builder selects an area, opens Save, provides name/scope/tags, reviews dimensions and policy, then confirms capture. `/schematic save <name>` opens the same wizard.

### Technical design, data, configuration, events, and integrations

`SaveRequest {actor, selectionRef, name, scope, tags, projectId}` stages payload before publishing a record. Configure naming, allowed worlds, volume/quota, format, and staging timeout. Emit capture-started/saved/failed/published events; providers may supply capture adapters.

### Permissions, security, performance, and future expansion

Validate ownership, region, metadata, file safety, and quota. Stream/cancel capture and clean failed staging data. Revision workflows require retention policy.
