package com.training.assetmanagement.catalog.web.dto.response;

import com.training.assetmanagement.catalog.domain.CatalogStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

import static io.swagger.v3.oas.annotations.media.Schema.RequiredMode.REQUIRED;

@Schema(name = "SupplierOptionResponse", description = "Compact supplier for pickers")
public record SupplierOptionResponse(
    @Schema(requiredMode = REQUIRED) UUID id,                            // FE cần: Giá trị của bộ chọn
    @Schema(requiredMode = REQUIRED) String code,
    @Schema(requiredMode = REQUIRED) String name,
    @Schema(requiredMode = REQUIRED) CatalogStatus status
) {
}
