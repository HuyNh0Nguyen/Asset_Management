package com.training.assetmanagement.catalog.domain;

import io.swagger.v3.oas.annotations.media.Schema;

// Lựa chọn của thuộc tính SELECT: Mã là danh tính (phân biệt hoa thường), nhãn sửa được
@Schema(name = "AttributeOption", description = "Attribute option for select type")
public record AttributeOption(String code, String label) {
}
