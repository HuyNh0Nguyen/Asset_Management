package com.training.assetmanagement.catalog.service;

import com.training.assetmanagement.catalog.domain.*;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;

// TODO: Cửa DUY NHẤT của miền khác vào asset_types, attribute_definitions, suppliers (phần 2, phần 5, bảo trì)
public interface CatalogLookupService {

    // MANDATORY: Khóa đọc dòng loại; INACTIVE / sai phương thức -> 422
    CatalogTypeSnapshot requireTypeForCreate(UUID typeId, TrackingMode trackingMode);

    // MANDATORY: Khóa đọc, không kiểm ACTIVE - tài sản của loại đã ngừng dùng vẫn sửa được
    CatalogTypeSnapshot loadTypeForEdit(UUID typeId);

    // Chỉ gọi khi chọn mới / đổi nhà cung cấp; không khóa
    Supplier requireSelectableSupplier(UUID supplierId);

    // Đọc thường, không khóa - sinh mẫu tệp nhập, bộ lọc danh sách tài sản
    List<AttributeSpec> definitionsOf(UUID typeId);

    // Đọc thường, một truy vấn cho cả trang danh sách
    Map<UUID, AssetTypeRef> typeRefs(Collection<UUID> typeIds);

    Map<UUID, SupplierRef> supplierRefs(Collection<UUID> supplierIds);
}
