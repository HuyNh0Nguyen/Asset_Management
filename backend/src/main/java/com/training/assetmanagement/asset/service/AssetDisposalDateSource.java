package com.training.assetmanagement.asset.service;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Map;
import java.util.UUID;

// Cổng vào disposal_lines ⨝ requests (bảng của miền request) - asset không đọc thẳng
public interface AssetDisposalDateSource {

    // Ngày thanh lý theo phiếu DISPOSAL đã COMPLETED; tài sản không có phiếu -> vắng khỏi map
    Map<UUID, LocalDate> disposalDates(Collection<UUID> assetIds);
}
