package com.training.assetmanagement.catalog.web.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "AssetTypeFinanceResponse", description = "Finance parameters of an asset type")
public record AssetTypeFinanceResponse(
    @Schema(description = "Null = type not open for requests")
    Long referenceUnitPrice,

    Integer defaultDepreciationMonths
) {
}
