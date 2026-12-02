package com.training.assetmanagement.catalog.service;

import com.training.assetmanagement.catalog.domain.AttributeDefinitionChange;

import java.util.UUID;

// Quét JSON trước khi đổi kiểu / bỏ lựa chọn. Gọi SAU khóa ghi dòng loại
public interface AttributeEvolutionGuard {

    void check(UUID assetTypeId, String attributeCode, AttributeDefinitionChange change);
}
