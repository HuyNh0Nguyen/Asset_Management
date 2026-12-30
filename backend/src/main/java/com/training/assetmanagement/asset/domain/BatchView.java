package com.training.assetmanagement.asset.domain;

import com.training.assetmanagement.catalog.domain.AssetTypeRef;
import com.training.assetmanagement.catalog.domain.SupplierRef;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

// splitFromBatch = null khi không tách từ lô nào; finance = null khi không có quyền xem tài chính lô này
@Schema(name = "BatchView", description = "Batch view for asset management")
public record BatchView(AssetBatch batch, AssetTypeRef assetType, SupplierRef supplier, AssetUnitRef managingUnit,
                        BatchRef splitFromBatch, List<BatchAction> allowedActions, BatchFinanceView finance) {
}
