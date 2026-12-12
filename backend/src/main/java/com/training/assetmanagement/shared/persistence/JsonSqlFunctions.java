package com.training.assetmanagement.shared.persistence;

import org.hibernate.boot.model.FunctionContributions;
import org.hibernate.boot.model.FunctionContributor;
import org.hibernate.query.sqm.function.SqmFunctionRegistry;
import org.hibernate.type.BasicType;
import org.hibernate.type.BasicTypeRegistry;
import org.hibernate.type.StandardBasicTypes;

import java.math.BigDecimal;

// Hàm SQL đọc một khóa của cột JSON cho Criteria - Criteria không viết được COLLATE / CAST.
// Đăng ký qua META-INF/services/org.hibernate.boot.model.FunctionContributor
public class JsonSqlFunctions implements FunctionContributor {

    // Chữ: So không phân biệt hoa thường, dấu - như mọi cột chữ _ci
    public static final String JSON_TEXT_CI = "json_text_ci";
    // Mã lựa chọn / ngày / true-false: So phân biệt hoa thường
    public static final String JSON_CODE = "json_code";
    // Số: 16 = 16.0
    public static final String JSON_NUMBER = "json_number";

    private static final String JSON_PATH_PREFIX = "$.";

    // ?1 = cột attributes_json, ?2 = đường dẫn '$.<mã>'
    private static final String TEXT_CI_PATTERN =
        "CONVERT(JSON_UNQUOTE(JSON_EXTRACT(?1, ?2)) USING utf8mb4) COLLATE utf8mb4_unicode_ci";
    private static final String CODE_PATTERN =
        "CONVERT(JSON_UNQUOTE(JSON_EXTRACT(?1, ?2)) USING utf8mb4) COLLATE utf8mb4_bin";
    private static final String NUMBER_PATTERN = "CAST(JSON_EXTRACT(?1, ?2) AS DECIMAL(38, 10))";

    @Override
    public void contributeFunctions(FunctionContributions contributions) {
        SqmFunctionRegistry registry = contributions.getFunctionRegistry();
        BasicTypeRegistry types = contributions.getTypeConfiguration().getBasicTypeRegistry();
        BasicType<String> stringType = types.resolve(StandardBasicTypes.STRING);
        BasicType<BigDecimal> decimalType = types.resolve(StandardBasicTypes.BIG_DECIMAL);
        registry.registerPattern(JSON_TEXT_CI, TEXT_CI_PATTERN, stringType);
        registry.registerPattern(JSON_CODE, CODE_PATTERN, stringType);
        registry.registerPattern(JSON_NUMBER, NUMBER_PATTERN, decimalType);
    }

    // Mã thuộc tính đã khớp ^[a-z][a-z0-9_]*$ nên ghép sau "$." không cần trích dẫn
    public static String jsonPath(String attributeCode) {
        return JSON_PATH_PREFIX + attributeCode;
    }
}
