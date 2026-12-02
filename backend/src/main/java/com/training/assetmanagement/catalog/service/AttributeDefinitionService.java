package com.training.assetmanagement.catalog.service;

import com.training.assetmanagement.catalog.domain.AttributeDefinitionDraft;
import com.training.assetmanagement.catalog.domain.AttributeDefinitionView;
import com.training.assetmanagement.catalog.domain.AttributeUsageView;

import java.util.List;
import java.util.UUID;

// Không có xóa - chỉ ngừng dòng
public interface AttributeDefinitionService {

    List<AttributeDefinitionView> list(UUID assetTypeId);

    AttributeDefinitionView create(UUID assetTypeId, String code, AttributeDefinitionDraft draft);

    AttributeDefinitionView update(UUID assetTypeId, UUID attributeId, AttributeDefinitionDraft draft);

    AttributeUsageView usage(UUID assetTypeId, UUID attributeId);

    void deactivate(UUID assetTypeId, UUID attributeId);

    void reactivate(UUID assetTypeId, UUID attributeId);
}
