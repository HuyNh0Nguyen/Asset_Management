package com.training.assetmanagement.catalog.service;

import com.training.assetmanagement.catalog.domain.AssetTypeDraft;
import com.training.assetmanagement.catalog.domain.AssetTypeFinance;
import com.training.assetmanagement.catalog.domain.AssetTypeView;
import com.training.assetmanagement.catalog.domain.CatalogStatus;

import java.util.List;
import java.util.UUID;

public interface AssetTypeService {

    // status = null; mọi loại (bộ lọc tra cứu cần cả INACTIVE)
    List<AssetTypeView> list(CatalogStatus status);

    AssetTypeView get(UUID id);

    AssetTypeView create(String code, AssetTypeDraft draft);

    AssetTypeView update(UUID id, AssetTypeDraft draft);

    // PUT /api/asset-types/{id}/finance - thay trọn hai trường [TC]; không cần CATALOG_MANAGE
    AssetTypeView updateFinance(UUID id, AssetTypeFinance input);

    void deactivate(UUID id);

    void reactivate(UUID id);

    void delete(UUID id);
}
