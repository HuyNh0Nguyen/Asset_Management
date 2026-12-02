package com.training.assetmanagement.catalog.repository;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

// Số thuộc tính theo loại (projection GROUP BY)
@Schema(name = "AttributeCountRow", description = "Count of attributes by asset type")
public record AttributeCountRow(UUID assetTypeId, Long total) {
}
