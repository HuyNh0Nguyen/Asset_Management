package com.training.assetmanagement.catalog.web.dto.request;

import com.training.assetmanagement.access.domain.FieldGroupBody;
import com.training.assetmanagement.access.domain.FinanceTarget;
import com.training.assetmanagement.access.domain.RequestFieldGroup;
import com.training.assetmanagement.catalog.domain.TrackingMode;
import com.training.assetmanagement.shared.web.CodeFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// Không có code: Gửi lên -> 400 UNKNOWN_FIELD (mã bất biến); trường [TC] -> 403 FIELD_GROUP_FORBIDDEN
@FieldGroupBody(target = FinanceTarget.ASSET_TYPE, group = RequestFieldGroup.TECHNICAL)
@Schema(name = "UpdateAssetTypeRequest", description = "Request to update an asset type")
public record UpdateAssetTypeRequest(
    @NotBlank
    @Size(max = CodeFormat.NAME_MAX_LENGTH)
    String name,

    @Size(max = CodeFormat.DESCRIPTION_MAX_LENGTH)
    String description,

    @NotNull
    TrackingMode trackingMode
) {
}
