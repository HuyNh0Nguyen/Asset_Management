package com.training.assetmanagement.asset.web.mapper;

import com.training.assetmanagement.asset.domain.*;
import com.training.assetmanagement.asset.web.dto.response.*;
import com.training.assetmanagement.catalog.domain.AssetTypeRef;
import com.training.assetmanagement.catalog.domain.SupplierRef;

// finance đi qua FinanceResponseMapper: null -> null để DTO bỏ hẳn khóa
public final class AssetResponseMapper {

    public static AssetListItemResponse toListItem(AssetView view) {
        Asset asset = view.asset();
        return new AssetListItemResponse(asset.getId(), asset.getCode(), asset.getName(), asset.getSerialNumber(),
            toTypeRef(view.assetType()), toSupplierRef(view.supplier()), toUnitRef(view.managingUnit()),
            asset.getStatus(), FinanceResponseMapper.toResponse(view.finance()), asset.getWarrantyExpiryDate(), asset.getCreatedAt());
    }

    public static AssetDetailResponse toDetail(AssetView view) {
        Asset asset = view.asset();
        return new AssetDetailResponse(asset.getId(), asset.getCode(), asset.getName(), asset.getSerialNumber(),
            asset.getManufacturer(), toTypeRef(view.assetType()), toSupplierRef(view.supplier()),
            toUnitRef(view.managingUnit()), asset.getStatus(), FinanceResponseMapper.toResponse(view.finance()), asset.getWarrantyExpiryDate(), asset.getAttributes(),
            asset.getTechnicalNote(), asset.getCreatedAt(), asset.getUpdatedAt(), view.allowedActions());
    }

    // Dòng nhóm không mang finance - chỉ từng lô trong batches[]
    public static BatchGroupResponse toGroup(BatchGroupView view) {
        BatchGroup group = view.group();
        return new BatchGroupResponse(toTypeRef(view.assetType()), group.name(), group.batchCount(),
            group.quantity(), group.availableQuantity(), group.allocatedQuantity(), group.maintenanceQuantity(),
            group.recalledQuantity(), group.disposedQuantity(), group.latestCreatedAt(),
            view.batches().stream().map(AssetResponseMapper::toBatchListItem).toList());
    }

    public static BatchDetailResponse toBatchDetail(BatchView view) {
        AssetBatch batch = view.batch();
        return new BatchDetailResponse(batch.getId(), batch.getCode(), batch.getName(), toTypeRef(view.assetType()),
            toSupplierRef(view.supplier()), toUnitRef(view.managingUnit()), batch.getLocation(), batch.getQuantity(),
            batch.getAvailableQuantity(), batch.getAllocatedQuantity(), batch.getMaintenanceQuantity(),
            batch.getRecalledQuantity(), batch.getDisposedQuantity(), FinanceResponseMapper.toResponse(view.finance()), batch.getAttributes(), batch.getTechnicalNote(),
            toBatchRef(view.splitFromBatch()), batch.getCreatedAt(), batch.getUpdatedAt(), view.allowedActions());
    }

    private static BatchListItemResponse toBatchListItem(BatchView view) {
        AssetBatch batch = view.batch();
        return new BatchListItemResponse(batch.getId(), batch.getCode(), batch.getName(),
            toUnitRef(view.managingUnit()), toSupplierRef(view.supplier()), batch.getLocation(), batch.getQuantity(),
            batch.getAvailableQuantity(), batch.getAllocatedQuantity(), batch.getMaintenanceQuantity(),
            batch.getRecalledQuantity(), batch.getDisposedQuantity(), FinanceResponseMapper.toResponse(view.finance()), batch.getCreatedAt());
    }

    private static AssetTypeRefResponse toTypeRef(AssetTypeRef ref) {
        return new AssetTypeRefResponse(ref.id(), ref.code(), ref.name());
    }

    private static AssetSupplierRefResponse toSupplierRef(SupplierRef ref) {
        return new AssetSupplierRefResponse(ref.id(), ref.code(), ref.name(), ref.status());
    }

    private static AssetUnitRefResponse toUnitRef(AssetUnitRef ref) {
        return new AssetUnitRefResponse(ref.id(), ref.code(), ref.name());
    }

    private static BatchRefResponse toBatchRef(BatchRef ref) {
        return ref == null ? null : new BatchRefResponse(ref.id(), ref.code());
    }

    private AssetResponseMapper() {}
}
