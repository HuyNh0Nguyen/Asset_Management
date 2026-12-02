package com.training.assetmanagement.catalog.domain;

import java.util.List;
import java.util.UUID;

// TODO: Ảnh chụp loại + định nghĩa nạp SAU khóa đọc dòng loại - cho phần 2 (nhập / sửa tài sản, lô)
public record CatalogTypeSnapshot(UUID id, String code, TrackingMode trackingMode, List<AttributeSpec> attributes) {
}
