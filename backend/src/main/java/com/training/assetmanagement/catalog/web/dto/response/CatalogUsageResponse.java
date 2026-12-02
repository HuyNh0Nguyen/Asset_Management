package com.training.assetmanagement.catalog.web.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import static io.swagger.v3.oas.annotations.media.Schema.RequiredMode.REQUIRED;

@Schema(name = "CatalogUsageResponse", description = "Number of assets and batches referencing a catalog item")
public record CatalogUsageResponse(
    @Schema(requiredMode = REQUIRED) long assetCount,
    @Schema(requiredMode = REQUIRED) long batchCount
) {
}
