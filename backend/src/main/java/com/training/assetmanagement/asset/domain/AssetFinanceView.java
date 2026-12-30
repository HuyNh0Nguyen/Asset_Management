package com.training.assetmanagement.asset.domain;

import java.time.LocalDate;

// Nhóm [TC] của tài sản sau lọc trường; null ở AssetView = người xm không có quyền
public record AssetFinanceView(
    Long originalCost,
    LocalDate depreciationStartDate,
    Integer depreciationMonths,
    String invoiceNumber,
    // null = chưa đủ thông tin (thiếu đầu vào hoặc DISPOSED không tìm được ngày thanh lý)
    Depreciation depreciation
) {

    // disposalDate chỉ có ý nghĩa khi DISPOSED
    public static AssetFinanceView of(Asset asset, LocalDate disposalDate, LocalDate today) {
        Depreciation depreciation = DepreciationCalculator.forAsset(asset.getOriginalCost(),
                asset.getDepreciationStartDate(), asset.getDepreciationMonths(),
                asset.getStatus() == AssetStatus.DISPOSED, disposalDate, today)
            .orElse(null);
        return new AssetFinanceView(asset.getOriginalCost(), asset.getDepreciationStartDate(),
            asset.getDepreciationMonths(), asset.getInvoiceNumber(), depreciation);
    }
}
