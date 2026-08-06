# WeGo Integration

WeGo integration is an optional capability adapter for ecosystem roles, creator resources, team/project context, and approved workflows. WOLBuild remains fully usable without it, makes no source-code access assumption, and retains local policy as the safe default unless an administrator explicitly configures authority mapping.

The adapter exposes version/health state, normalizes identifiers, prevents cyclic calls, and logs mapping decisions. It must not leak WeGo data through WOLBuild UI or API without a matching scope/permission decision. Planned; concrete contract requires WeGo owner approval.

## Engineering Specification

### Overview, purpose, and goals

This optional adapter aligns approved WeGo context with WOLBuild workflows while retaining explicit local safety boundaries.

### User workflow and GUI interactions

Builders see mapped project/resource context only when authorized; staff view adapter health and mapping diagnostics in Administration. `/wolbuild integrations` is the command fallback.

### Commands

`/wolbuild integrations` reports authorized adapter health; no command writes mappings without a separately approved staff workflow.

### Technical design, data, configuration, and API

`WeGoMapping {externalType, externalId, localType, localId, authorityMode}` is versioned and auditable. Configure enablement, mapping rules, sync policy, failure mode, and diagnostics. Capability/health events inform the IntegrationService.

### Permissions, security, performance, and future expansion

WOLBuild rechecks its own policy after mapping; external IDs are validated and never treated as authority by default. Cache bounded read models, avoid cyclic sync, and require owner approval for write-back or cross-server features.
