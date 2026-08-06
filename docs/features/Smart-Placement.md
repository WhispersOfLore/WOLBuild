# Smart Placement

Smart Placement is an optional assistant that proposes alignment, ground fit, orientation, and conflict warnings for a placement plan. It recommends; it never silently chooses a location, overrides protection, or commits content.

Recommendations are explainable, configurable, bounded by scan budgets, and visibly distinct from validated placement. It consumes Preview and Placement contracts and is deferred until their baseline is stable. Future feature.

## Engineering Specification

### Overview, purpose, and goals

Smart Placement is advisory analysis that proposes, but never silently applies, placement adjustments.

### User workflow, commands, and GUI interactions

Builder requests suggestions from Preview Controls, inspects rationale/confidence, then explicitly accepts a proposed plan change or ignores it. `/preview suggest` is a fallback.

### Technical design, data, configuration, events, and integrations

`PlacementSuggestion {planId, type, proposedChange, rationale, confidence}` cannot mutate a plan directly. Configure heuristics, radius/time budget, confidence display, and world exclusions. Emit generated/applied events; adapters expose only approved terrain/clipboard metadata.

### Permissions, security, performance, and future expansion

Require preview authority and actor-visible scan scope. Bound/cancel analysis and revalidate an accepted plan. Advanced heuristics need ADR, test, and owner review.
