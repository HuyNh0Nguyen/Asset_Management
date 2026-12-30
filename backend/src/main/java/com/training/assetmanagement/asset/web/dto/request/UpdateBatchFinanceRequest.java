package com.training.assetmanagement.asset.web.dto.request;

import com.training.assetmanagement.access.domain.FieldGroupBody;
import com.training.assetmanagement.access.domain.FinanceTarget;
import com.training.assetmanagement.access.domain.RequestFieldGroup;
import com.training.assetmanagement.asset.domain.AssetFieldFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

import static io.swagger.v3.oas.annotations.media.Schema.RequiredMode.REQUIRED;

// Ngày bắt đầu mặc định = ngày tạo lô là gợi ý của FE - server lưu đúng thứ được gửi
@FieldGroupBody(target = FinanceTarget.ASSET_BATCH, group = RequestFieldGroup.FINANCE,
    foreignBodies = {CreateBatchRequest.class, UpdateBatchRequest.class})
@Schema(name = "UpdateBatchFinanceRequest", description = "Replace the whole finance group of a batch")
public record UpdateBatchFinanceRequest(
    @Schema(requiredMode = REQUIRED, description = "Unit cost in whole VND")
    @NotNull
    @PositiveOrZero
    @Max(AssetFieldFormat.UNIT_COST_MAX)
    Long unitCost,

    LocalDate depreciationStartDate,

    @Positive
    @Max(AssetFieldFormat.DEPRECIATION_MONTHS_MAX)
    Integer depreciationMonths,

    @Size(max = AssetFieldFormat.INVOICE_NUMBER_MAX_LENGTH)
    String invoiceNumber
) {
}
