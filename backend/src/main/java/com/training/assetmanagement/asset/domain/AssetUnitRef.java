package com.training.assetmanagement.asset.domain;

import com.training.assetmanagement.organization.domain.OrgTree;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

// Đơn vị quản lý rút gọn - lấy từ cây đã nạp, không truy vấn thêm
@Schema(name = "AssetUnitRef", description = "Reference to an asset management unit")
public record AssetUnitRef(UUID id, String code, String name) {

    public static AssetUnitRef of(OrgTree tree, UUID unitId) {
        return tree.find(unitId)
            .map(node -> new AssetUnitRef(node.id(), node.code(), node.name()))
            .orElse(new AssetUnitRef(unitId, null, null));
    }
}
