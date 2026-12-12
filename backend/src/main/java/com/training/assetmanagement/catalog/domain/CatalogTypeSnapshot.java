package com.training.assetmanagement.catalog.domain;

import java.util.List;
import java.util.UUID;

// Ảnh chụp loại + định nghĩa nạp SAU khóa đọc dòng loại - dùng cho nhập / sửa tài sản
public record CatalogTypeSnapshot(UUID id, String code, TrackingMode trackingMode, List<AttributeSpec> attributes) {
}
