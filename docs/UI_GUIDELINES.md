# WOLBuild UI Guidelines

## Navigation contract

Every menu has a clear title, current context, consistent Back and Close actions, and a deterministic return destination. Breadcrumb/context reveals project and resource scope. Closing cancels unfinished input; it never silently commits work.

## Interaction rules

- One primary action per item; move secondary actions to context menus or clear hints.
- Render disabled actions with explanations without revealing inaccessible metadata.
- Separate destructive/world-changing actions and require target-and-scope confirmation.
- Preserve search, filter, page, and selection between related menus.
- Use text, icon, and color redundantly; color is never the sole meaning.

## Performance and safety

Render paginated summaries rather than unbounded payloads. Search is asynchronous where appropriate and supplies loading, empty, and retry states. Clicks validate holder/session, actor, permission, and context. UI state expires on disconnect, module disable, or relevant context change.

## Shared components

Use shared pagination, search/filter, confirmation, notifications, empty/error state, and navigation components. Individual `docs/ui/` specifications define workflow content but may not redefine these standards.

## Status

Design standard for planned GUI implementation.
