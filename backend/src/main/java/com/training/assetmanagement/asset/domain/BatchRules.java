package com.training.assetmanagement.asset.domain;

import com.training.assetmanagement.shared.web.BusinessException;
import com.training.assetmanagement.shared.web.ErrorCode;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

// Quy tắc thuần của lô - cùng khuôn AssetRules
public final class BatchRules {

    public static Optional<ErrorCode> check(BatchAction action, AssetFacts facts) {
        return switch (action) {
            case EDIT -> AssetRules.checkEdit(facts);
            case CHANGE_QUANTITY -> AssetRules.checkEdit(facts).or(() -> facts.hasMovementsBeyondBirth()
                ? Optional.of(ErrorCode.BATCH_QUANTITY_LOCKED)
                : Optional.empty());
            case DELETE -> AssetRules.checkDelete(facts);
            case EDIT_FINANCE -> AssetRules.checkFinanceEdit(facts);
        };
    }

    public static void require(BatchAction action, AssetFacts facts) {
        check(action, facts).ifPresent(code -> {
            throw new BusinessException(code);
        });
    }

    public static List<BatchAction> allowedActions(AssetFacts facts) {
        return Arrays.stream(BatchAction.values())
            .filter(action -> check(action, facts).isEmpty())
            .toList();
    }

    private BatchRules() {}
}
