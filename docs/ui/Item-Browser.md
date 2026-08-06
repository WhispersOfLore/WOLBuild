# Item Browser UI

The Item Browser presents vanilla and provider-backed items by category, tag, provider, favorite, and recent use. Item detail communicates source, entitlement, and inventory outcome before obtain/select. Provider absence, full inventory, and denied scope are first-class states. Planned.

## Engineering Specification

### Workflow

`/items` opens catalog filters; detail offers select/obtain only after live entitlement and inventory checks, then returns to retained context.

### Data, policy, and performance

Cards use provider-neutral descriptors; configure providers, categories, page size, obtain behavior, and cache TTL. Provider health and permissions are rechecked on click. Search is paginated/lazy; provider payloads are never rendered as raw objects.

### Events, security, future

Item selected/obtained events feed recents. Validate IDs and prevent duplicated grant actions. Future bundles reuse item-detail workflow.
