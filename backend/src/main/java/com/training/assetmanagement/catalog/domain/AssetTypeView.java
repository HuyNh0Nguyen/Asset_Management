package com.training.assetmanagement.catalog.domain;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

// usage = null khi người gọi thiếu CATALOG_MANAGE
@Schema(name = "AssetTypeView", description = "View of an asset type with usage and allowed actions")
public record AssetTypeView(AssetType type, long activeAttributeCount, CatalogUsage usage,
                            List<AssetTypeAction> allowedActions, AssetTypeFinance finance) {
}
