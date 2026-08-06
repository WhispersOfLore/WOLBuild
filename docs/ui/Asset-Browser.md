# Asset Browser

The Asset Browser presents paginated catalog metadata with search, type/tag/author/scope filters, Favorites, Recent, and a resource detail route. Detail shows ownership, compatibility, permission state, and available actions such as preview or project add. Searches are async, results re-check access, and unavailable items have explanatory states. Planned.

## Engineering Specification

### Workflow

`/assets` opens scoped tabs. Search/filter updates a paginated query; detail routes to preview, favorite, or authorized management and returns to the preserved query.

### Data, policy, and performance

`AssetQuery {scope, tags, author, text, cursor}` returns sanitized cards. Configure page size, search length/rate, visible sources, and cache TTL. Recheck asset/project permissions on detail/action; async queries use request revisions to discard stale results.

### Events, security, future

Asset publish/archive events invalidate pages. Never show private metadata through search counts. Future sharing uses the same scoped-query contract.
