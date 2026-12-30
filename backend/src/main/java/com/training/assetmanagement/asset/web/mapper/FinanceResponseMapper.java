package com.training.assetmanagement.asset.web.mapper;

import com.training.assetmanagement.asset.domain.AssetFinanceView;
import com.training.assetmanagement.asset.domain.BatchFinanceView;
import com.training.assetmanagement.asset.domain.Depreciation;
import com.training.assetmanagement.asset.web.dto.response.AssetFinanceResponse;
import com.training.assetmanagement.asset.web.dto.response.BatchFinanceResponse;
import com.training.assetmanagement.asset.web.dto.response.DepreciationResponse;

// null vào -> null ra, để @JsonInclude(NON_NULL) của DTO cha bỏ hẳn khóa finance
public final class FinanceResponseMapper {

    public static AssetFinanceResponse toResponse(AssetFinanceView view) {
        return view == null ? null : new AssetFinanceResponse(view.originalCost(), view.depreciationStartDate(),
            view.depreciationMonths(), view.invoiceNumber(), toResponse(view.depreciation()));
    }

    public static BatchFinanceResponse toResponse(BatchFinanceView view) {
        return view == null ? null : new BatchFinanceResponse(view.unitCost(), view.depreciationStartDate(),
            view.depreciationMonths(), view.invoiceNumber(), view.depreciableUnits(), view.depreciableCost(),
            toResponse(view.depreciation()));
    }

    private static DepreciationResponse toResponse(Depreciation depreciation) {
        return depreciation == null ? null : new DepreciationResponse(depreciation.depreciatedMonths(),
            depreciation.monthlyDepreciation(), depreciation.accumulatedDepreciation(), depreciation.residualValue());
    }

    private FinanceResponseMapper() {}
}
