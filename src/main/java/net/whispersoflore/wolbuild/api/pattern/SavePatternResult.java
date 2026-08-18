package net.whispersoflore.wolbuild.api.pattern;

public record SavePatternResult(boolean success, PatternRecord pattern, String reasonCode, String message) {

    public static SavePatternResult success(PatternRecord pattern) {
        return new SavePatternResult(true, pattern, "saved", null);
    }

    public static SavePatternResult failure(String reasonCode, String message) {
        return new SavePatternResult(false, null, reasonCode, message);
    }
}
