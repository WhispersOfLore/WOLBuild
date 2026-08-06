# Item Browser

The Item Browser is a searchable, permission-aware catalog for vanilla and provider-backed building items. Builders filter by category, tag, provider, or project policy, inspect concise metadata, and obtain or select an allowed item. Favorites and recents are personal overlays on the canonical catalog.

ItemsAdder and future providers contribute normalized records through adapters; absence falls back to vanilla items. Execution validates inventory capacity, entitlement, project restrictions, and provider health. Results are paginated and payload resolution is lazy.

Requires `wolbuild.items.use` plus resource/project policy. Planned.

## Engineering Specification

### Overview and purpose

The Item Browser is the normalized discovery and entitlement surface for building materials.

### Goals

Unify vanilla and optional-provider items while retaining source, scope, and permission visibility.

### User workflow and GUI interactions

Open browser, filter/search, inspect a detail card, then select or obtain the item. Favorites and recent filters preserve search context on return.

### Technical design and data model

`CatalogItem {providerId, itemId, display, category, tags, entitlement, availability}` has an opaque stable key. Providers resolve payload only after a user action.

### Commands and configuration

`/items` and `/wolbuild items` open the browser. Configure categories, provider enablement, item limits, obtain behavior, cache TTL, and blocked IDs.

### Permissions, events, and integrations

Require `wolbuild.items.use` and optional provider/resource permissions. Emit selected/obtained events; ItemsAdder and future adapters supply normalized records.

### Security and performance

Validate item payload, inventory capacity, world/project policy, and provider health at execution. Paginate results and cache metadata; never serialize provider objects into player preferences.

### Future expansion

Asset bundles and server-curated collections can reuse the catalog contract.
