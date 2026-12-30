package com.training.assetmanagement.asset.domain;

import java.time.LocalDate;

// Nhóm [TC] của MỘT lô - dòng nhóm lô không bao giờ mang finance
public record BatchFinanceView(
    Long unitCost,
    LocalDate depreciationStartDate,
    Integer depreciationMonths,
    String invoiceNumber,
    // quantity - disposedQuantity: Đơn vị đã thanh lý rời phép tính
    int depreciableUnits,
    // null khi chưa có đơn giá
    Long depreciableCost,
    Depreciation depreciation
) {

    public static BatchFinanceView of(AssetBatch batch, LocalDate today) {
        int units = batch.getQuantity() - batch.getDisposedQuantity();
        Depreciation depreciation = DepreciationCalculator.forBatch(batch.getUnitCost(), units,
                batch.getDepreciationStartDate(), batch.getDepreciationMonths(), today)
            .orElse(null);
        return new BatchFinanceView(batch.getUnitCost(), batch.getDepreciationStartDate(),
            batch.getDepreciationMonths(), batch.getInvoiceNumber(), units,
            DepreciationCalculator.depreciableCost(batch.getUnitCost(), units), depreciation);
    }
}
