package com.training.assetmanagement.catalog.web.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.training.assetmanagement.catalog.domain.AssetTypeAction;
import com.training.assetmanagement.catalog.domain.CatalogStatus;
import com.training.assetmanagement.catalog.domain.TrackingMode;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import java.util.UUID;

import static io.swagger.v3.oas.annotations.media.Schema.RequiredMode.REQUIRED;

@Schema(name = "AssetTypeResponse", description = "Asset type with attribute count, usage and allowed actions")
public record AssetTypeResponse(
    @Schema(requiredMode = REQUIRED) UUID id,           // FE cần: Điều hướng trang chi tiết, lệnh ghi
    @Schema(requiredMode = REQUIRED) String code,
    @Schema(requiredMode = REQUIRED) String name,
    String description,
    @Schema(requiredMode = REQUIRED) TrackingMode trackingMode,
    @Schema(requiredMode = REQUIRED) CatalogStatus status,
    @Schema(requiredMode = REQUIRED) long activeAttributeCount,
    // Chỉ có mặt khi người gọi có CATALOG_MANAGE
    @JsonInclude(JsonInclude.Include.NON_NULL) CatalogUsageResponse usage,
    @Schema(requiredMode = REQUIRED) List<AssetTypeAction> allowedActions,
    // Chỉ có mặt khi có ASSET_FINANCE_VIEW ở bất kỳ phạm vi (ANY_SCOPE): Mọi dòng như nhau
    @JsonInclude(JsonInclude.Include.NON_NULL) AssetTypeFinanceResponse finance
) {
}
