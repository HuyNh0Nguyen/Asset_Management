package com.training.assetmanagement.asset.web.dto.request;

import com.training.assetmanagement.access.domain.FieldGroupBody;
import com.training.assetmanagement.access.domain.FinanceTarget;
import com.training.assetmanagement.access.domain.RequestFieldGroup;
import com.training.assetmanagement.asset.domain.AssetFieldFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.util.Map;
import java.util.UUID;

// quantity đổi được chỉ khi chưa có biến động ngoài T01 (422 BATCH_QUANTITY_LOCKED); [TC] -> 403 FIELD_GROUP_FORBIDDEN
@FieldGroupBody(target = FinanceTarget.ASSET_BATCH, group = RequestFieldGroup.TECHNICAL)
@Schema(name = "UpdateBatchRequest", description = "Replace technical fields of a batch")
public record UpdateBatchRequest(
    @NotBlank
    @Size(max = AssetFieldFormat.NAME_MAX_LENGTH)
    String name,

    @NotNull
    @Positive
    @Max(AssetFieldFormat.BATCH_QUANTITY_MAX)
    Integer quantity,

    @NotNull
    UUID supplierId,

    @Size(max = AssetFieldFormat.LOCATION_MAX_LENGTH)
    String location,

    @NotNull
    Map<String, Object> attributes,

    @Size(max = AssetFieldFormat.NOTE_MAX_LENGTH)
    String technicalNote
) {
}
