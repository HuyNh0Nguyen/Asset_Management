package com.training.assetmanagement.asset.web.dto.request;

import com.training.assetmanagement.access.domain.FieldGroupBody;
import com.training.assetmanagement.access.domain.FinanceTarget;
import com.training.assetmanagement.access.domain.RequestFieldGroup;
import com.training.assetmanagement.asset.domain.AssetFieldFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.util.Map;
import java.util.UUID;

@FieldGroupBody(target = FinanceTarget.ASSET_BATCH, group = RequestFieldGroup.TECHNICAL)
@Schema(name = "CreateBatchRequest", description = "Register a quantity batch")
public record CreateBatchRequest(
    @NotNull
    UUID assetTypeId,

    @NotBlank
    @Size(max = AssetFieldFormat.NAME_MAX_LENGTH)
    String name,

    @NotNull
    @Positive
    @Max(AssetFieldFormat.BATCH_QUANTITY_MAX)
    Integer quantity,

    @NotNull
    UUID supplierId,

    @NotNull
    UUID managingUnitId,

    @Size(max = AssetFieldFormat.LOCATION_MAX_LENGTH)
    String location,

    @NotNull
    Map<String, Object> attributes,

    @Size(max = AssetFieldFormat.NOTE_MAX_LENGTH)
    String technicalNote
) {
}
