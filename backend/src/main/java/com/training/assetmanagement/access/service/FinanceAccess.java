package com.training.assetmanagement.access.service;

import com.training.assetmanagement.access.domain.ActorContext;
import com.training.assetmanagement.access.domain.FinanceTarget;
import org.springframework.data.jpa.domain.Specification;

import java.util.UUID;

// Quy tắc tài chính ở MỘT chỗ - lọc trường theo dòng, allowedAction và lệnh ghi cùng gọi
public interface FinanceAccess {

    // MANAGING_UNIT so đơn vị quản lý; REQUESTER_UNIT + ngoại lệ quan hệ
    boolean canView(ActorScope scope, FinanceTarget target, UUID anchorUnitId, boolean relationGrant);

    boolean canEdit(ActorScope scope, FinanceTarget target, UUID anchorUnitId);

    // Chỉ đích ANY_SCOPE (loại tài sản) - không cần nạp cây đơn vị
    boolean canView(ActorContext actor, FinanceTarget target);

    boolean canEdit(ActorContext actor, FinanceTarget target);

    // Thu hẹp dòng khi sắp xếp / lọc theo [TC] - điều kiện nằm TRONG câu truy vấn
    <T> Specification<T> viewableSpec(ActorScope scope, ScopeBinding<T> binding);
}
