package com.training.assetmanagement.catalog.domain;

// Hai trường [TC] của loại - vừa là đầu vào lệnh ghi, vừa là kết quả lọc trường
public record AssetTypeFinance(Long referenceUnitPrice, Integer defaultDepreciationMonths) {

    public static AssetTypeFinance of(AssetType type) {
        return new AssetTypeFinance(type.getReferenceUnitPrice(), type.getDefaultDepreciationMonths());
    }
}
