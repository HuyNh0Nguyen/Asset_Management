package com.training.assetmanagement.catalog.domain;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(name = "AttributeDefinitionView", description = "View of attribute definition")
public record AttributeDefinitionView(AttributeDefinition definition, List<AttributeDefinitionAction> allowedActions) {
}
