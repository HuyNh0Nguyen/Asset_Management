package com.training.assetmanagement.catalog.web.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import static io.swagger.v3.oas.annotations.media.Schema.RequiredMode.REQUIRED;

@Schema(name = "AttributeOptionUsageResponse", description = "How many assets or batches use an option")
public record AttributeOptionUsageResponse(
    @Schema(requiredMode = REQUIRED) String code,
    @Schema(requiredMode = REQUIRED) long count,
    @Schema(requiredMode = REQUIRED) boolean removable
) {
}
