package com.training.assetmanagement.catalog.web.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.training.assetmanagement.catalog.domain.AttributeDataType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

// Quy tắc TĨNH dùng chung cho thêm / sửa định nghĩa -> 400 VALIDATION_FAILED kèm fieldErrors
// (measureUnitValid, optionsValid, deadlineTrackedValid, optionCodesUnique). CHECK của V2 là lưới cuối
public interface AttributeDefinitionPayload {

    String label();

    AttributeDataType dataType();

    boolean required();

    String measureUnit();

    List<AttributeOptionRequest> options();

    boolean deadlineTracked();

    Integer displayOrder();

    // Đơn vị đo chỉ cho NUMBER
    @JsonIgnore
    @Schema(hidden = true)
    @AssertTrue(message = "Measure unit is only allowed for NUMBER")
    default boolean isMeasureUnitValid() {
        return measureUnit() == null || measureUnit().isBlank() || dataType() == AttributeDataType.NUMBER;
    }

    // SELECT <=> ít nhất một lựa chọn
    @JsonIgnore
    @Schema(hidden = true)
    @AssertTrue(message = "SELECT requires at least one option; other types allow none")
    default boolean isOptionsValid() {
        boolean hasOptions = options() != null && !options().isEmpty();
        return dataType() == null || hasOptions == (dataType() == AttributeDataType.SELECT);
    }

    // Theo dõi hạn chỉ cho DATE
    @JsonIgnore
    @Schema(hidden = true)
    @AssertTrue(message = "Deadline tracking is only allowed for DATE")
    default boolean isDeadlineTrackedValid() {
        return !deadlineTracked() || dataType() == AttributeDataType.DATE;
    }

    // Mã lựa chọn không trùng trong màng (không có CHECK nào chặn)
    @JsonIgnore
    @Schema(hidden = true)
    @AssertTrue(message = "Option codes must be unique")
    default boolean isOptionCodesUnique() {
        if (options() == null) {
            return true;
        }
        Set<String> seen = new HashSet<>();
        return options().stream().map(AttributeOptionRequest::code).filter(Objects::nonNull).allMatch(seen::add);
    }
}
