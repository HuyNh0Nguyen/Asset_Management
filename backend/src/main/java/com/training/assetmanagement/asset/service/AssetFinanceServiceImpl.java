package com.training.assetmanagement.asset.service;

import com.training.assetmanagement.access.domain.FinanceTarget;
import com.training.assetmanagement.access.domain.Permission;
import com.training.assetmanagement.access.service.ActorScope;
import com.training.assetmanagement.access.service.CurrentActor;
import com.training.assetmanagement.access.service.FinanceAccess;
import com.training.assetmanagement.access.service.ScopeQueryBuilder;
import com.training.assetmanagement.asset.domain.*;
import com.training.assetmanagement.asset.repository.AssetBatchRepository;
import com.training.assetmanagement.asset.repository.AssetRepository;
import com.training.assetmanagement.audit.domain.AuditAction;
import com.training.assetmanagement.audit.domain.AuditChanges;
import com.training.assetmanagement.shared.web.BusinessException;
import com.training.assetmanagement.shared.web.ErrorCode;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.UUID;

// Không đụng asset_movements - ghi nhận tài chính không là biến động
@Service
@RequiredArgsConstructor
public class AssetFinanceServiceImpl implements AssetFinanceService {

    private final AssetRepository assetRepository;
    private final AssetBatchRepository assetBatchRepository;
    private final ScopeQueryBuilder scopeQueryBuilder;
    private final AssetScopeBinding assetScopeBinding;
    private final BatchScopeBinding batchScopeBinding;
    private final FinanceAccess financeAccess;
    private final AssetAuditService assetAuditService;
    private final AssetQueryService assetQueryService;
    private final BatchQueryService batchQueryService;
    private final CurrentActor currentActor;
    private final Clock clock;

    // Một giao dịch; khóa dòng là câu đầu tiên. Đua với sửa kỹ thuật: Cùng FOR UPDATE nên tuần tự, không mất cập nhật
    @Override
    @Transactional
    public AssetView updateAsset(UUID id, FinanceInput input) {
        Asset asset = assetRepository.findByIdForUpdate(id).orElseThrow(AssetFinanceServiceImpl::notFound);
        // Nạp phạm vi SAU khóa: 404 ngoài phạm vi xem, 403 xem được mà không phủ ASSET_FINANCE_EDIT
        ActorScope scope = scopeQueryBuilder.forCurrentActor();
        scope.require(Permission.ASSET_VIEW, Permission.ASSET_FINANCE_EDIT, assetScopeBinding.target(asset));
        AssetRules.require(AssetAction.EDIT_FINANCE, AssetFacts.forFinanceCommand(asset.isReadOnly(),
            canFinanceEdit(scope, FinanceTarget.ASSET, asset.getManagingUnitId())));

        AuditChanges changes = AssetAuditSnapshots.financeRevised(asset, input);
        // Không gì đổi -> không ghi, không Audit
        if (!changes.isEmpty()) {
            asset.recordFinance(input);
            asset.markUpdated(currentActor.get().userId(), LocalDateTime.now(clock));
            assetRepository.saveAndFlush(asset);
            assetAuditService.log(AuditAction.UPDATE, AssetKind.ASSET, asset.getId(), asset.getCode(), changes);
        }
        // Đọc lại qua đường chi tiết: Finance đi cùng lọc trường của AssetViewAssembler
        return assetQueryService.get(id);
    }

    @Override
    @Transactional
    public BatchView updateBatch(UUID id, FinanceInput input) {
        AssetBatch batch = assetBatchRepository.findByIdForUpdate(id).orElseThrow(AssetFinanceServiceImpl::notFound);
        ActorScope scope = scopeQueryBuilder.forCurrentActor();
        scope.require(Permission.ASSET_VIEW, Permission.ASSET_FINANCE_EDIT, batchScopeBinding.target(batch));
        // Lô thanh lý hết -> chỉ đọc
        BatchRules.require(BatchAction.EDIT_FINANCE, AssetFacts.forFinanceCommand(batch.isReadOnly(),
            canFinanceEdit(scope, FinanceTarget.ASSET_BATCH, batch.getManagingUnitId())));

        AuditChanges changes = AssetAuditSnapshots.financeRevised(batch, input);
        if (!changes.isEmpty()) {
            batch.recordFinance(input);
            batch.markUpdated(currentActor.get().userId(), LocalDateTime.now(clock));
            assetBatchRepository.saveAndFlush(batch);
            assetAuditService.log(AuditAction.UPDATE, AssetKind.BATCH, batch.getId(), batch.getCode(), changes);
        }
        return batchQueryService.get(id);
    }

    // Có _EDIT mà thiếu _VIEW -> 403 (ghi mù một con số không được thấy là vô nghĩa)
    private boolean canFinanceEdit(ActorScope scope, FinanceTarget target, UUID managingUnitId) {
        return financeAccess.canView(scope, target, managingUnitId, false)
            && financeAccess.canEdit(scope, target, managingUnitId);
    }

    private static BusinessException notFound() {
        return new BusinessException(ErrorCode.RESOURCE_NOT_FOUND);
    }
}
