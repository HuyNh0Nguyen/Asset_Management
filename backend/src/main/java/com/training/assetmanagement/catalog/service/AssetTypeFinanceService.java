package com.training.assetmanagement.catalog.service;

import com.training.assetmanagement.catalog.domain.AssetTypeFinance;
import com.training.assetmanagement.catalog.domain.AssetTypeView;

import java.util.UUID;

public interface AssetTypeFinanceService {

    // PUT /api/asset-types/{id}/finance - thay trọn hai trường [TC], trả chi tiết loại
    AssetTypeView update(UUID id, AssetTypeFinance input);
}
