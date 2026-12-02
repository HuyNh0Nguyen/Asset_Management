package com.training.assetmanagement.catalog.domain;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

// Bản rút gọn cho bộ chọn - gồm cả INACTIVE (bộ lọc tra cứu cần), bộ chọn khi ghi tự bỏ
@Schema(name = "SupplierOption", description = "Supplier option for selection")
public record SupplierOption(UUID id, String code, String name, CatalogStatus status) {
}
