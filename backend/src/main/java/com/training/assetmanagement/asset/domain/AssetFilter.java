package com.training.assetmanagement.asset.domain;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

// Bộ lọc danh sách tài sản cá biệt - kết hợp AND với viewSpec(ASSET_VIEW)
@Schema(name = "AssetFilter", description = "Filter for listing individual assets - combined with viewSpec(ASSET_VIEW)")
public record AssetFilter(String q, UUID assetTypeId, AssetStatus status, UUID managingUnitId, UUID supplierId,
                          LocalDate warrantyFrom, LocalDate warrantyTo, List<AttributeCriterion> attributes) {
}
