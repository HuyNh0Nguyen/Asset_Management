package com.training.assetmanagement.shared.web;

// Trần nhập tiền / khấu hao - dùng chung asset + catalog, khớp finance-format.ts của FE.
// JSON số của FE là double (chính xác tới 2^53): Mọi giá trị nhập và mọi tích đều nằm trong vùng an toàn
public final class FinanceFormat {

    // Nguyên giá, đơn giá tham chiếu: Một nghìn tỷ đồng
    public static final long MONEY_MAX = 1_000_000_000_000L;
    // Đơn giá lô: 10^9 x BATCH_QUANTITY_MAX (10^6) = 10^15 < 2^53
    public static final long UNIT_COST_MAX = 1_000_000_000L;
    // 600 tháng = 50 năm, chặn gõ nhầm
    public static final int DEPRECIATION_MONTHS_MAX = 600;
    public static final int INVOICE_NUMBER_MAX_LENGTH = 100;

    private FinanceFormat() {}
}
