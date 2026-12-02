package com.training.assetmanagement.catalog.domain;

import com.training.assetmanagement.shared.web.BusinessException;
import com.training.assetmanagement.shared.web.ErrorCode;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

// Quy tắc thuần của nhà cung cấp - cùng khuôn AssetTypeRules
public final class SupplierRules {

    // usage chỉ được đọc ở DELETE
    public static Optional<ErrorCode> check(SupplierAction action, Supplier supplier, CatalogUsage usage, boolean canManage) {
        if (!canManage) {
            return Optional.of(ErrorCode.FORBIDDEN);
        }
        return switch (action) {
            case EDIT -> Optional.empty();
            case DEACTIVATE -> supplier.isActive() ? Optional.empty() : Optional.of(ErrorCode.CONFLICT);
            case REACTIVATE -> supplier.isActive() ? Optional.of(ErrorCode.CONFLICT) : Optional.empty();
            // Phiếu bảo trì chưa đếm được - RESTRICT là chốt chặn thật
            case DELETE -> usage.isEmpty() ? Optional.empty() : Optional.of(ErrorCode.SUPPLIER_IN_USE);
        };
    }

    public static void require(SupplierAction action, Supplier supplier, CatalogUsage usage, boolean canManage) {
        check(action, supplier, usage, canManage).ifPresent(code -> {
            throw new BusinessException(code);
        });
    }

    public static List<SupplierAction> allowedActions(Supplier supplier, CatalogUsage usage, boolean canManage) {
        if (!canManage) {
            return List.of();
        }
        return Arrays.stream(SupplierAction.values())
            .filter(action -> check(action, supplier, usage, true).isEmpty())
            .toList();
    }

    private SupplierRules() {}
}
