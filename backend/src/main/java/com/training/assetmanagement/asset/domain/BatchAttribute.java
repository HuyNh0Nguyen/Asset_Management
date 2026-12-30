package com.training.assetmanagement.asset.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

// Tên thuộc tính JPA của AssetBatch
@Getter
@RequiredArgsConstructor
public enum BatchAttribute {

    ID("id"),
    CODE("code"),
    NAME("name"),
    ASSET_TYPE_ID("assetTypeId"),
    SUPPLIER_ID("supplierId"),
    MANAGING_UNIT_ID("managingUnitId"),
    LOCATION("location"),
    QUANTITY("quantity"),
    AVAILABLE_QUANTITY("availableQuantity"),
    MAINTENANCE_QUANTITY("maintenanceQuantity"),
    RECALLED_QUANTITY("recalledQuantity"),
    DISPOSED_QUANTITY("disposedQuantity"),
    ATTRIBUTES_RAW("attributesRaw"),
    UNIT_COST("unitCost"),
    CREATED_AT("createdAt");

    private final String path;
}
