# WorldGuard Integration Reference

WorldGuard optionally contributes region/protection decisions to scoped builder and placement actions. WOLBuild queries it through an adapter and combines the answer with its own permissions, project policy, and limits. Missing or erroring provider state must be visible to administrators and follow configured fail-safe policy; it must never be silently treated as permission.
