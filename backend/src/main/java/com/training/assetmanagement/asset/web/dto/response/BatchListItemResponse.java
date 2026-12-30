package com.training.assetmanagement.asset.web.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.UUID;

import static io.swagger.v3.oas.annotations.media.Schema.RequiredMode.REQUIRED;

// Một lô trong nhóm - allocatedQuantity suy ra. Dòng nhóm không mang finance, từng lô thì có
@Schema(name = "BatchListItemResponse", description = "Batch row inside a group")
public record BatchListItemResponse(
    @Schema(requiredMode = REQUIRED) UUID id,
    @Schema(requiredMode = REQUIRED) String code,
    @Schema(requiredMode = REQUIRED) String name,
    @Schema(requiredMode = REQUIRED) AssetUnitRefResponse managingUnit,
    @Schema(requiredMode = REQUIRED) AssetSupplierRefResponse supplier,
    String location,
    @Schema(requiredMode = REQUIRED) int quantity,
    @Schema(requiredMode = REQUIRED) int availableQuantity,
    @Schema(requiredMode = REQUIRED) int allocatedQuantity,
    @Schema(requiredMode = REQUIRED) int maintenanceQuantity,
    @Schema(requiredMode = REQUIRED) int recalledQuantity,
    @Schema(requiredMode = REQUIRED) int disposedQuantity,
    @JsonInclude(JsonInclude.Include.NON_NULL) BatchFinanceResponse finance,
    @Schema(requiredMode = REQUIRED) LocalDateTime createdAt
) {
}
