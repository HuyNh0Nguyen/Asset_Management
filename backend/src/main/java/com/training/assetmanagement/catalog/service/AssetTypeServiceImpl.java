package com.training.assetmanagement.catalog.service;

import com.training.assetmanagement.access.domain.ActorContext;
import com.training.assetmanagement.access.domain.FinanceTarget;
import com.training.assetmanagement.access.domain.Permission;
import com.training.assetmanagement.access.service.CurrentActor;
import com.training.assetmanagement.access.service.FinanceAccess;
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
    private final FinanceAccess financeAccess;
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
        AssetTypeCapabilities caps = capabilities();
        // ANY_SCOPE: Hoặc mọi dòng có finance, hoặc không dòng nào
        boolean showFinance = canViewFinance();
        Map<UUID, CatalogUsage> usages = caps.canManage()
            ? catalogUsageSource.usageByType(types.stream().map(AssetType::getId).toList())
            : Map.of();
        return types.stream()
            .map(type -> toView(type, activeCounts.getOrDefault(type.getId(), 0L),
                usages.getOrDefault(type.getId(), CatalogUsage.EMPTY), caps, showFinance))
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AssetTypeView get(UUID id) {
        AssetType type = assetTypeRepository.findById(id).orElseThrow(AssetTypeServiceImpl::notFound);
        return detailView(type);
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
        return toView(type, 0, CatalogUsage.EMPTY, capabilities(), canViewFinance());
    }

    // Khóa ghi dòng loại là câu đầu tiên: Đường nhập tài sản khóa đọc cùng dòng
    @Override
    @Transactional
    public AssetTypeView update(UUID id, AssetTypeDraft draft) {
        AssetType type = lockType(id);
        if (type.getTrackingMode() != draft.trackingMode()) {
            // Đếm SAU khóa
            AssetTypeRules.require(AssetTypeAction.CHANGE_TRACKING_MODE, type, usageOf(id),
                AssetTypeCapabilities.forManageCommand());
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
        return detailView(type);
    }

    // Kế toán nhập - không cần CATALOG_MANAGE; khóa dòng loại là câu đầu tiên.
    // Phiếu đã gửi chụp request_value nên đổi / bỏ đơn giá không ảnh hưởng phiếu cũ
    @Override
    @Transactional
    public AssetTypeView updateFinance(UUID id, AssetTypeFinance input) {
        AssetType type = lockType(id);
        // EDIT_FINANCE không đọc usage
        AssetTypeRules.require(AssetTypeAction.EDIT_FINANCE, type, CatalogUsage.EMPTY, capabilities());
        AuditChanges changes = new AuditChanges()
            .track(CatalogAuditField.REFERENCE_UNIT_PRICE, type.getReferenceUnitPrice(), input.referenceUnitPrice())
            .track(CatalogAuditField.DEFAULT_DEPRECIATION_MONTHS, type.getDefaultDepreciationMonths(),
                input.defaultDepreciationMonths());
        if (!changes.isEmpty()) {
            type.reviseFinance(input.referenceUnitPrice(), input.defaultDepreciationMonths());
            type.markUpdated(currentActor.get().userId(), LocalDateTime.now(clock));
            // CHECK > 0 của V2 là lưới cuối (DTO đã chặn)
            assetTypeRepository.flush();
            catalogAuditService.logAssetType(AuditAction.UPDATE, type, changes);
        }
        return detailView(type);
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
        AssetTypeRules.require(AssetTypeAction.DELETE, type, usageOf(id), AssetTypeCapabilities.forManageCommand());
        // TODO: Bản chụp trước lệnh xóa, kèm mã thuộc tính đi theo CASCADE và hai trường [TC] (che lúc đọc - phase 9)
        catalogAuditService.logAssetType(AuditAction.DELETE, type, new AuditChanges()
            .putOld(CatalogAuditField.CODE, type.getCode())
            .putOld(CatalogAuditField.NAME, type.getName())
            .putOld(CatalogAuditField.DESCRIPTION, type.getDescription())
            .putOld(CatalogAuditField.TRACKING_MODE, type.getTrackingMode())
            .putOld(CatalogAuditField.STATUS, type.getStatus())
            .putOld(CatalogAuditField.REFERENCE_UNIT_PRICE, type.getReferenceUnitPrice())
            .putOld(CatalogAuditField.DEFAULT_DEPRECIATION_MONTHS, type.getDefaultDepreciationMonths())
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
        AssetTypeRules.require(action, type, CatalogUsage.EMPTY, AssetTypeCapabilities.forManageCommand());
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

    // Năng lực thật của người gọi - kể cả sau lệnh ghi, để finance / EDIT_FINANCE đúng người
    private AssetTypeView detailView(AssetType type) {
        AssetTypeCapabilities caps = capabilities();
        long activeCount = attributeDefinitionRepository.countByAssetTypeIdAndStatus(type.getId(), CatalogStatus.ACTIVE);
        return toView(type, activeCount, caps.canManage() ? usageOf(type.getId()) : CatalogUsage.EMPTY, caps,
            canViewFinance());
    }

    // Thiếu CATALOG_MANAGE: Không usage; thiếu ASSET_FINANCE_VIEW: Không finance
    private static AssetTypeView toView(AssetType type, long activeCount, CatalogUsage usage,
                                        AssetTypeCapabilities caps, boolean showFinance) {
        return new AssetTypeView(type, activeCount, caps.canManage() ? usage : null,
            AssetTypeRules.allowedActions(type, usage, caps), showFinance ? AssetTypeFinance.of(type) : null);
    }

    // CATALOG_MANAGE cho hành động quản lý; tài chính ANY_SCOPE qua FinanceAccess - không nạp cây đơn vị
    private AssetTypeCapabilities capabilities() {
        ActorContext actor = currentActor.get();
        return new AssetTypeCapabilities(actor.hasPermission(Permission.CATALOG_MANAGE),
            financeAccess.canView(actor, FinanceTarget.ASSET_TYPE)
                            && financeAccess.canEdit(actor, FinanceTarget.ASSET_TYPE));
    }

    private boolean canViewFinance() {
        return financeAccess.canView(currentActor.get(), FinanceTarget.ASSET_TYPE);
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
