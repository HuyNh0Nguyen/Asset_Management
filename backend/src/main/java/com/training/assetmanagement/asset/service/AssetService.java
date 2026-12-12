package com.training.assetmanagement.asset.service;

import com.training.assetmanagement.asset.domain.AssetInput;
import com.training.assetmanagement.asset.domain.AssetView;

import java.util.UUID;

public interface AssetService {

    // Nhập tài sản cá biệt - một giao dịch
    AssetView create(UUID assetTypeId, UUID managingUnitId, AssetInput input);

    // Sửa kỹ thuật - không đổi loại, đơn vị quản lý, trạng thái
    AssetView update(UUID id, AssetInput input);
}
