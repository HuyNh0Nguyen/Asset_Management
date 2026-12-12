package com.training.assetmanagement.asset.domain;

import io.swagger.v3.oas.annotations.media.Schema;

// Dữ kiện cho quy tắc tài sản / lô - lệnh chặn và allowedActions dựng từ cùng dữ kiện
@Schema(name = "AssetFacts", description = "Data for asset/batch rules - used to determine blocking and allowed actions")
public record AssetFacts(boolean readOnly, boolean hasMovementsBeyondBirth, boolean canTechEdit, boolean canCreate) {

    // Đường ghi: scope.require đã kiểm quyền phủ đơn vị
    public static AssetFacts forCommand(boolean readOnly, boolean hasMovementsBeyondBirth) {
        return new AssetFacts(readOnly, hasMovementsBeyondBirth, true, true);
    }
}
