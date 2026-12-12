package com.training.assetmanagement.asset.service;

import com.training.assetmanagement.access.domain.Permission;
import com.training.assetmanagement.access.service.ActorScope;
import com.training.assetmanagement.access.service.ScopeQueryBuilder;
import com.training.assetmanagement.asset.domain.*;
import com.training.assetmanagement.asset.repository.AssetBatchRepository;
import com.training.assetmanagement.asset.repository.AssetImageRepository;
import com.training.assetmanagement.asset.repository.AssetRepository;
import com.training.assetmanagement.audit.domain.AuditAction;
import com.training.assetmanagement.media.service.ImageFileService;
import com.training.assetmanagement.shared.web.BusinessException;
import com.training.assetmanagement.shared.web.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

// Thứ tự khóa: Dòng chủ (ghi) -> image_files (xóa) -> asset_movements (xóa T01) -> xóa dòng chủ.
// Chốt chặn thật là RESTRICT: Còn bất kỳ tham chiếu nào -> rollback trọn, đối tượng MinIO còn nguyên
@Service
@RequiredArgsConstructor
public class AssetDeletionServiceImpl implements AssetDeletionService {

    private static final Logger log = LoggerFactory.getLogger(AssetDeletionServiceImpl.class);

    private final AssetRepository assetRepository;
    private final AssetBatchRepository assetBatchRepository;
    private final AssetImageRepository assetImageRepository;
    private final ScopeQueryBuilder scopeQueryBuilder;
    private final AssetScopeBinding assetScopeBinding;
    private final BatchScopeBinding batchScopeBinding;
    private final AssetMovementLog assetMovementLog;
    private final ImageFileService imageFileService;
    private final AssetAuditService assetAuditService;

    @Override
    @Transactional
    public void deleteAsset(UUID id) {
        Asset asset = assetRepository.findByIdForUpdate(id).orElseThrow(AssetDeletionServiceImpl::notFound);
        ActorScope scope = scopeQueryBuilder.forCurrentActor();
        scope.require(Permission.ASSET_VIEW, Permission.ASSET_CREATE, assetScopeBinding.target(asset));
        // Chặn sớm - phiếu thanh lý đã hủy không sinh biến động nên RESTRICT mới
        AssetRules.require(AssetAction.DELETE, AssetFacts.forCommand(asset.isReadOnly(),
            assetMovementLog.hasMovementsBeyondBirth(AssetKind.ASSET, id)));
        List<UUID> imageFileIds = assetImageRepository.findImageFileIdsByAssetId(id);
        // Audit trước lệnh xóa, cùng giao dịch
        assetAuditService.log(AuditAction.DELETE, AssetKind.ASSET, id, asset.getCode(),
            AssetAuditSnapshots.deleted(asset, imageFileIds));
        // asset_images đi theo nhờ CASCADE; MinIO xóa SAU commit
        imageFileIds.forEach(imageFileService::delete);
        assetMovementLog.deleteBirth(AssetKind.ASSET, id);
        try {
            assetRepository.delete(asset);
            assetRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            log.info("Deletion of asset {} blocked by a reference: {}", asset.getCode(),
                ex.getMostSpecificCause().getMessage());
            throw new BusinessException(ErrorCode.ASSET_DELETION_BLOCKED);
        }
    }

    @Override
    @Transactional
    public void deleteBatch(UUID id) {
        AssetBatch batch = assetBatchRepository.findByIdForUpdate(id).orElseThrow(AssetDeletionServiceImpl::notFound);
        ActorScope scope = scopeQueryBuilder.forCurrentActor();
        scope.require(Permission.ASSET_VIEW, Permission.ASSET_CREATE, batchScopeBinding.target(batch));
        BatchRules.require(BatchAction.DELETE, AssetFacts.forCommand(batch.isReadOnly(),
            assetMovementLog.hasMovementsBeyondBirth(AssetKind.BATCH, id)));
        List<UUID> imageFileIds = assetImageRepository.findImageFileIdsByBatchId(id);
        assetAuditService.log(AuditAction.DELETE, AssetKind.BATCH, id, batch.getCode(),
            AssetAuditSnapshots.deleted(batch, imageFileIds));
        imageFileIds.forEach(imageFileService::delete);
        assetMovementLog.deleteBirth(AssetKind.BATCH, id);
        try {
            assetBatchRepository.delete(batch);
            assetBatchRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            log.info("Deletion of batch {} blocked by a reference: {}", batch.getCode(),
                ex.getMostSpecificCause().getMessage());
            throw new BusinessException(ErrorCode.ASSET_DELETION_BLOCKED);
        }
    }

    private static BusinessException notFound() {
        return new BusinessException(ErrorCode.RESOURCE_NOT_FOUND);
    }
}
