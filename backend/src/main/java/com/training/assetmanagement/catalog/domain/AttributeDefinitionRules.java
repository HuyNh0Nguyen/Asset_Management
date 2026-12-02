package com.training.assetmanagement.catalog.domain;

import com.training.assetmanagement.shared.web.BusinessException;
import com.training.assetmanagement.shared.web.ErrorCode;

import java.util.*;

// Quy tắc thuần của định nghĩa thuộc tính.
// dataTypeChangeable / optionRemovable dùng chung cho endpoint usage và lệnh PUT
public final class AttributeDefinitionRules {

    // Không tính "đổi kiểu được không" ở đây - mỗi dòng sẽ là một lần quét JSON; xem endpoint usage
    public static Optional<ErrorCode> check(AttributeDefinitionAction action, AttributeDefinition definition,
                                            boolean canManage) {
        if (!canManage) {
            return Optional.of(ErrorCode.FORBIDDEN);
        }
        return switch (action) {
            case EDIT -> Optional.empty();
            case DEACTIVATE -> definition.isActive() ? Optional.empty() : Optional.of(ErrorCode.CONFLICT);
            case REACTIVATE -> definition.isActive() ? Optional.of(ErrorCode.CONFLICT) : Optional.empty();
        };
    }

    public static void require(AttributeDefinitionAction action, AttributeDefinition definition, boolean canManage) {
        check(action, definition, canManage).ifPresent(code -> {
            throw new BusinessException(code);
        });
    }

    public static List<AttributeDefinitionAction> allowedActions(AttributeDefinition definition, boolean canManage) {
        if (!canManage) {
            return List.of();
        }
        return Arrays.stream(AttributeDefinitionAction.values())
            .filter(action -> check(action, definition, true).isEmpty())
            .toList();
    }

    // Mã là danh tính của lựa chọn: Mã cũ vắng trong mảng mới = bỏ. Chỉ tính khi cả hai là SELECT
    public static AttributeDefinitionChange diff(AttributeDefinition current, AttributeDefinitionDraft next) {
        boolean dataTypeChanged = current.getDataType() != next.dataType();
        if (dataTypeChanged || next.dataType() != AttributeDataType.SELECT) {
            return new AttributeDefinitionChange(dataTypeChanged, Set.of());
        }
        Set<String> removed = new LinkedHashSet<>(current.optionCodes());
        removed.removeAll(next.optionCodes());
        return new AttributeDefinitionChange(false, Set.copyOf(removed));
    }

    public static boolean dataTypeChangeable(AttributeUsage usage) {
        return usage.valueCount() == 0;
    }

    public static boolean optionRemovable(AttributeUsage usage, String optionCode) {
        return usage.countOf(optionCode) == 0;
    }

    public static Optional<ErrorCode> checkEvolution(AttributeDefinitionChange change, AttributeUsage usage) {
        if (change.dataTypeChanged() && !dataTypeChangeable(usage)) {
            return Optional.of(ErrorCode.ATTRIBUTE_TYPE_CHANGE_BLOCKED);
        }
        boolean optionInUse = change.removedOptionCodes().stream().anyMatch(code -> !optionRemovable(usage, code));
        return optionInUse ? Optional.of(ErrorCode.ATTRIBUTE_OPTION_IN_USE) : Optional.empty();
    }

    private AttributeDefinitionRules() {}
}
