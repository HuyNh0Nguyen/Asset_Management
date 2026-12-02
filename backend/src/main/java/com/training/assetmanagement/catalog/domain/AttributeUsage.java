package com.training.assetmanagement.catalog.domain;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import java.util.Map;

// Kết quả quét attributes_json của MỘT loại: Khóa có mặt là tính, kể cả tài sản DISPOSED
@Schema(name = "AttributeUsage", description = "Attribute usage for a specific asset type")
public record AttributeUsage(long valueCount, List<AttributeHolder> samples, Map<String, Long> optionCounts) {

    public static final AttributeUsage NONE = new AttributeUsage(0, List.of(), Map.of());
    // Số mẫu tối đa trả cho FE
    public static final int SAMPLE_LIMIT = 20;

    public long countOf(String optionCode) {
        return optionCounts.getOrDefault(optionCode, 0L);
    }
}
