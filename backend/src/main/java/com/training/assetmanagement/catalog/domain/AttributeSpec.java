package com.training.assetmanagement.catalog.domain;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Set;

// Bản rút gọn của định nghĩa cho AttributeValidator - thuần, không JPA
@Schema(name = "AttributeSpec", description = "Attribute specification for validation")
public record AttributeSpec(String code, AttributeDataType dataType, boolean required,
                            Set<String> optionCodes, CatalogStatus status) {

    public boolean isActive() {
        return status == CatalogStatus.ACTIVE;
    }
}
