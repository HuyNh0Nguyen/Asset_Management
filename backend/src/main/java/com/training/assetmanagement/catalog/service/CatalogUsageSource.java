package com.training.assetmanagement.catalog.service;

import com.training.assetmanagement.catalog.domain.AttributeUsage;
import com.training.assetmanagement.catalog.domain.CatalogUsage;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;

// Cổng: catalog không đọc assets / assets_batches - miền asset hiện thựa.
// Map chỉ chứa id có tham chiếu; văng = CatalogUsage.EMPTY
public interface CatalogUsageSource {

    Map<UUID, CatalogUsage> usageByType(Collection<UUID> typeIds);

    Map<UUID, CatalogUsage> usageBySupplier(Collection<UUID> supplierIds);

    // sampleLimit = 0: Không lấy mẫu; countOptions: Đếm theo từng mã lựa chọn (chỉ SELECT)
    AttributeUsage attributeUsage(UUID typeId, String attributeCode, int sampleLimit, boolean countOptions);
}
