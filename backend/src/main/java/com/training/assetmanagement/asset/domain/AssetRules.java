package com.training.assetmanagement.asset.domain;

import com.training.assetmanagement.shared.web.BusinessException;
import com.training.assetmanagement.shared.web.ErrorCode;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

// Quy tắc thuần của tài sản cá biệt - allowedActions và lệnh chặn gọi CÙNG hàm check()
public final class AssetRules {

    public static Optional<ErrorCode> check(AssetAction action, AssetFacts facts) {
        return switch (action) {
            case EDIT -> checkEdit(facts);
            case DELETE -> checkDelete(facts);
            case EDIT_FINANCE -> checkFinanceEdit(facts);
        };
    }

    public static void require(AssetAction action, AssetFacts facts) {
        check(action, facts).ifPresent(code -> {
            throw new BusinessException(code);
        });
    }

    public static List<AssetAction> allowedActions(AssetFacts facts) {
        return Arrays.stream(AssetAction.values())
            .filter(action -> check(action, facts).isEmpty())
            .toList();
    }

    // Dùng chung với BatchRules
    static Optional<ErrorCode> checkEdit(AssetFacts facts) {
        if (!facts.canTechEdit()) {
            return Optional.of(ErrorCode.FORBIDDEN);
        }
        return facts.readOnly() ? Optional.of(ErrorCode.ASSET_READ_ONLY) : Optional.empty();
    }

    // Chặn sớm; chốt chặn thật là RESTRICT khi xóa dòng
    static Optional<ErrorCode> checkDelete(AssetFacts facts) {
        if (!facts.canCreate()) {
            return Optional.of(ErrorCode.FORBIDDEN);
        }
        return facts.hasMovementsBeyondBirth() ? Optional.of(ErrorCode.ASSET_DELETION_BLOCKED) : Optional.empty();
    }

    // Thiếu VIEW hoặc EDIT tài chính -> 403; DISPOSED / lô thanh lý hết -> 422
    static Optional<ErrorCode> checkFinanceEdit(AssetFacts facts) {
        if (!facts.canFinanceEdit()) {
            return Optional.of(ErrorCode.FORBIDDEN);
        }
        return facts.readOnly() ? Optional.of(ErrorCode.ASSET_READ_ONLY) : Optional.empty();
    }

    private AssetRules() {}
}
