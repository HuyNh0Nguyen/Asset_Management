package com.training.assetmanagement.catalog.domain;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

// Tham chiếu rút gọn của nhà cung cấp - status để FE gắn chip "Ngừng dùng"
@Schema(name = "SupplierRef", description = "Supplier reference with minimal information")
public record SupplierRef(UUID id, String code, String name, CatalogStatus status) {
}
