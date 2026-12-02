package com.training.assetmanagement.catalog.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

// Tên ràng buộc unique của V2 - đổi DataIntegrityViolationException thành mã lỗi nghiệp vụ
@Getter
@RequiredArgsConstructor
public enum CatalogConstraint {

    UK_ASSET_TYPES_CODE("uk_asset_types_code"),
    UK_ATTRIBUTE_DEFINITIONS_TYPE_CODE("uk_attribute_definitions_type_code"),
    UK_SUPPLIERS_CODE("uk_suppliers_code");

    private final String constraintName;
}
