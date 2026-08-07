package net.whispersoflore.wolbuild.api.project;

/** Outcome of a membership mutation ({@code addMember}/{@code removeMember}). */
public record ProjectResult(boolean success, String reasonCode, String message) {

    public static ProjectResult success(String reasonCode) {
        return new ProjectResult(true, reasonCode, null);
    }

    public static ProjectResult failure(String reasonCode, String message) {
        return new ProjectResult(false, reasonCode, message);
    }
}
