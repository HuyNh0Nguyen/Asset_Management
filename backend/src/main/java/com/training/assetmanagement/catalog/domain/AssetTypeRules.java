package com.training.assetmanagement.catalog.domain;

import com.training.assetmanagement.shared.web.BusinessException;
import com.training.assetmanagement.shared.web.ErrorCode;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

// Quy tắc thuần của loại tài sản - allowedActions và lệnh chặn gọi CÙNG hàm check()
public final class AssetTypeRules {

    // usage chỉ được đọc ở CHANGE_TRACKING_MODE / DELETE và chỉ khi canManage
    public static Optional<ErrorCode> check(AssetTypeAction action, AssetType type, CatalogUsage usage,
                                            AssetTypeCapabilities caps) {
        // Tài chính tách khỏi CATALOG_MANAGE; loại INACTIVE vẫn sửa được (tài sản cũ cần số tháng mặc định)
        if (action == AssetTypeAction.EDIT_FINANCE) {
            return caps.canEditFinance() ? Optional.empty() : Optional.of(ErrorCode.FORBIDDEN);
        }
        if (!caps.canManage()) {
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
            // Đã xử lý ở trên - switch phải phủ hết enum
            case EDIT_FINANCE -> Optional.empty();
        };
    }

    public static void require(AssetTypeAction action, AssetType type, CatalogUsage usage,
                               AssetTypeCapabilities caps) {
        check(action, type, usage, caps).ifPresent(code -> {
            throw new BusinessException(code);
        });
    }

    // Không còn trả rỗng sớm khi thiếu CATALOG_MANAGE: Kế toán vẫn có EDIT_FINANCE
    public static List<AssetTypeAction> allowedActions(AssetType type, CatalogUsage usage,
                                                       AssetTypeCapabilities caps) {
        return Arrays.stream(AssetTypeAction.values())
            .filter(action -> check(action, type, usage, caps).isEmpty())
            .toList();
    }

    private AssetTypeRules() {}
}
