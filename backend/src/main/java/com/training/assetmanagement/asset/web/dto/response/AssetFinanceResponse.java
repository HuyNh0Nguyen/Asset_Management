package com.training.assetmanagement.asset.web.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

// Bên trong giữ null: originalCost null có mặt = có quyền nhưng chưa ghi nhận
@Schema(name = "AssetFinanceResponse", description = "Finance group of an individual asset")
public record AssetFinanceResponse(
    @Schema(description = "Original cost in whole VND; null = not recorded")
    Long originalCost,

    LocalDate depreciationStartDate,

    Integer depreciationMonths,

    String invoiceNumber,

    @Schema(description = "Null when inputs are incomplete")
    DepreciationResponse depreciation
) {
}
