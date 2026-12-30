package com.training.assetmanagement.asset.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;
import java.util.Optional;

// Tên thuộc tính JPA của Asset - dùng cho Specification và tham số sort
@Getter
@RequiredArgsConstructor
public enum AssetAttribute {

    ID("id", false),
    CODE("code", true),
    NAME("name", true),
    SERIAL_NUMBER("serialNumber", true),
    ASSET_TYPE_ID("assetTypeId", false),
    SUPPLIER_ID("supplierId", false),
    MANAGING_UNIT_ID("managingUnitId", false),
    STATUS("status", false),
    WARRANTY_EXPIRY_DATE("warrantyExpiryDate", true),
    ATTRIBUTES_RAW("attributesRaw", false),
    ORIGINAL_COST("originalCost", true),
    CREATED_AT("createdAt", true);

    private final String path;
    private final boolean sortable;

    public static Optional<AssetAttribute> sortableByPath(String path) {
        return Arrays.stream(values()).filter(item -> item.sortable && item.path.equals(path)).findFirst();
    }
}
