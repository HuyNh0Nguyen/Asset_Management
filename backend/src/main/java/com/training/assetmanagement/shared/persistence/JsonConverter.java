package com.training.assetmanagement.shared.persistence;

import jakarta.persistence.AttributeConverter;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

// Cột JSON <-> kiểu Java bằng Jackson 3 dựng tĩnh - không dựa vào JsonFormatMapper của Hibernate.
// Lớp con khai TypeReference cụ thể; null giữ nguyên null (SQL NULL)
public abstract class JsonConverter<T> implements AttributeConverter<T, String> {

    private static final JsonMapper MAPPER = JsonMapper.builder().build();

    private final TypeReference<T> type;

    protected JsonConverter(TypeReference<T> type) {
        this.type = type;
    }

    @Override
    public String convertToDatabaseColumn(T attribute) {
        return attribute == null ? null : MAPPER.writeValueAsString(attribute);
    }

    @Override
    public T convertToEntityAttribute(String json) {
        return json == null ? null : MAPPER.readValue(json, type);
    }
}
