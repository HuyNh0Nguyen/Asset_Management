package com.training.assetmanagement.catalog.domain;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "AttributeViolation", description = "An attribute violation record")
public record AttributeViolation(String attributeCode, AttributeViolationReason reason) {
}
