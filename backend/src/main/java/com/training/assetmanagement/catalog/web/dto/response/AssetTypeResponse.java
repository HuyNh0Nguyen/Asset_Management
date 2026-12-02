package com.training.assetmanagement.catalog.web.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.training.assetmanagement.catalog.domain.AssetTypeAction;
import com.training.assetmanagement.catalog.domain.CatalogStatus;
import com.training.assetmanagement.catalog.domain.TrackingMode;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import java.util.UUID;

import static io.swagger.v3.oas.annotations.media.Schema.RequiredMode.REQUIRED;

// Phần tài chính sẽ thêm object finance (NON_NULL) - thay đổi cộng thêm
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
    @Schema(requiredMode = REQUIRED) List<AssetTypeAction> allowedActions
) {
}
