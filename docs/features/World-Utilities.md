# World Utilities

World Utilities provide bounded helpers such as coordinate inspection, measurement, safe teleport-to-context, selection visualization, and project-area guidance. They are convenience functions, not a bypass for server protections or world-management plugins.

Each utility declares scope, permission, scheduler requirements, and cleanup behavior. Heavy scans are bounded and asynchronous where possible; world mutations route through Placement or the owning provider. Planned.

## Engineering Specification

### Overview, purpose, and goals

Utilities provide safe measurement and navigation context, not unbounded world administration.

### User workflow and GUI interactions

Builders invoke tools from Builder GUI or contextual controls only; results appear in HUD/notification. There is no dedicated command entry point.

### Commands, events, and integration points

World Utilities has no dedicated command; `/tools` belongs to Builder Tools. Each utility emits requested/completed/failed events and can consult required WorldEdit or optional WorldGuard/FAWE only through the capability adapter appropriate to its operation.

### Technical design, data, configuration, and API

`WorldUtilityRequest {actor, utilityId, world, scope, options}` returns a typed result/diagnostic. Configure enabled utilities, scan radius/time, teleport policy, and world exclusions; expose registered utilities through the extension API.

### Permissions, security, performance, and future expansion

Each utility has named permission plus region/project validation. Do not reveal protected coordinates; bound scans, chunk access, and result size. New utilities require the same request contract.
