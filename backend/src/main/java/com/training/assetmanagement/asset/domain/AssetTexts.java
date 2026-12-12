package com.training.assetmanagement.asset.domain;

// Chuẩn hóa chữ trước khi lưu - không tự viết hoa
public final class AssetTexts {

    // Trường bắt buộc: DTO đã @NotBlank
    public static String strip(String value) {
        return value.strip();
    }

    public static String stripToNull(String value) {
        if (value == null) {
            return null;
        }
        String stripped = value.strip();
        return stripped.isEmpty() ? null : stripped;
    }

    private AssetTexts() {}
}
