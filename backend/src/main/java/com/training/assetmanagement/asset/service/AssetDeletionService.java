package com.training.assetmanagement.asset.service;

import java.util.UUID;

public interface AssetDeletionService {

    // Xóa nhập nhầm - chỉ khi chưa có biến động / tham chiếu; mã không cấp lại
    void deleteAsset(UUID id);

    void deleteBatch(UUID id);
}
