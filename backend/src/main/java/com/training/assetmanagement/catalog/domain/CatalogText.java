package com.training.assetmanagement.catalog.domain;

// Chuẩn hóa chữ của danh mục: Trường tùy chọn rỗng -> null
public final class CatalogText {

    public static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private CatalogText() {}
}
