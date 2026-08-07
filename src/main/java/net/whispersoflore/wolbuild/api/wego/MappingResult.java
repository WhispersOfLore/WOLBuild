package net.whispersoflore.wolbuild.api.wego;

public record MappingResult(boolean success, String reasonCode, String message, WeGoMapping mapping) {

    public static MappingResult defined(WeGoMapping mapping) {
        return new MappingResult(true, "mapping-defined", null, mapping);
    }

    public static MappingResult removed() {
        return new MappingResult(true, "mapping-removed", null, null);
    }

    public static MappingResult failure(String reasonCode, String message) {
        return new MappingResult(false, reasonCode, message, null);
    }
}
