package com.training.assetmanagement.system.domain;

import java.time.Year;
import java.util.Locale;

// Định dạng mã đã cấp - khớp CHECK của V10. Số vượt độ rộng thì dài ra, mã vẫn hợp lệ
public final class IssuedCodes {

    // LAP-2025-00042
    private static final String ASSET_FORMAT = "%s-%d-%05d";
    // CHAIR-L2026-0007
    private static final String BATCH_FORMAT = "%s-L%d-%04d";

    public static String assetCode(String typeCode, Year year, int number) {
        return String.format(Locale.ROOT, ASSET_FORMAT, typeCode, year.getValue(), number);
    }

    public static String batchCode(String typeCode, Year year, int number) {
        return String.format(Locale.ROOT, BATCH_FORMAT, typeCode, year.getValue(), number);
    }

    private IssuedCodes() {}
}
