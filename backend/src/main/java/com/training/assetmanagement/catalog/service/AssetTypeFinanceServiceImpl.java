package com.training.assetmanagement.catalog.service;

import com.training.assetmanagement.access.domain.ActorContext;
import com.training.assetmanagement.access.service.CurrentActor;
import com.training.assetmanagement.audit.domain.AuditAction;
import com.training.assetmanagement.audit.domain.AuditChanges;
import com.training.assetmanagement.catalog.domain.*;
import com.training.assetmanagement.catalog.repository.AssetTypeRepository;
import com.training.assetmanagement.shared.web.BusinessException;
import com.training.assetmanagement.shared.web.ErrorCode;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.UUID;

// Phiếu đã gửi chụp request_value nên đổi / bỏ đơn giá không ảnh hưởng phiếu cũ
@Service
@RequiredArgsConstructor
public class AssetTypeFinanceServiceImpl implements AssetTypeFinanceService {

    private final AssetTypeRepository assetTypeRepository;
    private final AssetTypeService assetTypeService;
    private final AssetTypeCapabilityResolver capabilityResolver;
    private final CatalogAuditService catalogAuditService;
    private final CurrentActor currentActor;
    private final Clock clock;

    // Mọi lệnh ghi loại khóa dòng loại trước - khóa duy nhất, không tạo vòng chờ
    @Override
    @Transactional
    public AssetTypeView update(UUID id, AssetTypeFinance input) {
        AssetType type = assetTypeRepository.findByIdForUpdate(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND));
        ActorContext actor = currentActor.get();
        // EDIT_FINANCE không đọc usage
        AssetTypeRules.require(AssetTypeAction.EDIT_FINANCE, type, CatalogUsage.EMPTY,
            capabilityResolver.resolve(actor));

        AuditChanges changes = new AuditChanges()
            .track(CatalogAuditField.REFERENCE_UNIT_PRICE, type.getReferenceUnitPrice(), input.referenceUnitPrice())
            .track(CatalogAuditField.DEFAULT_DEPRECIATION_MONTHS, type.getDefaultDepreciationMonths(),
                input.defaultDepreciationMonths());
        if (!changes.isEmpty()) {
            type.reviseFinance(input.referenceUnitPrice(), input.defaultDepreciationMonths());
            type.markUpdated(actor.userId(), LocalDateTime.now(clock));
            // CHECK > 0 của V2 là lưới cuối (DTO đã chặn)
            assetTypeRepository.flush();
            catalogAuditService.logAssetType(AuditAction.UPDATE, type, changes);
        }
        // Đọc lại qua đường chi tiết: finance + allowedActions theo cùng quy tắc
        return assetTypeService.get(id);
    }
}
