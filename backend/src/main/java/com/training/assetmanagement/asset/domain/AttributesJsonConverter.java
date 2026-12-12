package com.training.assetmanagement.asset.domain;

import com.training.assetmanagement.shared.persistence.JsonConverter;
import jakarta.persistence.Converter;
import tools.jackson.core.type.TypeReference;

import java.util.LinkedHashMap;
import java.util.Map;

// attributes_json <-> Map; ck_*_attributes_object: Luôn là object, không bao giờ SQL NULL
@Converter
public class AttributesJsonConverter extends JsonConverter<Map<String, Object>> {

    private static final String EMPTY_OBJECT = "{}";

    public AttributesJsonConverter() {
        super(new TypeReference<>() {});
    }

    @Override
    public String convertToDatabaseColumn(Map<String, Object> attribute) {
        return attribute == null || attribute.isEmpty() ? EMPTY_OBJECT : super.convertToDatabaseColumn(attribute);
    }

    @Override
    public Map<String, Object> convertToEntityAttribute(String json) {
        Map<String, Object> value = super.convertToEntityAttribute(json);
        return value == null ? new LinkedHashMap<>() : value;
    }
}
