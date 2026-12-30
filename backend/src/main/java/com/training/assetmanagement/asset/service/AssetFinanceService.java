package com.training.assetmanagement.asset.service;

import com.training.assetmanagement.asset.domain.AssetView;
import com.training.assetmanagement.asset.domain.BatchView;
import com.training.assetmanagement.asset.domain.FinanceInput;

import java.util.UUID;

// Tách khỏi AssetService / BatchService: Endpoint riêng, quyền riêng, quy tắc riêng
public interface AssetFinanceService {

    // PUT /api/assets/{id}/finance - thay trọn nhóm [TC], trả chi tiết
    AssetView updateAsset(UUID id, FinanceInput input);

    // PUT /api/batches/{id}/finance
    BatchView updateBatch(UUID id, FinanceInput input);
}
