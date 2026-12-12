package com.training.assetmanagement.asset.service;

import com.training.assetmanagement.asset.domain.AssetKind;

import java.time.LocalDateTime;
import java.util.UUID;

// Cổng vào asset_movements (bảng cu lifecycle) - asset khai, lifecycle hiện thực, không tiêm service của asset
public interface AssetMovementLog {

    // Dòng khai sinh T01 (NULL -> AVAILABLE) - cùng giao dịch nhập
    void recordBirth(AssetKind kind, UUID targetId, int quantity, UUID actorId, LocalDateTime now);

    // Có biến động ngoài T01 (kể cả lô con tách ra) - gọi SAU khóa dòng chủ
    boolean hasMovementsBeyondBirth(AssetKind kind, UUID targetId);

    // Xóa nhập nhầm: Chỉ xóa T01; dòng khác còn thì RESTRICT chặn xóa dòng chủ
    void deleteBirth(AssetKind kind, UUID targetId);

    // Sửa số lượng lô trước biến động đầu tiên cập nhật luôn T01
    void updateBirthQuantity(UUID batchId, int quantity);
}
