package com.training.assetmanagement.asset.domain;

import com.training.assetmanagement.catalog.domain.AttributeDataType;
import com.training.assetmanagement.catalog.domain.AttributeSpec;
import com.training.assetmanagement.shared.web.BusinessException;
import com.training.assetmanagement.shared.web.ErrorCode;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

// Điều kiện lọc đã khớp định nghĩa của loại: Kiểu dữ liệu quyết định hàm SQL, giá trị đã ổi đúng kiểu
@Schema(name = "AttributeFilterTerm", description = "Resolved attribute filter term with validated data type and value")
public record AttributeFilterTerm(String code, AttributeDataType dataType, AttributeFilterOperator operator,
                                  Object value) {

    private static final Set<String> BOOLEAN_VALUES = Set.of(Boolean.TRUE.toString(), Boolean.FALSE.toString());

    // Mã phải có trong định nghĩa (kể cả INACTIVE - giá trị cũ vẫn tra được); CONTAINS chỉ cho TEXT
    public static List<AttributeFilterTerm> resolve(List<AttributeCriterion> criteria, List<AttributeSpec> definitions) {
        Map<String, AttributeSpec> byCode = new HashMap<>();
        definitions.forEach(spec -> byCode.put(spec.code(), spec));
        return criteria.stream()
            .map(criterion -> resolveOne(criterion, byCode.get(criterion.code())))
            .toList();
    }

    private static AttributeFilterTerm resolveOne(AttributeCriterion criterion, AttributeSpec spec) {
        if (spec == null) {
            throw invalid("Unknown attribute " + criterion.code());
        }
        if (criterion.operator() == AttributeFilterOperator.CONTAINS && spec.dataType() != AttributeDataType.TEXT) {
            throw invalid("CONTAINS is only allowed for TEXT attribute " + spec.code());
        }
        return new AttributeFilterTerm(spec.code(), spec.dataType(), criterion.operator(),
            convert(spec.dataType(), criterion.value()));
    }

    private static Object convert(AttributeDataType dataType, String value) {
        return switch (dataType) {
            case TEXT, SELECT -> value;
            case NUMBER -> parseNumber(value);
            case DATE -> parseDate(value);
            case BOOLEAN -> parseBoolean(value);
        };
    }

    private static BigDecimal parseNumber(String value) {
        try {
            return new BigDecimal(value);
        } catch (NumberFormatException ex) {
            throw invalid("Invalid number " + value);
        }
    }

    // YYYY-MM-DD, so như chuối (giá trị lưu cùng định dạng)
    private static String parseDate(String value) {
        try {
            return LocalDate.parse(value).toString();
        } catch (DateTimeParseException ex) {
            throw invalid("Invalid date " + value);
        }
    }

    // JSON true / false sau JSON_UNQUOTE là chuỗi 'true' / 'false'
    private static String parseBoolean(String value) {
        if (!BOOLEAN_VALUES.contains(value)) {
            throw invalid("Invalid boolean " + value);
        }
        return value;
    }

    private static BusinessException invalid(String detail) {
        return new BusinessException(ErrorCode.VALIDATION_FAILED, detail);
    }
}
