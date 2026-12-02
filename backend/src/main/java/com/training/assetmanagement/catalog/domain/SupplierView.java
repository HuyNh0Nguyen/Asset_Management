package com.training.assetmanagement.catalog.domain;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(name = "SupplierView", description = "View of a supplier")
public record SupplierView(Supplier supplier, CatalogUsage usage, List<SupplierAction> allowedActions) {
}
