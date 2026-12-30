package com.training.assetmanagement.asset.web.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.training.assetmanagement.asset.domain.AssetStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import static io.swagger.v3.oas.annotations.media.Schema.RequiredMode.REQUIRED;

// TODO: Phần 4 cộng thumbnailUrl, phase 7 cộng holder
public record AssetListItemResponse(
    @Schema(requiredMode = REQUIRED) UUID id,
    @Schema(requiredMode = REQUIRED) String code,
    @Schema(requiredMode = REQUIRED) String name,
    @Schema(requiredMode = REQUIRED) String serialNumber,
    @Schema(requiredMode = REQUIRED) AssetTypeRefResponse assetType,
    @Schema(requiredMode = REQUIRED) AssetSupplierRefResponse supplier,
    @Schema(requiredMode = REQUIRED) AssetUnitRefResponse managingUnit,
    @Schema(requiredMode = REQUIRED) AssetStatus status,
    @JsonInclude(JsonInclude.Include.NON_NULL) AssetFinanceResponse finance,
    LocalDate warrantyExpiryDate,
    @Schema(requiredMode = REQUIRED) LocalDateTime createdAt
) {
}
