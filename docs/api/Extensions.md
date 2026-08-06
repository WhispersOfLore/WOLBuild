# WOLBuild Extensions

## Purpose

Extensions allow third parties to add a bounded capability without reaching into WOLBuild internals. They are registered through a versioned API and are treated as optional, failure-isolated providers.

## Supported extension points

- Asset and item providers
- Project workflow policies
- Tool definitions and contextual actions
- Preview renderers
- Storage/export adapters
- Integration adapters and placeholder sources

An extension declares its identifier, API compatibility range, capabilities, configuration schema, and shutdown behavior. It receives services through explicit contracts, never global implementation classes.

## Safety and lifecycle

WOLBuild validates duplicate IDs, permissions, configuration, and dependency availability before enabling an extension. Extension exceptions are isolated, logged with the extension ID, and must not corrupt a builder session or placement. Extensions clean up registrations, tasks, and player UI state on disable.

## Current status

Future developer platform; extension loading policy requires owner approval before implementation.

## Engineering Contract

### Registration workflow

At startup an extension declares `id`, version, API compatibility range, capabilities, configuration schema, and lifecycle callbacks. WOLBuild validates ID uniqueness, compatibility, configuration, and declared dependencies before enabling it.

### Data and API boundaries

Extensions receive versioned services and immutable request/result models. They may register providers, tools, renderers, or policies only at approved extension points and may not retain live player/world objects across scheduler boundaries.

### Commands, GUI, permissions, and integrations

An extension may contribute a command or contextual UI action only with a namespaced ID, documented permission, accessibility fallback, cleanup route, and user-visible provider state. It cannot override WOLBuild core authority or another extension’s contract.

### Security and performance

Capabilities are least-privilege and exceptions are isolated. Registration enforces quotas; callbacks have documented thread expectations and must not block menus or Paper events. Disable removes tasks, UI state, listeners, and providers deterministically.

### Future expansion

Sandboxing and remote extensions are out of scope until lifecycle governance and trust policy are approved.
