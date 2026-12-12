package com.training.assetmanagement.system.service;

import com.training.assetmanagement.system.domain.SequenceKey;

public interface CodeSequenceService {

    // Số kế tiếp của dãy - luôn chạy trong giao dịch nhập: Rollback thì bộ đếm lùi theo, dãy không lỗ.
    // Không có hàm trả số: Mã đã cấp không bao giờ cấp lại
    int next(SequenceKey key);
}
