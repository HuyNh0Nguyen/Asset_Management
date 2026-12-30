package com.training.assetmanagement.asset.web.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

import static io.swagger.v3.oas.annotations.media.Schema.RequiredMode.REQUIRED;

@Schema(name = "BatchFinanceResponse", description = "Finance group of a single batch")
public record BatchFinanceResponse(
    @Schema(description = "Unit cost in whole VND; null = not recorded")
    Long unitCost,

    LocalDate depreciationStartDate,

    Integer depreciationMonths,

    String invoiceNumber,

    @Schema(requiredMode = REQUIRED, description = "Quantity minus disposed quantity")
    int depreciableUnits,

    @Schema(description = "unitCost × depreciableUnits; null when unitCost is null")
    Long depreciableCost,

    @Schema(description = "Null when inputs are incomplete")
    DepreciationResponse depreciation
) {
}
