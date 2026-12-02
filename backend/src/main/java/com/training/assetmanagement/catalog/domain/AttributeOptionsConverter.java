package com.training.assetmanagement.catalog.domain;

import com.training.assetmanagement.shared.persistence.JsonConverter;
import jakarta.persistence.Converter;
import tools.jackson.core.type.TypeReference;

import java.util.List;

// options_json <-> List<AttributeOption>; null giữ SQL NULL cho kiểu khác SELECT
@Converter
public class AttributeOptionsConverter extends JsonConverter<List<AttributeOption>> {

    public AttributeOptionsConverter() {
        super(new TypeReference<>() {});
    }
}
