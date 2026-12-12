package com.training.assetmanagement.asset.domain;

import com.training.assetmanagement.catalog.domain.AssetTypeRef;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

// Mỗi nhóm nhúng sẵn danh sách lô - mở rộng trên FE không gọi thêm API
@Schema(name = "BatchGroupView", description = "Embedded batch group view with preloaded batch list for frontend")
public record BatchGroupView(BatchGroup group, AssetTypeRef assetType, List<BatchView> batches) {
}
