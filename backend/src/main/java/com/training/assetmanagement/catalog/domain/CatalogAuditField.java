package com.training.assetmanagement.catalog.domain;

import com.training.assetmanagement.audit.domain.AuditField;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum CatalogAuditField implements AuditField {

    CODE("code"),
    NAME("name"),
    DESCRIPTION("description"),
    TRACKING_MODE("trackingMode"),
    STATUS("status"),
    // Bản chụp khi xóa loại: Mã các thuộc tính đi theo CASCADE
    ATTRIBUTE_CODES("attributeCodes"),
    // Audit thuộc tính ghi dưới ASSET_TYPE - khóa nhận diện thuộc tính
    ATTRIBUTE_CODE("attributeCode"),
    LABEL("label"),
    DATA_TYPE("dataType"),
    REQUIRED("required"),
    MEASURE_UNIT("measureUnit"),
    // Trọn mảng [{code, label}]
    OPTIONS("options"),
    DEADLINE_TRACKED("deadlineTracked"),
    DISPLAY_ORDER("displayOrder"),
    TAX_CODE("taxCode"),
    CONTACT_NAME("contactName"),
    PHONE_NUMBER("phoneNumber"),
    EMAIL("email"),
    ADDRESS("address"),
    // [TC] của loại - che lúc đọc
    REFERENCE_UNIT_PRICE("referenceUnitPrice"),
    DEFAULT_DEPRECIATION_MONTHS("defaultDepreciationMonths");

    private final String key;
}
