package com.training.assetmanagement.catalog.service;

import com.training.assetmanagement.access.domain.Permission;
import com.training.assetmanagement.access.service.CurrentActor;
import com.training.assetmanagement.audit.domain.AuditAction;
import com.training.assetmanagement.audit.domain.AuditChanges;
import com.training.assetmanagement.catalog.domain.*;
import com.training.assetmanagement.catalog.repository.AssetTypeRepository;
import com.training.assetmanagement.catalog.repository.AttributeCountRow;
import com.training.assetmanagement.catalog.repository.AttributeDefinitionRepository;
import com.training.assetmanagement.shared.persistence.ConstraintViolations;
import com.training.assetmanagement.shared.persistence.UuidV7;
import com.training.assetmanagement.shared.web.BusinessException;
import com.training.assetmanagement.shared.web.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AssetTypeServiceImpl implements AssetTypeService {

    private final AssetTypeRepository assetTypeRepository;
    private final AttributeDefinitionRepository attributeDefinitionRepository;
    private final CatalogUsageSource catalogUsageSource;
    private final CatalogAuditService catalogAuditService;
    private final CurrentActor currentActor;
    private final Clock clock;

    // Ba truy vấn cố định: Loại, đếm thuộc tính ACTIVE, usage (chỉ khi có CATALOG_MANAGE)
    @Override
    @Transactional(readOnly = true)
    public List<AssetTypeView> list(CatalogStatus status) {
        List<AssetType> types = status == null
            ? assetTypeRepository.findAllByOrderByNameAsc()
            : assetTypeRepository.findByStatusOrderByNameAsc(status);
        Map<UUID, Long> activeCounts = attributeDefinitionRepository
            .countByStatusGroupByAssetType(CatalogStatus.ACTIVE).stream()
            .collect(Collectors.toMap(AttributeCountRow::assetTypeId, AttributeCountRow::total));
        boolean canManage = canManage();
        Map<UUID, CatalogUsage> usages = canManage
            ? catalogUsageSource.usageByType(types.stream().map(AssetType::getId).toList())
            : Map.of();
        return types.stream()
            .map(type -> toView(type, activeCounts.getOrDefault(type.getId(), 0L),
                usages.getOrDefault(type.getId(), CatalogUsage.EMPTY), canManage))
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AssetTypeView get(UUID id) {
        AssetType type = assetTypeRepository.findById(id).orElseThrow(AssetTypeServiceImpl::notFound);
        return detailView(type, canManage());
    }

    // Không cần khóa: Loại mới chưa có tài sản; trùng mã do unique index chặn
    @Override
    @Transactional
    public AssetTypeView create(String code, AssetTypeDraft draft) {
        AssetType type = AssetType.create(UuidV7.generate(clock), code, draft, currentActor.get().userId(),
            LocalDateTime.now(clock));
        saveNew(type);
        catalogAuditService.logAssetType(AuditAction.CREATE, type, new AuditChanges()
            .putNew(CatalogAuditField.CODE, type.getCode())
            .putNew(CatalogAuditField.NAME, type.getName())
            .putNew(CatalogAuditField.DESCRIPTION, type.getDescription())
            .putNew(CatalogAuditField.TRACKING_MODE, type.getTrackingMode())
            .putNew(CatalogAuditField.STATUS, type.getStatus()));
        return toView(type, 0, CatalogUsage.EMPTY, true);
    }

    // Khóa ghi dòng loại là câu đầu tiên: Đường nhập tài sản khóa đọc cùng dòng
    @Override
    @Transactional
    public AssetTypeView update(UUID id, AssetTypeDraft draft) {
        AssetType type = lockType(id);
        if (type.getTrackingMode() != draft.trackingMode()) {
            // Đếm SAU khóa
            AssetTypeRules.require(AssetTypeAction.CHANGE_TRACKING_MODE, type, usageOf(id), true);
        }
        AuditChanges changes = new AuditChanges()
            .track(CatalogAuditField.NAME, type.getName(), draft.name())
            .track(CatalogAuditField.DESCRIPTION, type.getDescription(), draft.description())
            .track(CatalogAuditField.TRACKING_MODE, type.getTrackingMode(), draft.trackingMode());
        // Không gì đổi -> không ghi, không Audit
        if (!changes.isEmpty()) {
            type.update(draft);
            type.markUpdated(currentActor.get().userId(), LocalDateTime.now(clock));
            assetTypeRepository.flush();
            catalogAuditService.logAssetType(AuditAction.UPDATE, type, changes);
        }
        return detailView(type, true);
    }

    @Override
    @Transactional
    public void deactivate(UUID id) {
        changeStatus(id, AssetTypeAction.DEACTIVATE, CatalogStatus.ACTIVE, CatalogStatus.INACTIVE, AuditAction.DEACTIVATE);
    }

    @Override
    @Transactional
    public void reactivate(UUID id) {
        changeStatus(id, AssetTypeAction.REACTIVATE, CatalogStatus.INACTIVE, CatalogStatus.ACTIVE, AuditAction.REACTIVATE);
    }

    // RESTRICT là chốt chặn thật cho dòng phiếu / điều kiện quy trình chưa đếm được
    @Override
    @Transactional
    public void delete(UUID id) {
        AssetType type = lockType(id);
        AssetTypeRules.require(AssetTypeAction.DELETE, type, usageOf(id), true);
        // Bản chụp trước lệnh xóa, kèm mã thuộc tính đi theo CASCADE
        catalogAuditService.logAssetType(AuditAction.DELETE, type, new AuditChanges()
            .putOld(CatalogAuditField.CODE, type.getCode())
            .putOld(CatalogAuditField.NAME, type.getName())
            .putOld(CatalogAuditField.DESCRIPTION, type.getDescription())
            .putOld(CatalogAuditField.TRACKING_MODE, type.getTrackingMode())
            .putOld(CatalogAuditField.STATUS, type.getStatus())
            .putOld(CatalogAuditField.ATTRIBUTE_CODES, attributeDefinitionRepository.findCodesByAssetTypeId(id)));
        try {
            assetTypeRepository.delete(type);
            assetTypeRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new BusinessException(ErrorCode.ASSET_TYPE_IN_USE, "Asset type " + type.getCode() + " is still referenced");
        }
    }

    private void changeStatus(UUID id, AssetTypeAction action, CatalogStatus from, CatalogStatus to,
                              AuditAction auditAction) {
        AssetType type = lockType(id);
        // Ngừng dùng / kích hoạt không phụ thuộc số tài sản
        AssetTypeRules.require(action, type, CatalogUsage.EMPTY, true);
        if (assetTypeRepository.updateStatus(id, from, to, currentActor.get().userId(), LocalDateTime.now(clock)) == 0) {
            throw new BusinessException(ErrorCode.CONFLICT);
        }
        catalogAuditService.logAssetType(auditAction, type, new AuditChanges().track(CatalogAuditField.STATUS, from, to));
    }

    private AssetType lockType(UUID id) {
        return assetTypeRepository.findByIdForUpdate(id).orElseThrow(AssetTypeServiceImpl::notFound);
    }

    private CatalogUsage usageOf(UUID id) {
        return catalogUsageSource.usageByType(List.of(id)).getOrDefault(id, CatalogUsage.EMPTY);
    }

    private AssetTypeView detailView(AssetType type, boolean canManage) {
        long activeCount = attributeDefinitionRepository.countByAssetTypeIdAndStatus(type.getId(), CatalogStatus.ACTIVE);
        return toView(type, activeCount, canManage ? usageOf(type.getId()) : CatalogUsage.EMPTY, canManage);
    }

    // Thiếu CATALOG_MANAGE: Không usage, không thao tác
    private static AssetTypeView toView(AssetType type, long activeCount, CatalogUsage usage, boolean canManage) {
        return new AssetTypeView(type, activeCount, canManage ? usage : null,
            AssetTypeRules.allowedActions(type, usage, canManage));
    }

    private boolean canManage() {
        return currentActor.get().hasPermission(Permission.CATALOG_MANAGE);
    }

    private void saveNew(AssetType type) {
        try {
            assetTypeRepository.saveAndFlush(type);
        } catch (DataIntegrityViolationException ex) {
            if (ConstraintViolations.violates(ex, CatalogConstraint.UK_ASSET_TYPES_CODE.getConstraintName())) {
                throw new BusinessException(ErrorCode.ASSET_TYPE_CODE_DUPLICATE);
            }
            throw ex;
        }
    }

    private static BusinessException notFound() {
        return new BusinessException(ErrorCode.RESOURCE_NOT_FOUND);
    }
}
