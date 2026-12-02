package com.training.assetmanagement.catalog.domain;

import io.swagger.v3.oas.annotations.media.Schema;

// Một tài sản / lô đang mang giá trị thuộc tính - mẫu cho blocker-list
@Schema(name = "AttributeHolder", description = "An asset or batch holding attribute values")
public record AttributeHolder(AttributeHolderKind kind, String code, String name, boolean disposed) {
}
