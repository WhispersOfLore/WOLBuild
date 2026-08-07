# Notifications

Notifications communicate success, progress, warning, denial, and recoverable failure without flooding builders. They identify the affected resource/action, offer a next step when useful, and use text plus color/icon. Persistent staff/audit events are distinct from transient action-bar feedback. Rate limits and per-player preferences prevent noise. **Foundation implemented as of Phase 5** (`NotificationDispatcher`): severity-based channel selection (action bar for success/progress, chat for warning/denial/error). Rate limits, per-player preferences, and the persistent staff inbox remain planned -- no configuration exists yet to drive them.

## Engineering Specification

### Workflow and model

Services publish `Notification {severity, messageKey, context, actionRoute, expiresAt}`; the UI selects chat, action bar, title, or persistent inbox according to severity and preference.

### Configuration, policy, security, performance

Configure channels, rate limits, localization, and staff retention. Do not include hidden IDs, stack traces, or protected metadata. Coalesce repeated progress and denial messages; audit only security-relevant notifications. Future web delivery is outside this contract.
