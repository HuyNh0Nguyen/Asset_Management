package com.training.assetmanagement.asset.domain;

import io.swagger.v3.oas.annotations.media.Schema;

// Dữ kiện cho quy tắc tài sản / lô - lệnh chặn và allowedActions dựng từ cùng dữ kiện
@Schema(name = "AssetFacts", description = "Data for asset/batch rules - used to determine blocking and allowed actions")
public record AssetFacts(
    boolean readOnly,
    boolean hasMovementsBeyondBirth,
    boolean canTechEdit,
    boolean canCreate,
    boolean canFinanceEdit
) {

    // Đường ghi kỹ thuật / xóa: scope.require đã kiểm quyền phủ đơn vị; canFinanceEdit không được đọc
    public static AssetFacts forCommand(boolean readOnly, boolean hasMovementsBeyondBirth) {
        return new AssetFacts(readOnly, hasMovementsBeyondBirth, true, true, true);
    }

    // PUT .../finance: Phạm vi đã kiểm bằng scope.require, còn chỉ đọc + đủ VIEW ∧ EDIT tài chính
    public static AssetFacts forFinanceCommand(boolean readOnly, boolean canFinanceEdit) {
        return new AssetFacts(readOnly, false, false, false, canFinanceEdit);
    }
}
