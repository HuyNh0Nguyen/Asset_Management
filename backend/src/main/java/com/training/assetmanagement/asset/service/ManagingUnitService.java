package com.training.assetmanagement.asset.service;

import com.training.assetmanagement.access.service.ActorScope;

import java.util.List;
import java.util.UUID;

public interface ManagingUnitService {

    // Lệnh nhập: Khóa đọc đơn vị rồi kiểm ASSET_CREATE - trả phạm vi lấy SAU khóa cuối
    ActorScope requireForCreate(UUID unitId);

    // Đơn vị ACTIVE, BRANCH / DEPARTMENT, trong phạm vi ASSET_CREATE - FE không tự suy
    List<UUID> options();
}
