package com.training.assetmanagement.catalog.domain;

import io.swagger.v3.oas.annotations.media.Schema;

// Số tài sản / lô tham chiếu tới một loại hoặc một nhà cung cấp - tính cả đã thanh lý
@Schema(name = "CatalogUsage", description = "Catalog usage for asset type or vendor")
public record CatalogUsage(long assetCount, long batchCount) {

    public static final CatalogUsage EMPTY = new CatalogUsage(0, 0);

    public boolean isEmpty() {
        return assetCount == 0 && batchCount == 0;
    }
}
