package com.training.assetmanagement.asset.service;

import com.training.assetmanagement.access.domain.Permission;
import com.training.assetmanagement.access.service.ActorScope;
import com.training.assetmanagement.access.service.CurrentActor;
import com.training.assetmanagement.access.service.ScopeQueryBuilder;
import com.training.assetmanagement.asset.domain.*;
import com.training.assetmanagement.asset.repository.AssetBatchRepository;
import com.training.assetmanagement.audit.domain.AuditAction;
import com.training.assetmanagement.audit.domain.AuditChanges;
import com.training.assetmanagement.catalog.domain.AttributeValidator;
import com.training.assetmanagement.catalog.domain.CatalogTypeSnapshot;
import com.training.assetmanagement.catalog.domain.TrackingMode;
import com.training.assetmanagement.catalog.service.CatalogLookupService;
import com.training.assetmanagement.shared.persistence.UuidV7;
import com.training.assetmanagement.shared.web.BusinessException;
import com.training.assetmanagement.shared.web.ErrorCode;
import com.training.assetmanagement.system.domain.IssuedCodes;
import com.training.assetmanagement.system.domain.SequenceKey;
import com.training.assetmanagement.system.service.CodeSequenceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BatchServiceImpl implements BatchService {

    private final AssetBatchRepository assetBatchRepository;
    private final CatalogLookupService catalogLookupService;
    private final ManagingUnitService managingUnitService;
    private final ScopeQueryBuilder scopeQueryBuilder;
    private final BatchScopeBinding batchScopeBinding;
    private final CodeSequenceService codeSequenceService;
    private final AssetMovementLog assetMovementLog;
    private final AssetAuditService assetAuditService;
    private final AssetViewAssembler assembler;
    private final CurrentActor currentActor;
    private final Clock clock;

    @Override
    @Transactional
    public BatchView create(UUID assetTypeId, UUID managingUnitId, BatchInput input) {
        CatalogTypeSnapshot type = catalogLookupService.requireTypeForCreate(assetTypeId, TrackingMode.QUANTITY);
        ActorScope scope = managingUnitService.requireForCreate(managingUnitId);
        catalogLookupService.requireSelectableSupplier(input.supplierId());
        BatchInput valid = input.withAttributes(AttributeWriteGuard.require(
            AttributeValidator.apply(type.attributes(), Map.of(), input.attributes())
        ));

        LocalDateTime now = LocalDateTime.now(clock);
        Year year = Year.from(now);
        int number = codeSequenceService.next(SequenceKey.batch(type.code(), year));
        UUID actorId = currentActor.get().userId();
        AssetBatch batch = AssetBatch.create(UuidV7.generate(clock), IssuedCodes.batchCode(type.code(), year, number),
            type.id(), managingUnitId, valid, actorId, now);
        assetBatchRepository.saveAndFlush(batch);
        assetMovementLog.recordBirth(AssetKind.BATCH, batch.getId(), batch.getQuantity(), actorId, now);
        assetAuditService.log(AuditAction.CREATE, AssetKind.BATCH, batch.getId(), batch.getCode(),
            AssetAuditSnapshots.created(batch));
        return assembler.batchDetail(batch, scope, false);
    }

    // Thứ tự khóa: asset_batches (ghi) -> asset_types (đọc) -> asset_movements T01 (ghi, khi đổi số lượng)
    @Override
    @Transactional
    public BatchView update(UUID id, BatchInput input) {
        AssetBatch batch = assetBatchRepository.findByIdForUpdate(id).orElseThrow(BatchServiceImpl::notFound);
        CatalogTypeSnapshot type = catalogLookupService.loadTypeForEdit(batch.getAssetTypeId());
        ActorScope scope = scopeQueryBuilder.forCurrentActor();
        scope.require(Permission.ASSET_VIEW, Permission.ASSET_TECH_EDIT, batchScopeBinding.target(batch));
        // Đọc SAU khóa: Mọi thao tác vòng đời khóa dòng lô trước khi ghi biến động
        boolean moved = assetMovementLog.hasMovementsBeyondBirth(AssetKind.BATCH, id);
        AssetFacts facts = AssetFacts.forCommand(batch.isReadOnly(), moved);
        BatchRules.require(BatchAction.EDIT, facts);
        boolean quantityChanged = input.quantity() != batch.getQuantity();
        if (quantityChanged) {
            BatchRules.require(BatchAction.CHANGE_QUANTITY, facts);
        }
        if (!input.supplierId().equals(batch.getSupplierId())) {
            catalogLookupService.requireSelectableSupplier(input.supplierId());
        }
        BatchInput valid = input.withAttributes(AttributeWriteGuard.require(
            AttributeValidator.apply(type.attributes(), batch.getAttributes(), input.attributes())
        ));

        AuditChanges changes = AssetAuditSnapshots.revised(batch, valid);
        if (changes.isEmpty()) {
            return assembler.batchDetail(batch, scope, moved);
        }
        batch.revise(valid);
        if (quantityChanged) {
            batch.changeQuantity(valid.quantity());
        }
        batch.markUpdated(currentActor.get().userId(), LocalDateTime.now(clock));
        assetBatchRepository.saveAndFlush(batch);
        // T01 là "lần nhập" - giữ một nguồn sự thật với số lượng lô
        if (quantityChanged) {
            assetMovementLog.updateBirthQuantity(batch.getId(), valid.quantity());
        }
        assetAuditService.log(AuditAction.UPDATE, AssetKind.BATCH, batch.getId(), batch.getCode(), changes);
        return assembler.batchDetail(batch, scope, moved);
    }

    private static BusinessException notFound() {
        return new BusinessException(ErrorCode.RESOURCE_NOT_FOUND);
    }
}
