package com.training.assetmanagement.asset.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;
import java.util.Optional;

// Sắp xếp nhóm lô - tên tham số sort ở API
@Getter
@RequiredArgsConstructor
public enum BatchGroupSortField {

    NAME("name"),
    QUANTITY("quantity"),
    AVAILABLE_QUANTITY("availableQuantity"),
    LATEST_CREATED_AT("latestCreatedAt");

    private final String property;

    public static Optional<BatchGroupSortField> byProperty(String property) {
        return Arrays.stream(values()).filter(item -> item.property.equals(property)).findFirst();
    }
}
