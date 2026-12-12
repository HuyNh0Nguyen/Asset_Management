package com.training.assetmanagement.catalog.domain;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

// Tham chiếu rút gọn của loại tài sản cho miền khác hiển thị
@Schema(name = "AssetTypeRef", description = "Asset type reference for display in other domains")
public record AssetTypeRef(UUID id, String code, String name) {
}
