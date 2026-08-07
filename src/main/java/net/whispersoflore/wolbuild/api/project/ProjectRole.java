package net.whispersoflore.wolbuild.api.project;

/**
 * docs/PERMISSIONS.md "Scope and roles": "Project roles—Owner, Manager,
 * Builder, Reviewer, and Viewer—add project-scoped capability. A project
 * role never overrides a missing server permission, resource policy,
 * configured limit, or external protection rule."
 */
public enum ProjectRole {
    OWNER,
    MANAGER,
    BUILDER,
    REVIEWER,
    VIEWER;

    /** Owner/Manager may change membership and project state; Builder/Reviewer/Viewer may not. */
    public boolean canManageMembers() {
        return this == OWNER || this == MANAGER;
    }
}
