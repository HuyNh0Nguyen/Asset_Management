package com.training.assetmanagement.asset.service;

import com.training.assetmanagement.asset.domain.BatchInput;
import com.training.assetmanagement.asset.domain.BatchView;

import java.util.UUID;

public interface BatchService {

    // Nhập lô - mua thêm cùng tên là lô mới
    BatchView create(UUID assetTypeId, UUID managingUnitId, BatchInput input);

    // Sửa kỹ thuật + số lượng (khi chưa có biến động ngoài T01)
    BatchView update(UUID id, BatchInput input);
}
