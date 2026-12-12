package com.training.assetmanagement.asset.service;

import com.training.assetmanagement.access.domain.Permission;
import com.training.assetmanagement.access.service.ActorScope;
import com.training.assetmanagement.access.service.CurrentActor;
import com.training.assetmanagement.access.service.ScopeQueryBuilder;
import com.training.assetmanagement.asset.domain.*;
import com.training.assetmanagement.asset.repository.AssetRepository;
import com.training.assetmanagement.audit.domain.AuditAction;
import com.training.assetmanagement.audit.domain.AuditChanges;
import com.training.assetmanagement.catalog.domain.AttributeValidator;
import com.training.assetmanagement.catalog.domain.CatalogTypeSnapshot;
import com.training.assetmanagement.catalog.domain.TrackingMode;
import com.training.assetmanagement.catalog.service.CatalogLookupService;
import com.training.assetmanagement.shared.persistence.ConstraintViolations;
import com.training.assetmanagement.shared.persistence.UuidV7;
import com.training.assetmanagement.shared.web.BusinessException;
import com.training.assetmanagement.shared.web.ErrorCode;
import com.training.assetmanagement.system.domain.IssuedCodes;
import com.training.assetmanagement.system.domain.SequenceKey;
import com.training.assetmanagement.system.service.CodeSequenceService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AssetServiceImpl implements AssetService {

    private final AssetRepository assetRepository;
    private final CatalogLookupService catalogLookupService;
    private final ManagingUnitService managingUnitService;
    private final ScopeQueryBuilder scopeQueryBuilder;
    private final AssetScopeBinding assetScopeBinding;
    private final CodeSequenceService codeSequenceService;
    private final AssetMovementLog assetMovementLog;
    private final AssetAuditService assetAuditService;
    private final AssetViewAssembler assembler;
    private final CurrentActor currentActor;
    private final Clock clock;

    // Thứ tự khóa: asset_types (đọc) -> org_units(đọc) -> code_sequences (ghi) -> chèn assets -> chèn T01,
    // Lỗi ở bất kỳ bước nào: Không tài sản, không T01, không Audit, bộ đếm không tăng
    @Override
    @Transactional
    public AssetView create(UUID assetTypeId, UUID managingUnitId, AssetInput input) {
        // Khóa đọc loại - câu đầu tiên; định nghĩa nạp sau khóa
        CatalogTypeSnapshot type = catalogLookupService.requireTypeForCreate(assetTypeId, TrackingMode.SERIAL);
        ActorScope scope = managingUnitService.requireForCreate(managingUnitId);
        catalogLookupService.requireSelectableSupplier(input.supplierId());
        AssetInput valid = input.withAttributes(AttributeWriteGuard.require(
            AttributeValidator.apply(type.attributes(), Map.of(), input.attributes())
        ));

        LocalDateTime now = LocalDateTime.now(clock);
        Year year = Year.from(now);
        // Sau mọi bước kiểm - giữ khóa ghi bộ đếm ngắn nhất
        int number = codeSequenceService.next(SequenceKey.asset(type.code(), year));
        UUID actorId = currentActor.get().userId();
        Asset asset = Asset.create(UuidV7.generate(clock), IssuedCodes.assetCode(type.code(), year, number),
            type.id(), managingUnitId, valid, actorId, now);
        save(asset);
        assetMovementLog.recordBirth(AssetKind.ASSET, asset.getId(), AssetFieldFormat.SINGLE_UNIT, actorId, now);
        assetAuditService.log(AuditAction.CREATE, AssetKind.ASSET, asset.getId(), asset.getCode(),
            AssetAuditSnapshots.created(asset));
        return assembler.assetDetail(asset, scope, false);
    }

    // Thứ tự khóa: assets (ghi) -> asset_types (đọc)
    @Override
    @Transactional
    public AssetView update(UUID id, AssetInput input) {
        // Khóa ghi tài sản - câu đầu tiên
        Asset asset = assetRepository.findByIdForUpdate(id).orElseThrow(AssetServiceImpl::notFound);
        // Không kiểm ACTIVE: Tài sản của loại đã ngừng dùng vẫn sửa được
        CatalogTypeSnapshot type = catalogLookupService.loadTypeForEdit(asset.getAssetTypeId());
        ActorScope scope = scopeQueryBuilder.forCurrentActor();
        scope.require(Permission.ASSET_VIEW, Permission.ASSET_TECH_EDIT, assetScopeBinding.target(asset));
        AssetRules.require(AssetAction.EDIT, AssetFacts.forCommand(asset.isReadOnly(), false));
        // Giữ nguyên nhà cung cấp đã ngừng dùng thì không kiểm
        if (!input.supplierId().equals(asset.getSupplierId())) {
            catalogLookupService.requireSelectableSupplier(input.supplierId());
        }
        // Trộn: Giữ khóa INACTIVE, bỏ khóa ACTIVE vắng, kiểm theo định nghĩa hiện hành
        AssetInput valid = input.withAttributes(AttributeWriteGuard.require(
            AttributeValidator.apply(type.attributes(), asset.getAttributes(), input.attributes())
        ));
        boolean moved = assetMovementLog.hasMovementsBeyondBirth(AssetKind.ASSET, id);

        AuditChanges changes = AssetAuditSnapshots.revised(asset, valid);
        // Không gì đổi -> không ghi, không Audit
        if (changes.isEmpty()) {
            return assembler.assetDetail(asset, scope, moved);
        }
        asset.revise(valid);
        asset.markUpdated(currentActor.get().userId(), LocalDateTime.now(clock));
        save(asset);
        assetAuditService.log(AuditAction.UPDATE, AssetKind.ASSET, asset.getId(), asset.getCode(), changes);
        return assembler.assetDetail(asset, scope, moved);
    }

    // Unique index là chốt thật (kể cả DISPOSED) - không kiểm trước bằng exists
    private void save(Asset asset) {
        try {
            assetRepository.saveAndFlush(asset);
        } catch (DataIntegrityViolationException ex) {
            if (ConstraintViolations.violates(ex, AssetConstraint.UK_ASSETS_TYPE_SERIAL.getConstraintName())) {
                throw new BusinessException(ErrorCode.ASSET_SERIAL_DUPLICATE);
            }
            throw ex;
        }
    }

    private static BusinessException notFound() {
        return new BusinessException(ErrorCode.RESOURCE_NOT_FOUND);
    }
}
