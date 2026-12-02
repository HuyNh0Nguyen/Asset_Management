package com.training.assetmanagement.catalog.web.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

import static io.swagger.v3.oas.annotations.media.Schema.RequiredMode.REQUIRED;

// Dữ liệu chặn đi qua endpoint riêng, không nhét vào message lỗi
@Schema(name = "AttributeUsageResponse", description = "Who carries values of an attribute and what can still change")
public record AttributeUsageResponse(
    @Schema(requiredMode = REQUIRED) long valueCount,
    @Schema(requiredMode = REQUIRED) List<AttributeHolderResponse> samples,
    @Schema(requiredMode = REQUIRED) boolean dataTypeChangeable,
    @Schema(requiredMode = REQUIRED) List<AttributeOptionUsageResponse> options
) {
}
