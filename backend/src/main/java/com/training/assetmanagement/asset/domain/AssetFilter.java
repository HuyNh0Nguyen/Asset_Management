package com.training.assetmanagement.asset.domain;

import com.training.assetmanagement.access.domain.FinanceField;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

// Bộ lọc danh sách tài sản cá biệt - kết hợp AND với viewSpec(ASSET_VIEW)
@Schema(name = "AssetFilter", description = "Filter for listing individual assets - combined with viewSpec(ASSET_VIEW)")
public record AssetFilter(String q, UUID assetTypeId, AssetStatus status, UUID managingUnitId, UUID supplierId,
                          LocalDate warrantyFrom, LocalDate warrantyTo, List<AttributeCriterion> attributes,
                          Boolean financeRecorded) {

    // Khóa [TC] mà bộ lọc chạm tới - đưa vào FinanceFieldGuard / thu hẹp phạm vi
    public Set<String> financeKeys() {
        return financeRecorded == null ? Set.of() : Set.of(FinanceField.ORIGINAL_COST.getKey());
    }
}
