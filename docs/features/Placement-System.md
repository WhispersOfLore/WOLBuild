# Placement System

The Placement System is the authoritative world-change boundary for schematics, clipboards, and asset-backed structures.

1. Resolve source and destination.
2. Build a placement plan with transform, actor, project, limits, and policy result.
3. Validate world, region, provider, and capacity.
4. Render an optional preview and obtain confirmation where required.
5. Revalidate before commit, execute through the provider, and audit the outcome.

No click or preview commits by itself; cancellation leaves the world unchanged. Planning/payload work may be asynchronous, but Paper world access uses the proper scheduler. Configurable volume, queue, and concurrency limits protect the server. Planned.

## Engineering Specification

### Overview and purpose

Placement is the sole WOLBuild boundary that changes a world from a WOLBuild resource.

### Goals

Make each commit validated, reversible where the provider supports it, observable, rate-limited, and attributable.

### User workflow and GUI interactions

From resource detail, the builder chooses destination and transform, reviews Preview Controls, confirms, receives progress/outcome, and can open audit/undo information when authorized.

### Technical design and data model

`PlacementPlan {id, actor, projectId, sourceRef, target, transform, estimate, policySnapshot, expiresAt}` is immutable after validation. `PlacementResult` records outcome, provider job ID, timings, and rollback reference.

### Commands and configuration

`/preview confirm` and `/preview cancel` are fallbacks; no direct unrestricted paste command exists. Configure confirmation requirement, max volume, queue depth, concurrency, timeout, protected-world policy, and audit retention.

### Permissions, events, and integrations

Require source, preview, and placement permission plus scope policy resolved through LuckPerms and WOLBuild policy. Emit plan-created, commit-started, committed, failed, and cancelled events. Required WorldEdit executes the baseline provider work; optional FAWE may optimize a compatible path; WorldGuard remains optional protection input.

### Security and performance

Revalidate actor, world, source checksum, quota, and protection at commit. Bound parsing, queue memory, chunks, and provider jobs; never block the main thread on payload I/O.

### Future expansion

Approval queues and staged deployments may consume plans without bypassing the commit contract.
