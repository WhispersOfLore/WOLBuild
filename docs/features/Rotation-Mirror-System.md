# Rotation and Mirror System

Rotation and mirroring transform a placement plan or clipboard without mutating its durable source. Supported rotations are 0°, 90°, 180°, and 270°; mirrors are explicit placement-coordinate axes. Validation covers block states, entities, origin, dimensions, provider support, and configured limits.

The UI displays the pending transform and destination. Transform changes feed Preview and Placement, which revalidate scope; unsupported data reports compatibility warnings rather than silently corrupting content. Planned.

## Engineering Specification

### Overview and purpose

Transforms alter placement interpretation while preserving the source resource.

### Goals

Provide predictable orientation control with compatibility visibility.

### User workflow and GUI interactions

Builders select rotation/mirror in Preview Controls, see dimensions/origin update, then continue preview or cancel.

### Technical design and data model

`Transform {rotationQuarterTurns, mirrorAxis, originMode}` is part of `PlacementPlan`; providers receive a validated normalized transform.

### Commands and configuration

Preview hotkeys may rotate/mirror; commands remain preview-scoped. Configure supported axes, provider compatibility policy, and transformed-volume limits.

### Permissions, events, integrations

No independent grant beyond preview/placement authority resolved through LuckPerms and WOLBuild policy. Emit transform-changed events; required WorldEdit defines transform capability and optional FAWE may optimize compatible execution.

### Security, performance, future

Reject malformed transforms and revalidate target bounds after each change. Cache computed dimensions, not transformed payloads. Future arbitrary rotation is excluded until data fidelity is proven.
