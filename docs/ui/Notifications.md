# Notifications

Notifications communicate success, progress, warning, denial, and recoverable failure without flooding builders. They identify the affected resource/action, offer a next step when useful, and use text plus color/icon. Persistent staff/audit events are distinct from transient action-bar feedback. Rate limits and per-player preferences prevent noise. Planned.

## Engineering Specification

### Workflow and model

Services publish `Notification {severity, messageKey, context, actionRoute, expiresAt}`; the UI selects chat, action bar, title, or persistent inbox according to severity and preference.

### Configuration, policy, security, performance

Configure channels, rate limits, localization, and staff retention. Do not include hidden IDs, stack traces, or protected metadata. Coalesce repeated progress and denial messages; audit only security-relevant notifications. Future web delivery is outside this contract.
