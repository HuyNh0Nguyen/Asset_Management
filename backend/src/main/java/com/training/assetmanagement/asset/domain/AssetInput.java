package com.training.assetmanagement.asset.domain;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

// Trường kỹ thuật của tài sản cá biệt đã chuẩn hóa chữ.
// attributes là phần gửi lên cho tới khi qua AttributeValidator -> withAttributes(giá trị sẽ ghi)
@Schema(name = "AssetInput", description = "Asset input data for creating or updating an asset")
public record AssetInput(String name, String serialNumber, String manufacturer, UUID supplierId,
                         LocalDate warrantyExpiryDate, Map<String, Object> attributes, String technicalNote) {

    public static AssetInput of(String name, String serialNumber, String manufacturer, UUID supplierId,
                                LocalDate warrantyExpityDate, Map<String, Object> attributes, String technicalNote) {
        return new AssetInput(AssetTexts.strip(name), AssetTexts.strip(serialNumber),
            AssetTexts.stripToNull(manufacturer), supplierId, warrantyExpityDate, attributes,
            AssetTexts.stripToNull(technicalNote));
    }

    public AssetInput withAttributes(Map<String, Object> values) {
        return new AssetInput(name, serialNumber, manufacturer, supplierId, warrantyExpiryDate, values, technicalNote);
    }
}
