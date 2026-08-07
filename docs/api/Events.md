# WOLBuild Events

## Purpose

Events are the public, observational contract for lifecycle and workflow changes. They are not a replacement for services and must not expose mutable internal state.

## Event families

| Family | Examples | Contract |
| --- | --- | --- |
| Builder | `BuilderModeEnableEvent`, `BuilderSessionStartEvent` | Cancellable before state changes where policy permits. |
| Project | `ProjectMemberAddedEvent`, `ProjectStateChangedEvent` | Carries immutable identifiers and actor context. |
| Resource | `AssetPublishedEvent`, `SchematicSavedEvent` | Fires after durable completion. |
| Placement | `PlacementPlanEvent`, `PreviewCreatedEvent`, `PlacementCommittedEvent` | Plan event is cancellable; committed event is post-action. |
| Integration | `IntegrationAvailableEvent`, `IntegrationUnavailableEvent` | Indicates capability state, not plugin ownership. |

## Rules

Events document thread context, cancellation semantics, ordering, and payload version before release. Listeners must be fast; expensive work is scheduled by the listener. Events never grant permission or bypass validation. Public events use immutable snapshots and stable IDs, and compatibility changes follow semantic-version policy.

## Current status

The Builder family has real implementations as of Phase 4: `BuilderSessionStartEvent`/`BuilderOperationEvent` (cancellable, pre-action), `BuilderSessionEndEvent`/`BuilderOperationCompletedEvent` (observational, post-action). As of Phase 6, the Resource and Placement families also have real (partial) implementations, scoped to schematics: `SchematicSavedEvent` (observational, Resource -- "fires after durable completion"), `SchematicPlacementPlanEvent` (cancellable, Placement -- "plan event is cancellable"), `SchematicPlacementCommittedEvent` (observational, Placement -- "committed event is post-action"). As of Phase 8, the Project family also has real implementations: `ProjectStateChangedEvent` (observational, fires after a project is created) and `ProjectMemberAddedEvent` (observational, fires after a membership is added) -- both post-action, matching the pattern of every other observational event in this table. Asset-family Resource events (`AssetPublishedEvent`) and Integration family events remain planned for the phases that implement those systems.

## Engineering Contract

### Event model

Every event has a stable type, immutable correlation ID, actor/context snapshot, timestamp, and documented thread. Pre-action events are cancellable only before durable or world state changes; post-action events are observational and cannot roll back work.

### Delivery and ordering

WOLBuild dispatches lifecycle events synchronously only on the correct Paper context. Expensive listeners schedule their own work. Ordering is guaranteed only within one operation’s documented lifecycle; listeners must not infer global ordering or use events as a transaction mechanism.

### API, security, and performance

Event payloads expose opaque IDs and sanitized snapshots, never writable internal models, secrets, or inaccessible resource metadata. Listener exceptions are isolated and logged. Event emission is bounded and audit events may be batched; event consumers must not block the server thread.

### Configuration and future expansion

Servers configure audit retention and diagnostic verbosity, not core authorization event suppression. New public events require API version review, cancellation semantics, and compatibility tests.
