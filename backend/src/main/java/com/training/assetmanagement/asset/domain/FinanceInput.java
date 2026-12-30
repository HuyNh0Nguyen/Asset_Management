package com.training.assetmanagement.asset.domain;

import java.time.LocalDate;

// Đầu vào chung của PUT .../finance: cost = nguyên giá (tài sản) | đơn giá (lô)
public record FinanceInput(Long cost, LocalDate depreciationStartDate, Integer depreciationMonths,
                           String invoiceNumber) {

    // Số hóa đơn: trim, rỗng -> null
    public static FinanceInput of(Long cost, LocalDate depreciationStartDate, Integer depreciationMonths,
                                  String invoiceNumber) {
        return new FinanceInput(cost, depreciationStartDate, depreciationMonths,
            AssetTexts.stripToNull(invoiceNumber));
    }
}
