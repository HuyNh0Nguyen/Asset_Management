package com.training.assetmanagement.system.service;

import com.training.assetmanagement.system.domain.SequenceKey;

public interface CodeSequenceInitializer {

    // Tạo dòng dãy nếu chưa có - giao dịch riêng, commit ngay. Bean riêng vì gọi nội bộ không qua proxy
    void ensure(SequenceKey key);
}
