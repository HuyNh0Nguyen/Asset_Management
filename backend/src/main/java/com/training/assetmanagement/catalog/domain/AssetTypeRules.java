package com.training.assetmanagement.catalog.domain;

import com.training.assetmanagement.shared.web.BusinessException;
import com.training.assetmanagement.shared.web.ErrorCode;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

// Quy tắc thuần của loại tài sản - allowedActions và lệnh chặn gọi CÙNG hàm check()
public final class AssetTypeRules {

    // usage chỉ được đọc ở CHANGE_TRACKING_MODE / DELETE
    public static Optional<ErrorCode> check(AssetTypeAction action, AssetType type, CatalogUsage usage, boolean canManage) {
        if (!canManage) {
            return Optional.of(ErrorCode.FORBIDDEN);
        }
        return switch (action) {
            case EDIT -> Optional.empty();
            case CHANGE_TRACKING_MODE -> usage.isEmpty()
                ? Optional.empty()
                : Optional.of(ErrorCode.ASSET_TYPE_TRACKING_MODE_LOCKED);
            case DEACTIVATE -> type.isActive() ? Optional.empty() : Optional.of(ErrorCode.CONFLICT);
            case REACTIVATE -> type.isActive() ? Optional.of(ErrorCode.CONFLICT) : Optional.empty();
            // Vẫn có thể bị RESTRICT chặn bởi dòng phiếu / điều kiện quy trình
            case DELETE -> usage.isEmpty() ? Optional.empty() : Optional.of(ErrorCode.ASSET_TYPE_IN_USE);
        };
    }

    public static void require(AssetTypeAction action, AssetType type, CatalogUsage usage, boolean canManage) {
        check(action, type, usage, canManage).ifPresent(code -> {
            throw new BusinessException(code);
        });
    }

    public static List<AssetTypeAction> allowedActions(AssetType type, CatalogUsage usage, boolean canManage) {
        if (!canManage) {
            return List.of();
        }
        return Arrays.stream(AssetTypeAction.values())
            .filter(action -> check(action, type, usage, true).isEmpty())
            .toList();
    }

    private AssetTypeRules() {}
}
