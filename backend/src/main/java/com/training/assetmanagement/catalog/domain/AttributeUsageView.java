package com.training.assetmanagement.catalog.domain;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

// options rỗng khi kiểu khác SELECT
@Schema(name = "AttributeUsageView", description = "View of attribute usage information")
public record AttributeUsageView(long valueCount, List<AttributeHolder> samples, boolean dataTypeChangeable,
                                 List<AttributeOptionUsage> options) {
}
