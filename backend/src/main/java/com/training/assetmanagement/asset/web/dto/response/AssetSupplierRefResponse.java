package com.training.assetmanagement.asset.web.dto.response;

import com.training.assetmanagement.catalog.domain.CatalogStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

import static io.swagger.v3.oas.annotations.media.Schema.RequiredMode.REQUIRED;

// status để FE gắn chip "Ngừng dùng"
@Schema(name = "AssetSupplierRefResponse", description = "Short supplier reference")
public record AssetSupplierRefResponse(
    @Schema(requiredMode = REQUIRED) UUID id,
    @Schema(requiredMode = REQUIRED) String code,
    @Schema(requiredMode = REQUIRED) String name,
    @Schema(requiredMode = REQUIRED) CatalogStatus status
) {
}
