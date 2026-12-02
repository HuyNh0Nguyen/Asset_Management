package com.training.assetmanagement.catalog.domain;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "AttributeOptionUsage", description = "Usage information for attribute options")
public record AttributeOptionUsage(String code, long count, boolean removable) {
}
