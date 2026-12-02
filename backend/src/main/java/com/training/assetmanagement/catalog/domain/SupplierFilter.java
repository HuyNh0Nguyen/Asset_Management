package com.training.assetmanagement.catalog.domain;

import io.swagger.v3.oas.annotations.media.Schema;

// q khớp mã / tên / MST / người liên hệ; null = không lọc
@Schema(name = "SupplierFilter", description = "Filter criteria for suppliers")
public record SupplierFilter(String q, CatalogStatus status) {
}
