# WOLBuild Repository Layout

## Intent

The repository separates platform contracts from Paper delivery details so modules evolve without circular dependencies.

```text
core/           lifecycle, configuration, services, shared primitives
api/            stable public API, events, extension contracts
modules/        bounded product capabilities
integrations/   optional ecosystem-provider adapters
plugin/         Paper bootstrap, commands, listeners, GUI delivery
database/       repositories, migrations, persistence providers
assets/         packaged resources and defaults
docs/           product, API, feature, UI, ADR, reference documentation
```

## Dependency direction

Core depends on no product module. API uses stable shared contracts. Modules depend on core/API, never another module’s internals. Integrations depend on API and optional external APIs. Plugin composes modules and translates Paper interactions. Database implements repository contracts without leaking persistence detail upward.

## Change rules

New code belongs beside its bounded capability. Persistent models require storage, migration, permission, configuration, test, API/event, and documentation review. External providers belong in adapters. Directory changes require an ADR and owner approval.

## Status

Planned architecture layout; no implementation structure is implied beyond the existing tree.
