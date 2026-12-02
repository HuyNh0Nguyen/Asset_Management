package com.training.assetmanagement.catalog.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;
import java.util.Optional;

// Tên thuộc tính JPA của Supplier - dùng cho Specification và tham số sort
@Getter
@RequiredArgsConstructor
public enum SupplierAttribute {

    CODE("code", true),
    NAME("name", true),
    TAX_CODE("taxCode", false),
    CONTACT_NAME("contactName", false),
    STATUS("status", false),
    CREATED_AT("createdAt", true);

    private final String path;
    private final boolean sortable;

    // sort chỉ nhận code / name / createdAt
    public static Optional<SupplierAttribute> sortableByPath(String path) {
        return Arrays.stream(values()).filter(item -> item.sortable && item.path.equals(path)).findFirst();
    }
}
