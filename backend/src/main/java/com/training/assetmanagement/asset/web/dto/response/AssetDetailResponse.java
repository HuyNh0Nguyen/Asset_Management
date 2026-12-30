package com.training.assetmanagement.asset.web.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.training.assetmanagement.asset.domain.AssetAction;
import com.training.assetmanagement.asset.domain.AssetStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static io.swagger.v3.oas.annotations.media.Schema.RequiredMode.REQUIRED;

// attributes gồm cả khóa của thuộc tính INACTIVE; nút FE dựng chỉ từ allowedActions
@Schema(name = "AssetDetailResponse", description = "Serial asset detail")
public record AssetDetailResponse(
    @Schema(requiredMode = REQUIRED) UUID id,
    @Schema(requiredMode = REQUIRED) String code,
    @Schema(requiredMode = REQUIRED) String name,
    @Schema(requiredMode = REQUIRED) String serialNumber,
    String manufacturer,
    @Schema(requiredMode = REQUIRED) AssetTypeRefResponse assetType,
    @Schema(requiredMode = REQUIRED) AssetSupplierRefResponse supplier,
    @Schema(requiredMode = REQUIRED) AssetUnitRefResponse managingUnit,
    @Schema(requiredMode = REQUIRED) AssetStatus status,
    @JsonInclude(JsonInclude.Include.NON_NULL) AssetFinanceResponse finance,
    LocalDate warrantyExpiryDate,
    @Schema(requiredMode = REQUIRED) Map<String, Object> attributes,
    String technicalNote,
    @Schema(requiredMode = REQUIRED) LocalDateTime createdAt,
    @Schema(requiredMode = REQUIRED) LocalDateTime updatedAt,
    @Schema(requiredMode = REQUIRED) List<AssetAction> allowedActions
) {
}
