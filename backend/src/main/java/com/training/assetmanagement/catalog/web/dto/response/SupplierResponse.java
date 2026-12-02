package com.training.assetmanagement.catalog.web.dto.response;

import com.training.assetmanagement.catalog.domain.CatalogStatus;
import com.training.assetmanagement.catalog.domain.SupplierAction;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import java.util.UUID;

import static io.swagger.v3.oas.annotations.media.Schema.RequiredMode.REQUIRED;

@Schema(name = "SupplierResponse", description = "Supplier with contact info, usage and allowed actions")
public record SupplierResponse(
    @Schema(requiredMode = REQUIRED) UUID id,                            // FE cần: Lệnh ghi
    @Schema(requiredMode = REQUIRED) String code,
    @Schema(requiredMode = REQUIRED) String name,
    String taxCode,
    String contactName,
    String phoneNumber,
    String email,
    String address,
    @Schema(requiredMode = REQUIRED) CatalogStatus status,
    @Schema(requiredMode = REQUIRED) CatalogUsageResponse usage,
    @Schema(requiredMode = REQUIRED) List<SupplierAction> allowedActions
) {
}
