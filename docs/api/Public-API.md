# WOLBuild Public API

## Design

The public API is the only supported integration boundary. It exposes versioned services, immutable models, request/result objects, events, and capability discovery. Internal managers, repositories, menu classes, and provider implementations are not API.

## Service surface

| Service | Responsibility |
| --- | --- |
| `BuilderService` | Session state and Builder Mode requests. |
| `ProjectService` | Project lookup and role-aware membership operations. |
| `AssetService` | Search and metadata retrieval. |
| `SchematicService` | Durable schematic metadata and validated operations. |
| `PreviewService` | Preview lifecycle and placement-plan creation. |
| `IntegrationService` | Capability and provider health discovery. |

Methods accept actor/context and return explicit success, denial, validation, and unavailable results. They do not return `null` for expected outcomes and do not expose mutable live Bukkit objects across asynchronous boundaries.

## Compatibility

API packages, event behavior, permission implications, and persisted model schemas are versioned. Deprecate before removal in stable releases. Public APIs must document scheduler expectations, error behavior, and whether an operation changes state.

## Current status

Contract blueprint only; no public API is implemented.

## Engineering Contract

### Service access and workflow

Consumers obtain a versioned API entry point after verifying WOLBuild availability, discover capabilities, and submit actor-scoped requests. Calls return typed outcomes: success, denied, invalid, unavailable, conflict, or failed; expected failures are never represented by `null`.

### Models and commands

Public models use immutable IDs, snapshots, pagination tokens, and explicit revision/version fields. Commands remain Paper delivery concerns; API consumers use services rather than dispatching WOLBuild commands.

### Permissions, GUI, and events

Services accept actor/context so WOLBuild evaluates the same permission and scope policy used by GUI actions. API calls do not impersonate administrators. State changes emit documented public events; UI contributions use the extension contract.

### Security and performance

Validate all external input, enforce quotas, document scheduler behavior, and avoid returning live Bukkit objects from asynchronous APIs. Query methods are paginated; expensive operations are asynchronous with cancellation/status contracts.

### Future expansion

Adding service methods requires semantic-version review, compatibility tests, and deprecation path for replacements.
