package com.training.assetmanagement.catalog.web.dto.request;

import com.training.assetmanagement.access.domain.FieldGroupBody;
import com.training.assetmanagement.access.domain.FinanceTarget;
import com.training.assetmanagement.access.domain.RequestFieldGroup;
import com.training.assetmanagement.catalog.domain.CatalogFieldFormat;
import com.training.assetmanagement.catalog.domain.TrackingMode;
import com.training.assetmanagement.shared.web.CodeFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// Server không tự viết hoa mã; gửi kèm trường [TC] -> 403 FIELD_GROUP_FORBIDDEN
@FieldGroupBody(target = FinanceTarget.ASSET_TYPE, group = RequestFieldGroup.TECHNICAL)
@Schema(name = "CreateAssetTypeRequest", description = "Request to create an asset type")
public record CreateAssetTypeRequest(
    @NotBlank
    @Size(max = CatalogFieldFormat.ASSET_TYPE_CODE_MAX_LENGTH)
    @Pattern(regexp = CatalogFieldFormat.ASSET_TYPE_CODE_PATTERN)
    String code,

    @NotBlank
    @Size(max = CodeFormat.NAME_MAX_LENGTH)
    String name,

    @Size(max = CodeFormat.DESCRIPTION_MAX_LENGTH)
    String description,

    @NotNull
    TrackingMode trackingMode
) {
}
