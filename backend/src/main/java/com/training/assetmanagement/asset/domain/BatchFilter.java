package com.training.assetmanagement.asset.domain;

import com.training.assetmanagement.access.domain.FinanceField;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import java.util.Set;
import java.util.UUID;

// status của lô = bộ đếm tương ứng > 0 (ALLOCATED: Phần suy ra > 0)
@Schema(name = "BatchFilter", description = "Filter for batch assets")
public record BatchFilter(String q, UUID assetTypeId, AssetStatus status, UUID managingUnitId, UUID supplierId,
                          List<AttributeCriterion> attributes,
                          Boolean financeRecorded) {

    public Set<String> financeKeys() {
        return financeRecorded == null ? Set.of() : Set.of(FinanceField.UNIT_COST.getKey());
    }
}
