package com.training.assetmanagement.asset.web.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import static io.swagger.v3.oas.annotations.media.Schema.RequiredMode.REQUIRED;

// Khối suy ra - tính lúc đọc, không lưu
@Schema(name = "DepreciationResponse", description = "Straight-line depreciation as of today (or the disposal date)")
public record DepreciationResponse(
    @Schema(requiredMode = REQUIRED) int depreciatedMonths,
    @Schema(requiredMode = REQUIRED) long monthlyDepreciation,
    @Schema(requiredMode = REQUIRED) long accumulatedDepreciation,
    @Schema(requiredMode = REQUIRED) long residualValue
) {
}
