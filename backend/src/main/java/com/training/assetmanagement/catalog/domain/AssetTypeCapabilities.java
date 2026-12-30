package com.training.assetmanagement.catalog.domain;

// Năng lực của người gọi trên loại tài sản - thay cho boolean canManage
public record AssetTypeCapabilities(
    // CATALOG_MANAGE: Năm hành động cũ
    boolean canManage,
    // ASSET_FINANCE_VIEW ∧ ASSET_FINANCE_EDIT ở bất kỳ phạm vi (ANY_SCOPE)
    boolean canEditFinance
) {

    // Lệnh quản lý danh mục: @PreAuthorize(CATALOG_MANAGE) đã kiểm; canEditFinance không được đọc
    public static AssetTypeCapabilities forManageCommand() {
        return new AssetTypeCapabilities(true, true);
    }
}
