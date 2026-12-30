package com.training.assetmanagement.asset.domain;

import com.training.assetmanagement.audit.domain.AuditChanges;

import java.math.BigDecimal;
import java.util.*;

// Giá trị Audit của tài sản / lô
public final class AssetAuditSnapshots {

    // Nhập: Mọi trường không [TC]
    public static AuditChanges created(Asset asset) {
        return new AuditChanges()
            .putNew(AssetAuditField.ASSET_TYPE_ID, asset.getAssetTypeId())
            .putNew(AssetAuditField.NAME, asset.getName())
            .putNew(AssetAuditField.SERIAL_NUMBER, asset.getSerialNumber())
            .putNew(AssetAuditField.MANUFACTURER, asset.getManufacturer())
            .putNew(AssetAuditField.SUPPLIER_ID, asset.getSupplierId())
            .putNew(AssetAuditField.WARRANTY_EXPIRY_DATE, asset.getWarrantyExpiryDate())
            .putNew(AssetAuditField.MANAGING_UNIT_ID, asset.getManagingUnitId())
            .putNew(AssetAuditField.ATTRIBUTES, asset.getAttributes())
            .putNew(AssetAuditField.TECHNICAL_NOTE, asset.getTechnicalNote())
            .putNew(AssetAuditField.STATUS, asset.getStatus());
    }

    public static AuditChanges created(AssetBatch batch) {
        return new AuditChanges()
            .putNew(AssetAuditField.ASSET_TYPE_ID, batch.getAssetTypeId())
            .putNew(AssetAuditField.NAME, batch.getName())
            .putNew(AssetAuditField.QUANTITY, batch.getQuantity())
            .putNew(AssetAuditField.SUPPLIER_ID, batch.getSupplierId())
            .putNew(AssetAuditField.MANAGING_UNIT_ID, batch.getManagingUnitId())
            .putNew(AssetAuditField.LOCATION, batch.getLocation())
            .putNew(AssetAuditField.ATTRIBUTES, batch.getAttributes())
            .putNew(AssetAuditField.TECHNICAL_NOTE, batch.getTechnicalNote());
    }

    // Sửa kỹ thuật: Chỉ trường đổi
    public static AuditChanges revised(Asset asset, AssetInput input) {
        AuditChanges changes = new AuditChanges()
            .track(AssetAuditField.NAME, asset.getName(), input.name())
            .track(AssetAuditField.SERIAL_NUMBER, asset.getSerialNumber(), input.serialNumber())
            .track(AssetAuditField.MANUFACTURER, asset.getManufacturer(), input.manufacturer())
            .track(AssetAuditField.SUPPLIER_ID, asset.getSupplierId(), input.supplierId())
            .track(AssetAuditField.WARRANTY_EXPIRY_DATE, asset.getWarrantyExpiryDate(), input.warrantyExpiryDate())
            .track(AssetAuditField.TECHNICAL_NOTE, asset.getTechnicalNote(), input.technicalNote());
        trackAttributes(changes, asset.getAttributes(), input.attributes());
        return changes;
    }

    public static AuditChanges revised(AssetBatch batch, BatchInput input) {
        AuditChanges changes = new AuditChanges()
            .track(AssetAuditField.NAME, batch.getName(), input.name())
            .track(AssetAuditField.QUANTITY, batch.getQuantity(), input.quantity())
            .track(AssetAuditField.SUPPLIER_ID, batch.getSupplierId(), input.supplierId())
            .track(AssetAuditField.LOCATION, batch.getLocation(), input.location())
            .track(AssetAuditField.TECHNICAL_NOTE, batch.getTechnicalNote(), input.technicalNote());
        trackAttributes(changes, batch.getAttributes(), input.attributes());
        return changes;
    }

    // Xóa nhập nhầm: Bản chụp toàn dòng kể cả [TC] + ảnh
    public static AuditChanges deleted(Asset asset, List<UUID> imageFileIds) {
        return new AuditChanges()
            .putOld(AssetAuditField.CODE, asset.getCode())
            .putOld(AssetAuditField.ASSET_TYPE_ID, asset.getAssetTypeId())
            .putOld(AssetAuditField.NAME, asset.getName())
            .putOld(AssetAuditField.SERIAL_NUMBER, asset.getSerialNumber())
            .putOld(AssetAuditField.MANUFACTURER, asset.getManufacturer())
            .putOld(AssetAuditField.SUPPLIER_ID, asset.getSupplierId())
            .putOld(AssetAuditField.WARRANTY_EXPIRY_DATE, asset.getWarrantyExpiryDate())
            .putOld(AssetAuditField.MANAGING_UNIT_ID, asset.getManagingUnitId())
            .putOld(AssetAuditField.ATTRIBUTES, asset.getAttributes())
            .putOld(AssetAuditField.TECHNICAL_NOTE, asset.getTechnicalNote())
            .putOld(AssetAuditField.STATUS, asset.getStatus())
            .putOld(AssetAuditField.ORIGINAL_COST, asset.getOriginalCost())
            .putOld(AssetAuditField.DEPRECIATION_START_DATE, asset.getDepreciationStartDate())
            .putOld(AssetAuditField.DEPRECIATION_MONTHS, asset.getDepreciationMonths())
            .putOld(AssetAuditField.INVOICE_NUMBER, asset.getInvoiceNumber())
            .putOld(AssetAuditField.IMAGE_FILE_IDS, imageFileIds)
            .putOld(AssetAuditField.CREATED_BY, asset.getCreatedBy())
            .putOld(AssetAuditField.CREATED_AT, asset.getCreatedAt());
    }

    public static AuditChanges deleted(AssetBatch batch, List<UUID> imageFileIds) {
        return new AuditChanges()
            .putOld(AssetAuditField.CODE, batch.getCode())
            .putOld(AssetAuditField.ASSET_TYPE_ID, batch.getAssetTypeId())
            .putOld(AssetAuditField.NAME, batch.getName())
            .putOld(AssetAuditField.QUANTITY, batch.getQuantity())
            .putOld(AssetAuditField.AVAILABLE_QUANTITY, batch.getAvailableQuantity())
            .putOld(AssetAuditField.MAINTENANCE_QUANTITY, batch.getMaintenanceQuantity())
            .putOld(AssetAuditField.RECALLED_QUANTITY, batch.getRecalledQuantity())
            .putOld(AssetAuditField.DISPOSED_QUANTITY, batch.getDisposedQuantity())
            .putOld(AssetAuditField.SUPPLIER_ID, batch.getSupplierId())
            .putOld(AssetAuditField.MANAGING_UNIT_ID, batch.getManagingUnitId())
            .putOld(AssetAuditField.LOCATION, batch.getLocation())
            .putOld(AssetAuditField.ATTRIBUTES, batch.getAttributes())
            .putOld(AssetAuditField.TECHNICAL_NOTE, batch.getTechnicalNote())
            .putOld(AssetAuditField.SPLIT_FROM_BATCH_ID, batch.getSplitFromBatchId())
            .putOld(AssetAuditField.UNIT_COST, batch.getUnitCost())
            .putOld(AssetAuditField.DEPRECIATION_START_DATE, batch.getDepreciationStartDate())
            .putOld(AssetAuditField.DEPRECIATION_MONTHS, batch.getDepreciationMonths())
            .putOld(AssetAuditField.INVOICE_NUMBER, batch.getInvoiceNumber())
            .putOld(AssetAuditField.IMAGE_FILE_IDS, imageFileIds)
            .putOld(AssetAuditField.CREATED_BY, batch.getCreatedBy())
            .putOld(AssetAuditField.CREATED_AT, batch.getCreatedAt());
    }

    // TODO: Sửa tài chính: Chỉ trường đổi (cũ -> mới); khóa trùng FinanceField để AuditMasker (Phase 9) che được
    public static AuditChanges financeRevised(Asset asset, FinanceInput input) {
        return new AuditChanges()
            .track(AssetAuditField.ORIGINAL_COST, asset.getOriginalCost(), input.cost())
            .track(AssetAuditField.DEPRECIATION_START_DATE, asset.getDepreciationStartDate(), input.depreciationStartDate())
            .track(AssetAuditField.DEPRECIATION_MONTHS, asset.getDepreciationMonths(), input.depreciationMonths())
            .track(AssetAuditField.INVOICE_NUMBER, asset.getInvoiceNumber(), input.invoiceNumber());
    }

    public static AuditChanges financeRevised(AssetBatch batch, FinanceInput input) {
        return new AuditChanges()
            .track(AssetAuditField.UNIT_COST, batch.getUnitCost(), input.cost())
            .track(AssetAuditField.DEPRECIATION_START_DATE, batch.getDepreciationStartDate(), input.depreciationStartDate())
            .track(AssetAuditField.DEPRECIATION_MONTHS, batch.getDepreciationMonths(), input.depreciationMonths())
            .track(AssetAuditField.INVOICE_NUMBER, batch.getInvoiceNumber(), input.invoiceNumber());
    }

    // Chỉ các khóa đổi: Khóa bị bỏ có ở old, vắng ở new; khóa mới vắng ở old
    private static void trackAttributes(AuditChanges changes, Map<String, Object> before, Map<String, Object> after) {
        Map<String, Object> oldPart = new LinkedHashMap<>();
        Map<String, Object> newPart = new LinkedHashMap<>();
        Set<String> keys = new LinkedHashSet<>(before.keySet());
        keys.addAll(after.keySet());
        for (String key : keys) {
            if (sameValue(before.get(key), after.get(key))) {
                continue;
            }
            if (before.containsKey(key)) {
                oldPart.put(key, before.get(key));
            }
            if (after.containsKey(key)) {
                newPart.put(key, after.get(key));
            }
        }
        if (!oldPart.isEmpty() || !newPart.isEmpty()) {
            changes.track(AssetAuditField.ATTRIBUTES, oldPart, newPart);
        }
    }

    // 16 (Integer) và 16.0 (Double) là cùng giá trị
    private static boolean sameValue(Object before, Object after) {
        if (before instanceof Number left && after instanceof Number right) {
            return new BigDecimal(left.toString()).compareTo(new BigDecimal(right.toString())) == 0;
        }
        return Objects.equals(before, after);
    }

    private AssetAuditSnapshots() {}
}
