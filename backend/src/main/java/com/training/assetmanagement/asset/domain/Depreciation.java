package com.training.assetmanagement.asset.domain;

import io.swagger.v3.oas.annotations.media.Schema;

// Kết quả khấu hao tại một ngày tính - không lưu
@Schema(name = "Depreciation", description = "Depreciation result at a specific date - not stored")
public record Depreciation(
    int depreciatedMonths,
    long monthlyDepreciation,
    long accumulatedDepreciation,
    long residualValue
) {
}
