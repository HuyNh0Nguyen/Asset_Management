package com.training.assetmanagement.catalog.domain;

import io.swagger.v3.oas.annotations.media.Schema;

// Phần sửa được của loại tài sản - mã truyền riêng khi tạo (bất biến)
@Schema(name = "AssetTypeDraft", description = "Asset type draft for creation")
public record AssetTypeDraft(String name, String description, TrackingMode trackingMode) {

    public AssetTypeDraft {
        name = name.trim();
        description = CatalogText.blankToNull(description);
    }
}
