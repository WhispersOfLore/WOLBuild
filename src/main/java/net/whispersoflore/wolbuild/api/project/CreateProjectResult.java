package net.whispersoflore.wolbuild.api.project;

public record CreateProjectResult(boolean success, String reasonCode, String message, ProjectRecord record) {

    public static CreateProjectResult success(ProjectRecord record) {
        return new CreateProjectResult(true, "project-created", null, record);
    }

    public static CreateProjectResult failure(String reasonCode, String message) {
        return new CreateProjectResult(false, reasonCode, message, null);
    }
}
