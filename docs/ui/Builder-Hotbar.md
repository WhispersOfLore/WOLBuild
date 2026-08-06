# Builder Hotbar

The Builder Hotbar is an optional managed shortcut layout for context-safe tools: menu, selection, asset browser, preview, project, and settings. It must preserve/restore player inventory safely, avoid item loss, announce managed state, and be disabled by policy or player preference. Tools invoke actions, not direct placement. Planned.

## Engineering Specification

### Workflow and data

Builder Mode may activate a policy-approved layout; exit restores an inventory snapshot only after conflict-safe validation. Each slot maps to a registered action ID, never an item identity alone.

### Policy, security, performance, and events

Configure enabled slots, restoration policy, protected slots, and opt-out. Recheck action permissions and prevent moving/duplicating managed controls. Emit layout activated/restored diagnostics; no repeated inventory scans beyond required events.
