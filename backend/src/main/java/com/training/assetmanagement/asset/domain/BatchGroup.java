package com.training.assetmanagement.asset.domain;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

// Nhóm tồn kho theo (loại, tên) - gộp theo collation _ci của cột; tổng chỉ gồm lô người xem thấy
@Schema(name = "BatchGroup", description = "Batch group for asset management")
public record BatchGroup(UUID assetTypeId, String name, long batchCount, long quantity, long availableQuantity,
                         long maintenanceQuantity, long recalledQuantity, long disposedQuantity,
                         LocalDateTime latestCreatedAt, List<AssetBatch> batches) {

    // Không đọc allocations
    public long allocatedQuantity() {
        return quantity - (availableQuantity + maintenanceQuantity + recalledQuantity + disposedQuantity);
    }
}
