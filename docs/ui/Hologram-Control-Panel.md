# Hologram Control Panel

This panel controls an active preview or marker: detail level, visibility, transform shortcuts, destination summary, expiry, Confirm, and Cancel. It names the actor/project/resource and warnings. Confirm is separated from adjustment actions and repeats validation; Cancel always cleans the preview. Planned.

## Engineering Specification

### Workflow and data

Opened only with an active renderer handle, the panel reads preview/marker state and routes Confirm to Preview Controls or staff marker management. Close cancels personal previews.

### Policy, performance, and security

Configure detail choices, expiry, and marker policy. Validate owner/viewer and render handle on every click; throttle adjustments and release resources on stale state. Renderer lifecycle events refresh or close the panel.
