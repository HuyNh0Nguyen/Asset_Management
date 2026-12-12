package com.training.assetmanagement.asset.service;

import com.training.assetmanagement.access.domain.Permission;
import com.training.assetmanagement.access.service.ActorScope;
import com.training.assetmanagement.access.service.ScopeQueryBuilder;
import com.training.assetmanagement.asset.domain.AssetFieldFormat;
import com.training.assetmanagement.organization.domain.OrgNode;
import com.training.assetmanagement.organization.domain.OrgTreeEntry;
import com.training.assetmanagement.organization.domain.OrgUnitStatus;
import com.training.assetmanagement.organization.service.OrganizationLookupService;
import com.training.assetmanagement.shared.web.BusinessException;
import com.training.assetmanagement.shared.web.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ManagingUnitServiceImpl implements ManagingUnitService {

    private final OrganizationLookupService organizationLookupService;
    private final ScopeQueryBuilder scopeQueryBuilder;

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public ActorScope requireForCreate(UUID unitId) {
        // 404 / ORG_UNIT_INACTIVE / ORG_UNIT_TYPE_NOT_ALLOWED
        organizationLookupService.requireActiveUnit(unitId, AssetFieldFormat.MANAGING_UNIT_TYPES);
        ActorScope scope = scopeQueryBuilder.forCurrentActor();
        // Đơn vị là dữ liệu ai cũng thấy -> 403 có mã riêng, không 404
        if (!canCreateIn(scope, unitId)) {
            throw new BusinessException(ErrorCode.ORG_UNIT_OUT_OF_SCOPE);
        }
        return scope;
    }

    // Duyệt trên cây đã nạp - không truy vấn thêm; lệnh nhập vẫn kiểm lại dưới khóa
    @Override
    @Transactional(readOnly = true)
    public List<UUID> options() {
        ActorScope scope = scopeQueryBuilder.forCurrentActor();
        return scope.getTree().preOrder().stream()
            .map(OrgTreeEntry::node)
            .filter(node -> node.status() == OrgUnitStatus.ACTIVE)
            .filter(node -> AssetFieldFormat.MANAGING_UNIT_TYPES.contains(node.unitType()))
            .map(OrgNode::id)
            .filter(unitId -> canCreateIn(scope, unitId))
            .toList();
    }

    // Một hàm cho cả lệnh nhập lẫn danh sách chọn
    private static boolean canCreateIn(ActorScope scope, UUID unitId) {
        return scope.covers(Permission.ASSET_CREATE, unitId);
    }
}
