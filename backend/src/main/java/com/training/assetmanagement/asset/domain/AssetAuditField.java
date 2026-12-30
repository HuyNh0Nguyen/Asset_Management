package com.training.assetmanagement.asset.domain;

import com.training.assetmanagement.audit.domain.AuditField;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AssetAuditField implements AuditField {

    CODE("code"),
    ASSET_TYPE_ID("assetTypeId"),
    NAME("name"),
    SERIAL_NUMBER("serialNumber"),
    MANUFACTURER("manufacturer"),
    SUPPLIER_ID("supplierId"),
    WARRANTY_EXPIRY_DATE("warrantyExpiryDate"),
    MANAGING_UNIT_ID("managingUnitId"),
    // Chỉ các khóa đổi ở UPDATE
    ATTRIBUTES("attributes"),
    TECHNICAL_NOTE("technicalNote"),
    STATUS("status"),
    QUANTITY("quantity"),
    AVAILABLE_QUANTITY("availableQuantity"),
    MAINTENANCE_QUANTITY("maintenanceQuantity"),
    RECALLED_QUANTITY("recalledQuantity"),
    DISPOSED_QUANTITY("disposedQuantity"),
    LOCATION("location"),
    SPLIT_FROM_BATCH_ID("splitFromBatchId"),
    // [TC] - bản chụp xóa + UPDATE sửa tài chính, che lúc đọc
    ORIGINAL_COST("originalCost"),
    UNIT_COST("unitCost"),
    DEPRECIATION_START_DATE("depreciationStartDate"),
    DEPRECIATION_MONTHS("depreciationMonths"),
    INVOICE_NUMBER("invoiceNumber"),
    IMAGE_FILE_IDS("imageFileIds"),
    CREATED_BY("createdBy"),
    CREATED_AT("createdAt");

    private final String key;
}
