package com.training.assetmanagement.catalog.web.dto.request;

import com.training.assetmanagement.access.domain.FieldGroupBody;
import com.training.assetmanagement.access.domain.FinanceTarget;
import com.training.assetmanagement.access.domain.RequestFieldGroup;
import com.training.assetmanagement.shared.web.FinanceFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Positive;

// Cả hai để trống được: Đơn giá về NULL = "đóng đề xuất" loại này - thao tác nghiệp vụ hợp lệ
@FieldGroupBody(target = FinanceTarget.ASSET_TYPE, group = RequestFieldGroup.FINANCE,
    foreignBodies = {CreateAssetTypeRequest.class, UpdateAssetTypeRequest.class})
@Schema(name = "UpdateAssetTypeFinanceRequest", description = "Replace the finance parameters of an asset type")
public record UpdateAssetTypeFinanceRequest(
    @Schema(description = "Reference unit price in whole VND; empty = type not open for requests")
    @Positive
    @Max(FinanceFormat.MONEY_MAX)
    Long referenceUnitPrice,

    @Schema(description = "Default depreciation months, suggested when recording asset finance")
    @Positive
    @Max(FinanceFormat.DEPRECIATION_MONTHS_MAX)
    Integer defaultDepreciationMonths
) {
}
