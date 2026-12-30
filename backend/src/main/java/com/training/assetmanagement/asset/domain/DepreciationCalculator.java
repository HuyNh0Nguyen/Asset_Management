package com.training.assetmanagement.asset.domain;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

// Khấu hao đường thẳng - hàm thuần: Không I/O, không Clock, ngày tính do bên gọi truyền.
// Đồng VND nguyên: Khấu hao tháng làm tròn xuống, tháng cuối nhận phần dư
public final class DepreciationCalculator {

    // Thiếu bất kỳ đầu vào nào -> empty = "Chưa đủ thông tin tài chính", không đoán
    public static Optional<Depreciation> compute(Long cost, LocalDate startDate, Integer months, LocalDate asOf) {
        if (cost == null || startDate == null || months == null || asOf == null || months <= 0) {
            return Optional.empty();
        }
        // Tháng tròn theo ngày-trong-tháng: 31/01 -> 28/02 là 0 tháng, -> 01/03 là 1 tháng
        long elapsed = startDate.isAfter(asOf) ? 0 : Math.min(ChronoUnit.MONTHS.between(startDate, asOf), months);
        long monthly = cost / months;
        long accumulated = elapsed == months ? cost : monthly * elapsed;
        return Optional.of(new Depreciation((int) elapsed, monthly, accumulated, cost - accumulated));
    }

    // Tài sản: Dừng ử ngày thanh lý; DISPOSED mà không có ngày -> empty (không lấy hôm nay)
    public static Optional<Depreciation> forAsset(Long originalCost, LocalDate startDate, Integer months,
                                                  boolean disposed, LocalDate disposalDate, LocalDate today) {
        if (disposed && disposalDate == null) {
            return Optional.empty();
        }
        LocalDate asOf = disposalDate != null && disposalDate.isBefore(today) ? disposalDate : today;
        return compute(originalCost, startDate, months, asOf);
    }

    // Lô: Tính trên tổng tiền của đơn vị chưa thanh lý - nhân trước, chia một lần
    public static Optional<Depreciation> forBatch(Long unitCost, int depreciableUnits, LocalDate startDate,
                                                  Integer months, LocalDate today) {
        return compute(depreciableCost(unitCost, depreciableUnits), startDate, months, today);
    }

    // Giá tr tính khấu hao của lô; tràn Long -> ArithmeticException
    public static Long depreciableCost(Long unitCost, int depreciableUnits) {
        return unitCost == null ? null : Math.multiplyExact(unitCost, (long) depreciableUnits);
    }

    private DepreciationCalculator() {}
}
