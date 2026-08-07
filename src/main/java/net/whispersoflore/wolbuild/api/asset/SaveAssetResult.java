package net.whispersoflore.wolbuild.api.asset;

public record SaveAssetResult(boolean success, String reasonCode, String message, AssetRecord record) {

    public static SaveAssetResult success(AssetRecord record) {
        return new SaveAssetResult(true, "asset-saved", null, record);
    }

    public static SaveAssetResult failure(String reasonCode, String message) {
        return new SaveAssetResult(false, reasonCode, message, null);
    }
}
