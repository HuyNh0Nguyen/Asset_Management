package com.training.assetmanagement.catalog.domain;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Set;

// Phần thay đổi của một lần sửa cần quét JSON
@Schema(name = "AttributeDefinitionChange", description = "Change to an attribute definition")
public record AttributeDefinitionChange(boolean dataTypeChanged, Set<String> removedOptionCodes) {

    public boolean needsScan() {
        return dataTypeChanged || !removedOptionCodes.isEmpty();
    }
}
