# WOLBuild Glossary

| Term | Meaning |
| --- | --- |
| Asset | A reusable, metadata-rich creator resource; it may reference a schematic, item collection, or template. |
| Builder session | The audited period in which a player uses Builder Mode, with an owner and optional project. |
| Builder Mode | A controlled workflow providing permitted tools, HUD context, and project-aware actions; it is not a replacement game mode. |
| Clipboard | A temporary player- or project-scoped captured selection, distinct from a durable schematic. |
| Placement plan | A validated proposal containing source, transform, destination, actor, and policy result. |
| Preview | A non-persistent representation of a placement plan. A preview never authorizes or performs placement. |
| Project | A durable team workspace with members, roles, scope, resources, workflow state, and audit context. |
| Schematic | A durable structure payload with metadata, ownership, access policy, and version information. |
| Hook | An optional adapter to another plugin, such as WorldEdit or PlaceholderAPI. |
| Extension | A third-party component registered through the WOLBuild public API. |
| Pattern | A saved, reusable weighted-block composition in the native Pattern Library, distinct from a raw WorldEdit pattern string it compiles into. |
| Selection wand | A WOLBuild-tagged item that sets WorldEdit selection positions on click, independent of WorldEdit's own wand item. |
| Visualization | An ephemeral, non-destructive client-side rendering of a selection boundary; never a real block placement. |

Use **asset** for a catalog entry and **schematic** for its structural payload. Use **preview** only for a reversible representation and **placement** only for an action that may change a world. “Builder” is a capability, not an assumption that a player is staff.

## Current status

Canonical terminology for the planned platform.
