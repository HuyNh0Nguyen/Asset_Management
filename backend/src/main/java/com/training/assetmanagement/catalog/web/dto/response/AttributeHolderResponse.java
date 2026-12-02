package com.training.assetmanagement.catalog.web.dto.response;

import com.training.assetmanagement.catalog.domain.AttributeHolderKind;
import io.swagger.v3.oas.annotations.media.Schema;

import static io.swagger.v3.oas.annotations.media.Schema.RequiredMode.REQUIRED;

// Không trả id - FE chỉ hiện mã + tên trong blocker-list
@Schema(name = "AttributeHolderResponse", description = "An asset or batch carrying a value of the attribute")
public record AttributeHolderResponse(
    @Schema(requiredMode = REQUIRED) AttributeHolderKind kind,
    @Schema(requiredMode = REQUIRED) String code,
    @Schema(requiredMode = REQUIRED) String name,
    @Schema(requiredMode = REQUIRED) boolean disposed
) {
}
