package com.training.assetmanagement.asset.web.dto.request;

import com.training.assetmanagement.access.domain.FieldGroupBody;
import com.training.assetmanagement.access.domain.FinanceTarget;
import com.training.assetmanagement.access.domain.RequestFieldGroup;
import com.training.assetmanagement.asset.domain.AssetFieldFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

import static io.swagger.v3.oas.annotations.media.Schema.RequiredMode.REQUIRED;

// PUT thay trọn nhóm [TC]: Nguyên giá bắt buộc - đã ghi nhận thì không "bỏ ghi nhận"; trường khác để trống được.
// Kèm trường kỹ thuật -> 403 FIELD_GROUP_FORBIDDEN
@FieldGroupBody(target = FinanceTarget.ASSET, group = RequestFieldGroup.FINANCE,
    foreignBodies = {CreateAssetRequest.class, UpdateAssetRequest.class})
@Schema(name = "UpdateAssetFinanceRequest", description = "Replace the whole finance group of an individual asset")
public record UpdateAssetFinanceRequest(
    @Schema(requiredMode = REQUIRED, description = "Original cost in whole VND")
    @NotNull
    @PositiveOrZero
    @Max(AssetFieldFormat.MONEY_MAX)
    Long originalCost,

    @Schema(description = "Depreciation start date; empty = depreciation not computable yet")
    LocalDate depreciationStartDate,

    @Schema(description = "Straight-line depreciation months")
    @Positive
    @Max(AssetFieldFormat.DEPRECIATION_MONTHS_MAX)
    Integer depreciationMonths,

    @Size(max = AssetFieldFormat.INVOICE_NUMBER_MAX_LENGTH)
    String invoiceNumber
) {
}
