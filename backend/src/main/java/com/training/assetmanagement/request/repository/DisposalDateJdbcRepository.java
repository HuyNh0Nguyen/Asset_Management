package com.training.assetmanagement.request.repository;

import com.training.assetmanagement.request.domain.RequestStatus;
import com.training.assetmanagement.request.domain.RequestType;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

// TODO: JDBC vì entity Request / DisposalLine tới phase 6-7 mới có; cổng giữ nguyên khi đổi sang JPA.
// Chạy chung giao dịch đang mở; bảng rỗng tới phase 7
@Repository
@RequiredArgsConstructor
public class DisposalDateJdbcRepository {

    // Chỉ phiếu thanh lý đã THỰC HIỆN xong - phiếu APPROVED chưa có ngày thanh lý thật
    private static final String DISPOSAL_DATES = """
        SELECT dl.asset_id, r.disposal_date
                FROM disposal_lines dl
                JOIN requests r ON r.id = dl.request_id
                WHERE r.request_type = :requestType
                  AND r.status = :status
                  AND r.disposal_date IS NOT NULL
                  AND dl.asset_id IN (:assetIds)
        """;

    private final JdbcClient jdbcClient;

    public Map<UUID, LocalDate> findDisposalDates(Collection<UUID> assetIds) {
        if (assetIds.isEmpty()) {
            return Map.of();
        }
        Map<UUID, LocalDate> dates = new HashMap<>();
        jdbcClient.sql(DISPOSAL_DATES)
            .param("requestType", RequestType.DISPOSAL.name())
            .param("status", RequestStatus.COMPLETED.name())
            .param("assetIds", assetIds.stream().map(UUID::toString).toList())
            .query((rs, rowNum) -> Map.entry(UUID.fromString(rs.getString("asset_id")),
                rs.getObject("disposal_date", LocalDate.class)))
            .list()
            // Một tài sản chỉ thanh lý một lần; phòng hờ dữ liệu SQL tay -> lấy ngày sớm nhất
            .forEach(entry -> dates.merge(entry.getKey(), entry.getValue(),
                (first, second) -> first.isBefore(second) ? first : second));
        return dates;
    }
}
