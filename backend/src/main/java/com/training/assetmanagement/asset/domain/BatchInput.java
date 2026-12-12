package com.training.assetmanagement.asset.domain;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Map;
import java.util.UUID;

// Trường kỹ thuật của lô; name đã trim - là khóa gộp nhóm
@Schema(name = "BatchInput", description = "Batch input for asset management")
public record BatchInput(String name, int quantity, UUID supplierId, String location,
                         Map<String, Object> attributes, String technicalNote) {

    public static BatchInput of(String name, int quantity, UUID supplierId, String location,
                                Map<String, Object> attributes, String technicalNote) {
        return new BatchInput(AssetTexts.strip(name), quantity, supplierId, AssetTexts.stripToNull(location),
            attributes, AssetTexts.stripToNull(technicalNote));
    }

    public BatchInput withAttributes(Map<String, Object> values) {
        return new BatchInput(name, quantity, supplierId, location, values, technicalNote);
    }
}
