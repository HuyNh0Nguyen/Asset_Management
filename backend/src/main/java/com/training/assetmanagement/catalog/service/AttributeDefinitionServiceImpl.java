package com.training.assetmanagement.catalog.service;

import com.training.assetmanagement.access.domain.Permission;
import com.training.assetmanagement.access.service.CurrentActor;
import com.training.assetmanagement.audit.domain.AuditAction;
import com.training.assetmanagement.audit.domain.AuditChanges;
import com.training.assetmanagement.catalog.domain.*;
import com.training.assetmanagement.catalog.repository.AssetTypeRepository;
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
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AttributeDefinitionServiceImpl implements AttributeDefinitionService {

    private final AssetTypeRepository assetTypeRepository;
    private final AttributeDefinitionRepository attributeDefinitionRepository;
    private final AttributeEvolutionGuard attributeEvolutionGuard;
    private final CatalogUsageSource catalogUsageSource;
    private final CatalogAuditService catalogAuditService;
    private final CurrentActor currentActor;
    private final Clock clock;

    // Gồm cả INACTIVE: Form tài sản cần nhãn để hiện giá trị cũ ở chế độ chỉ đọc
    @Override
    @Transactional(readOnly = true)
    public List<AttributeDefinitionView> list(UUID assetTypeId) {
        if (!assetTypeRepository.existsById(assetTypeId)) {
            throw notFound();
        }
        boolean canManage = currentActor.get().hasPermission(Permission.CATALOG_MANAGE);
        return attributeDefinitionRepository.findByAssetTypeIdOrderByDisplayOrderAscIdAsc(assetTypeId).stream()
            .map(definition -> toView(definition, canManage))
            .toList();
    }

    // Thêm thuộc tính bắt buộc vào loại đã có tài sản: Không chặn, kiểm ở lần ghi kế tiếp
    @Override
    @Transactional
    public AttributeDefinitionView create(UUID assetTypeId, String code, AttributeDefinitionDraft draft) {
        AssetType type = lockType(assetTypeId);
        AttributeDefinition definition = AttributeDefinition.create(UuidV7.generate(clock), assetTypeId, code, draft,
            currentActor.get().userId(), LocalDateTime.now(clock));
        saveNew(definition);
        // Audit dưới loại - thêm mới chỉ có new_value
        catalogAuditService.logAssetType(AuditAction.UPDATE, type, new AuditChanges()
            .putNew(CatalogAuditField.ATTRIBUTE_CODE, definition.getCode())
            .putNew(CatalogAuditField.LABEL, definition.getLabel())
            .putNew(CatalogAuditField.DATA_TYPE, definition.getDataType())
            .putNew(CatalogAuditField.REQUIRED, definition.isRequired())
            .putNew(CatalogAuditField.MEASURE_UNIT, definition.getMeasureUnit())
            .putNew(CatalogAuditField.OPTIONS, definition.getOptions())
            .putNew(CatalogAuditField.DEADLINE_TRACKED, definition.isDeadlineTracked())
            .putNew(CatalogAuditField.DISPLAY_ORDER, definition.getDisplayOrder())
            .putNew(CatalogAuditField.STATUS, definition.getStatus()));
        return toView(definition, true);
    }

    @Override
    @Transactional
    public AttributeDefinitionView update(UUID assetTypeId, UUID attributeId, AttributeDefinitionDraft draft) {
        AssetType type = lockType(assetTypeId);
        AttributeDefinition definition = findDefinition(assetTypeId, attributeId);
        // Đổi kiểu / bỏ lựa chọn -> quét JSON dưới khóa
        attributeEvolutionGuard.check(assetTypeId, definition.getCode(), AttributeDefinitionRules.diff(definition, draft));
        AuditChanges changes = new AuditChanges()
            .track(CatalogAuditField.LABEL, definition.getLabel(), draft.label())
            .track(CatalogAuditField.DATA_TYPE, definition.getDataType(), draft.dataType())
            .track(CatalogAuditField.REQUIRED, definition.isRequired(), draft.required())
            .track(CatalogAuditField.MEASURE_UNIT, definition.getMeasureUnit(), draft.measureUnit())
            .track(CatalogAuditField.OPTIONS, definition.getOptions(), draft.options())
            .track(CatalogAuditField.DEADLINE_TRACKED, definition.isDeadlineTracked(), draft.deadlineTracked())
            .track(CatalogAuditField.DISPLAY_ORDER, definition.getDisplayOrder(), draft.displayOrder());
        if (changes.isEmpty()) {
            return toView(definition, true);
        }
        definition.redefine(draft);
        definition.markUpdated(currentActor.get().userId(), LocalDateTime.now(clock));
        attributeDefinitionRepository.flush();
        catalogAuditService.logAssetType(AuditAction.UPDATE, type, changes
            .putOld(CatalogAuditField.ATTRIBUTE_CODE, definition.getCode())
            .putNew(CatalogAuditField.ATTRIBUTE_CODE, definition.getCode()));
        return toView(definition, true);
    }

    // Giao dịch chỉ đọc, không khóa - lệnh PUT kiểm lại dưới khóa
    @Override
    @Transactional(readOnly = true)
    public AttributeUsageView usage(UUID assetTypeId, UUID attributeId) {
        AttributeDefinition definition = findDefinition(assetTypeId, attributeId);
        AttributeUsage usage = catalogUsageSource.attributeUsage(assetTypeId, definition.getCode(),
            AttributeUsage.SAMPLE_LIMIT, definition.getDataType() == AttributeDataType.SELECT);
        List<AttributeOptionUsage> options = definition.optionList().stream()
            .map(option -> new AttributeOptionUsage(option.code(), usage.countOf(option.code()),
                AttributeDefinitionRules.optionRemovable(usage, option.code())))
            .toList();
        // Cùng hàm với lệnh PUT - FE không tự suy từ valueCount
        return new AttributeUsageView(usage.valueCount(), usage.samples(),
            AttributeDefinitionRules.dataTypeChangeable(usage), options);
    }

    @Override
    @Transactional
    public void reactivate(UUID assetTypeId, UUID attributeId) {
        changeStatus(assetTypeId, attributeId, AttributeDefinitionAction.REACTIVATE, CatalogStatus.INACTIVE, CatalogStatus.ACTIVE);
    }

    @Override
    @Transactional
    public void deactivate(UUID assetTypeId, UUID attributeId) {
        changeStatus(assetTypeId, attributeId, AttributeDefinitionAction.DEACTIVATE, CatalogStatus.ACTIVE, CatalogStatus.INACTIVE);
    }

    // Không điều kiện: Ngừng dùng chỉ ẩn khỏi form, giá trị cũ vẫn giữ
    private void changeStatus(UUID assetTypeId, UUID attributeID, AttributeDefinitionAction action,
                              CatalogStatus from, CatalogStatus to) {
        AssetType type = lockType(assetTypeId);
        AttributeDefinition definition = findDefinition(assetTypeId, assetTypeId);
        AttributeDefinitionRules.require(action, definition, true);
        if (attributeDefinitionRepository.updateStatus(assetTypeId, from, to, currentActor.get().userId(),
            LocalDateTime.now(clock)) == 0) {
            throw new BusinessException(ErrorCode.CONFLICT);
        }
        // Luôn UPDATE trên loại - DEACTIVATE sẽ đọc thành "loại bị ngừng dùng"
        catalogAuditService.logAssetType(AuditAction.UPDATE, type, new AuditChanges()
            .putOld(CatalogAuditField.ATTRIBUTE_CODE, definition.getCode())
            .putNew(CatalogAuditField.ATTRIBUTE_CODE, definition.getCode())
            .track(CatalogAuditField.STATUS, from, to));
    }

    // Câu đầu tiên chạm CSDL
    private AssetType lockType(UUID assetTypeId) {
        return assetTypeRepository.findByIdForUpdate(assetTypeId).orElseThrow(AttributeDefinitionServiceImpl::notFound);
    }

    private AttributeDefinition findDefinition(UUID assetTypeId, UUID attributeId) {
        return attributeDefinitionRepository.findByIdAndAssetTypeId(attributeId, assetTypeId)
            .orElseThrow(AttributeDefinitionServiceImpl::notFound);
    }

    // Mã của thuộc tính đã ngừng dùng cũng không tái dùng được (unique)
    private void saveNew(AttributeDefinition definition) {
        try {
            attributeDefinitionRepository.saveAndFlush(definition);
        } catch (DataIntegrityViolationException ex) {
            if (ConstraintViolations.violates(ex, CatalogConstraint.UK_ATTRIBUTE_DEFINITIONS_TYPE_CODE.getConstraintName())) {
                throw new BusinessException(ErrorCode.ATTRIBUTE_CODE_DUPLICATE);
            }
            throw ex;
        }
    }

    private static AttributeDefinitionView toView(AttributeDefinition definition, boolean canManage) {
        return new AttributeDefinitionView(definition, AttributeDefinitionRules.allowedActions(definition, canManage));
    }

    private static BusinessException notFound() {
        return new BusinessException(ErrorCode.RESOURCE_NOT_FOUND);
    }
}
