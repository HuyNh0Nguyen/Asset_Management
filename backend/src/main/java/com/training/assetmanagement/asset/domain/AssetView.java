package com.training.assetmanagement.asset.domain;

import com.training.assetmanagement.catalog.domain.AssetTypeRef;
import com.training.assetmanagement.catalog.domain.SupplierRef;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

// allowedActions chỉ tính ở chi tiết; danh sách để rỗng. finance = null: Không có quyền xem tài chính dòng này
@Schema(name = "AssetView", description = "View of asset/batch - used to determine allowed actions")
public record AssetView(Asset asset, AssetTypeRef assetType, SupplierRef supplier, AssetUnitRef managingUnit,
                        List<AssetAction> allowedActions, AssetFinanceView finance) {
}
