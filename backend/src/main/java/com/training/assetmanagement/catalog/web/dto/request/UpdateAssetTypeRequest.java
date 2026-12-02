package com.training.assetmanagement.catalog.web.dto.request;

import com.training.assetmanagement.catalog.domain.TrackingMode;
import com.training.assetmanagement.shared.web.CodeFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// Không có code: Gửi lên -> 400 UNKNOWN_FIELD (mã bất biến)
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
