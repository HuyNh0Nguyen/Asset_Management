package com.training.assetmanagement.asset.domain;

import com.training.assetmanagement.shared.web.BusinessException;
import com.training.assetmanagement.shared.web.ErrorCode;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Arrays;
import java.util.List;

// Một điều kiện lọc thuộc tính động dạng <mã>:<TOÁN_TỬ>:<giá trị> - chưa khớp định nghĩa
@Schema(name = "AttributeCriterion", description = "Dynamic attribute filter criterion in the format <code>:<operator>:<value>")
public record AttributeCriterion(String code, AttributeFilterOperator operator, String value) {

    private static final String SEPARATOR = ":";
    private static final int PARTS = 3;

    public static List<AttributeCriterion> parseAll(List<String> raws) {
        return raws == null ? List.of() : raws.stream().map(AttributeCriterion::parse).toList();
    }

    // Giá trị được chứa ':' - chỉ tách hai dấu đầu; sai cú pháp -> 400
    public static AttributeCriterion parse(String raw) {
        String[] parts = raw == null ? new String[0] : raw.split(SEPARATOR, PARTS);
        if (parts.length != PARTS || parts[0].isBlank() || parts[2].isBlank()) {
            throw invalid(raw);
        }
        AttributeFilterOperator operator = Arrays.stream(AttributeFilterOperator.values())
            .filter(item -> item.name().equals(parts[1]))
            .findFirst()
            .orElseThrow(() -> invalid(raw));
        return new AttributeCriterion(parts[0], operator, parts[2].strip());
    }

    private static BusinessException invalid(String raw) {
        return new BusinessException(ErrorCode.VALIDATION_FAILED, "Invalid attribute filter " + raw);
    }
}
