package com.training.assetmanagement.asset.web.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;

import static io.swagger.v3.oas.annotations.media.Schema.RequiredMode.REQUIRED;

// Nhóm tồn kho (loại, tên) - batches nhúng sẵn, FE mở rộng không gọi thêm API
@Schema(name = "BatchGroupResponse", description = "Stock group of batches with the same type and name")
public record BatchGroupResponse(
    @Schema(requiredMode = REQUIRED) AssetTypeRefResponse assetType,
    @Schema(requiredMode = REQUIRED) String name,
    @Schema(requiredMode = REQUIRED) long batchCount,
    @Schema(requiredMode = REQUIRED) long quantity,
    @Schema(requiredMode = REQUIRED) long availableQuantity,
    @Schema(requiredMode = REQUIRED) long allocatedQuantity,
    @Schema(requiredMode = REQUIRED) long maintenanceQuantity,
    @Schema(requiredMode = REQUIRED) long recalledQuantity,
    @Schema(requiredMode = REQUIRED) long disposedQuantity,
    @Schema(requiredMode = REQUIRED) LocalDateTime latestCreatedAt,
    @Schema(requiredMode = REQUIRED) List<BatchListItemResponse> batches
) {
}
