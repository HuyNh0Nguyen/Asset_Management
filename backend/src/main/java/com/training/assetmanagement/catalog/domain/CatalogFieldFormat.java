package com.training.assetmanagement.catalog.domain;

// Định dạng riêng của danh mục - khớp CHECK của V2; FE báo sớm, server là chuẩn
public final class CatalogFieldFormat {

    // Mã loại là tiền tố mã tài sản (LAP-2026-00042) nên không có gạch dưới
    public static final String ASSET_TYPE_CODE_PATTERN = "^[A-Z0-9]+$";
    public static final int ASSET_TYPE_CODE_MAX_LENGTH = 20;
    // snake_case - khóa trong attributes_json
    public static final String ATTRIBUTE_CODE_PATTERN = "^[a-z][a-z0-9_]*$";
    public static final int ATTRIBUTE_CODE_MAX_LENGTH = 50;
    public static final int MEASURE_UNIT_MAX_LENGTH = 50;
    public static final int OPTION_MAX_COUNT = 100;
    public static final int TEXT_VALUE_MAX_LENGTH = 500;
    // MST 10 số, chi nhánh thêm -XXX; nhóm tùy chọn để chuỗi rỗng qua được rồi chuẩn hóa thành null
    public static final String TAX_CODE_PATTERN = "^([0-9]{10}(-[0-9]{3})?)?$";

    private CatalogFieldFormat() {}
}
