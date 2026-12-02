package com.training.assetmanagement.catalog.domain;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

// Phần sửa được của định nghĩa thuộc tính - mã truyền riêng khi tạo.
// Trường không áp dụng cho kiểu dữ liệu -> null / false
@Schema(name = "AttributeDefinitionDraft", description = "Attribute definition draft for creation")
public record AttributeDefinitionDraft(
    String label,
    AttributeDataType dataType,
    boolean required,
    String measureUnit,
    List<AttributeOption> options,
    boolean deadlineTracked,
    int displayOrder
) {

    public AttributeDefinitionDraft {
        label = label.trim();
        measureUnit = dataType == AttributeDataType.NUMBER ? CatalogText.blankToNull(measureUnit) : null;
        options = dataType == AttributeDataType.SELECT && options != null
            ? options.stream().map(option -> new AttributeOption(option.code(), option.label().trim())).toList()
            : null;
        deadlineTracked = dataType == AttributeDataType.DATE && deadlineTracked;
    }

    public Set<String> optionCodes() {
        return options == null
            ? Set.of()
            : options.stream().map(AttributeOption::code).collect(Collectors.toCollection(LinkedHashSet::new));
    }
}
