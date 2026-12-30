package com.training.assetmanagement.asset.web.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.training.assetmanagement.asset.domain.BatchAction;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static io.swagger.v3.oas.annotations.media.Schema.RequiredMode.REQUIRED;

@Schema(name = "BatchDetailResponse", description = "Batch detail")
public record BatchDetailResponse(
    @Schema(requiredMode = REQUIRED) UUID id,
    @Schema(requiredMode = REQUIRED) String code,
    @Schema(requiredMode = REQUIRED) String name,
    @Schema(requiredMode = REQUIRED) AssetTypeRefResponse assetType,
    @Schema(requiredMode = REQUIRED) AssetSupplierRefResponse supplier,
    @Schema(requiredMode = REQUIRED) AssetUnitRefResponse managingUnit,
    String location,
    @Schema(requiredMode = REQUIRED) int quantity,
    @Schema(requiredMode = REQUIRED) int availableQuantity,
    @Schema(requiredMode = REQUIRED) int allocatedQuantity,
    @Schema(requiredMode = REQUIRED) int maintenanceQuantity,
    @Schema(requiredMode = REQUIRED) int recalledQuantity,
    @Schema(requiredMode = REQUIRED) int disposedQuantity,
    @JsonInclude(JsonInclude.Include.NON_NULL) BatchFinanceResponse finance,
    @Schema(requiredMode = REQUIRED) Map<String, Object> attributes,
    String technicalNote,
    BatchRefResponse splitFromBatch,
    @Schema(requiredMode = REQUIRED) LocalDateTime createdAt,
    @Schema(requiredMode = REQUIRED) LocalDateTime updatedAt,
    @Schema(requiredMode = REQUIRED) List<BatchAction> allowedActions
) {
}
