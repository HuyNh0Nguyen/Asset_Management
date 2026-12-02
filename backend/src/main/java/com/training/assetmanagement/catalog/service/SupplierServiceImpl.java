package com.training.assetmanagement.catalog.service;

import com.training.assetmanagement.access.service.CurrentActor;
import com.training.assetmanagement.audit.domain.AuditAction;
import com.training.assetmanagement.audit.domain.AuditChanges;
import com.training.assetmanagement.catalog.domain.*;
import com.training.assetmanagement.catalog.repository.SupplierRepository;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

// Mọi lệnh ghi cần CATALOG_MANAGE (controller chặn) nên allowedActions tính với canManage = true
@Service
@RequiredArgsConstructor
public class SupplierServiceImpl implements SupplierService {

    private final SupplierRepository supplierRepository;
    private final CatalogUsageSource catalogUsageSource;
    private final CatalogAuditService catalogAuditService;
    private final CurrentActor currentActor;
    private final Clock clock;

    @Override
    @Transactional
    public SupplierView create(String code, SupplierProfile profile) {
        Supplier supplier = Supplier.create(UuidV7.generate(clock), code, profile, currentActor.get().userId(),
            LocalDateTime.now(clock));
        saveNew(supplier);
        catalogAuditService.logSupplier(AuditAction.CREATE, supplier, snapshot(supplier, true));
        return toView(supplier, CatalogUsage.EMPTY);
    }

    @Override
    @Transactional
    public SupplierView update(UUID id, SupplierProfile profile) {
        Supplier supplier = lockSupplier(id);
        AuditChanges changes = new AuditChanges()
            .track(CatalogAuditField.NAME, supplier.getName(), profile.name())
            .track(CatalogAuditField.TAX_CODE, supplier.getTaxCode(), profile.taxCode())
            .track(CatalogAuditField.CONTACT_NAME, supplier.getContactName(), profile.contactName())
            .track(CatalogAuditField.PHONE_NUMBER, supplier.getPhoneNumber(), profile.phoneNumber())
            .track(CatalogAuditField.EMAIL, supplier.getEmail(), profile.email())
            .track(CatalogAuditField.ADDRESS, supplier.getAddress(), profile.address());
        // Không gì đổi -> không ghi, không Audit
        if (!changes.isEmpty()) {
            supplier.update(profile);
            supplier.markUpdated(currentActor.get().userId(), LocalDateTime.now(clock));
            supplierRepository.flush();
            catalogAuditService.logSupplier(AuditAction.UPDATE, supplier, changes);
        }
        return toView(supplier, usageOf(id));
    }

    // TODO: Tài sản đang gắn nhà cung cấp INACTIVE vẫn lưu được khi giữ nguyên - việc của phần 2
    @Override
    @Transactional
    public void deactivate(UUID id) {
        changeStatus(id, SupplierAction.DEACTIVATE, CatalogStatus.ACTIVE, CatalogStatus.INACTIVE, AuditAction.DEACTIVATE);
    }

    @Override
    @Transactional
    public void reactivate(UUID id) {
        changeStatus(id, SupplierAction.REACTIVATE, CatalogStatus.INACTIVE, CatalogStatus.ACTIVE, AuditAction.REACTIVATE);
    }

    // RESTRICT là chốt chặn thật cho phiếu bảo trì chưa đếm được
    @Override
    @Transactional
    public void delete(UUID id) {
        Supplier supplier = lockSupplier(id);
        SupplierRules.require(SupplierAction.DELETE, supplier, usageOf(id), true);
        catalogAuditService.logSupplier(AuditAction.DELETE, supplier, snapshot(supplier, false));
        try {
            supplierRepository.delete(supplier);
            supplierRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new BusinessException(ErrorCode.SUPPLIER_IN_USE, "Supplier " + supplier.getCode() + " is still referenced");
        }
    }

    private void changeStatus(UUID id, SupplierAction action, CatalogStatus from, CatalogStatus to,
                              AuditAction auditAction) {
        Supplier supplier = lockSupplier(id);
        // Ngừng dùng / kích hoạt không phụ thuộc số tài sản
        SupplierRules.require(action, supplier, CatalogUsage.EMPTY, true);
        if (supplierRepository.updateStatus(id, from, to, currentActor.get().userId(), LocalDateTime.now(clock)) == 0) {
            throw new BusinessException(ErrorCode.CONFLICT);
        }
        catalogAuditService.logSupplier(auditAction, supplier, new AuditChanges().track(CatalogAuditField.STATUS, from, to));
    }

    // Bản chụp toàn dòng: Tạo -> new_value, xóa -> old_value
    private static AuditChanges snapshot(Supplier supplier, boolean asNew) {
        Map<CatalogAuditField, Object> fields = new LinkedHashMap<>();
        fields.put(CatalogAuditField.CODE, supplier.getCode());
        fields.put(CatalogAuditField.NAME, supplier.getName());
        fields.put(CatalogAuditField.TAX_CODE, supplier.getTaxCode());
        fields.put(CatalogAuditField.CONTACT_NAME, supplier.getContactName());
        fields.put(CatalogAuditField.PHONE_NUMBER, supplier.getPhoneNumber());
        fields.put(CatalogAuditField.EMAIL, supplier.getEmail());
        fields.put(CatalogAuditField.ADDRESS, supplier.getAddress());
        fields.put(CatalogAuditField.STATUS, supplier.getStatus());
        AuditChanges changes = new AuditChanges();
        fields.forEach((field, value) -> {
            if (asNew) {
                changes.putNew(field, value);
            } else {
                changes.putOld(field, value);
            }
        });
        return changes;
    }

    private Supplier lockSupplier(UUID id) {
        return supplierRepository.findByIdForUpdate(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND));
    }

    private CatalogUsage usageOf(UUID id) {
        return catalogUsageSource.usageBySupplier(List.of(id)).getOrDefault(id, CatalogUsage.EMPTY);
    }

    private static SupplierView toView(Supplier supplier, CatalogUsage usage) {
        return new SupplierView(supplier, usage, SupplierRules.allowedActions(supplier, usage, true));
    }

    private void saveNew(Supplier supplier) {
        try {
            supplierRepository.saveAndFlush(supplier);
        } catch (DataIntegrityViolationException ex) {
            if (ConstraintViolations.violates(ex, CatalogConstraint.UK_SUPPLIERS_CODE.getConstraintName())) {
                throw new BusinessException(ErrorCode.SUPPLIER_CODE_DUPLICATE);
            }
            throw ex;
        }
    }
}
