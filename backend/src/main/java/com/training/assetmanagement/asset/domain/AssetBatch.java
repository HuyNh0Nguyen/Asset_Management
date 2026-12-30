package com.training.assetmanagement.asset.domain;

import com.training.assetmanagement.shared.persistence.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

// Lô tài sản - số đang cấp phát suy ra, không có cột. Ánh xạ đủ cột kể cả [TC]
@Entity
@Table(name = "asset_batches")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AssetBatch extends BaseEntity {

    @Column(name = "code", nullable = false, updatable = false)
    private String code;

    @Column(name = "asset_type_id", nullable = false, updatable = false)
    private UUID assetTypeId;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "quantity", nullable = false)
    private int quantity;

    @Column(name = "available_quantity", nullable = false)
    private int availableQuantity;

    @Column(name = "maintenance_quantity", nullable = false)
    private int maintenanceQuantity;

    @Column(name = "recalled_quantity", nullable = false)
    private int recalledQuantity;

    @Column(name = "disposed_quantity", nullable = false)
    private int disposedQuantity;

    @Column(name = "supplier_id", nullable = false)
    private UUID supplierId;

    @Column(name = "managing_unit_id", nullable = false, updatable = false)
    private UUID managingUnitId;

    @Column(name = "location")
    private String location;

    @Getter(AccessLevel.NONE)
    @Convert(converter = AttributesJsonConverter.class)
    @Column(name = "attributes_json", nullable = false)
    private Map<String, Object> attributes;

    @Getter(AccessLevel.NONE)
    @Column(name = "attributes_json", insertable = false, updatable = false)
    private String attributesRaw;

    @Column(name = "technical_note")
    private String technicalNote;

    @Column(name = "split_from_batch_id", updatable = false)
    private UUID splitFromBatchId;

    // [TC] - chỉ ghi qua recordFinance (PUT .../finance)
    @Column(name = "unit_cost")
    private Long unitCost;

    @Column(name = "depreciation_start_date")
    private LocalDate depreciationStartDate;

    @Column(name = "depreciation_months")
    private Integer depreciationMonths;

    @Column(name = "invoice_number")
    private String invoiceNumber;

    private AssetBatch(UUID id) {
        super(id);
    }

    // Khai sinh: Toàn bộ số lượng sẵn sàng
    public static AssetBatch create(UUID id, String code, UUID assetTypeId, UUID managingUnitId, BatchInput input,
                                    UUID actorId, LocalDateTime now) {
        AssetBatch batch = new AssetBatch(id);
        batch.code = code;
        batch.assetTypeId = assetTypeId;
        batch.managingUnitId = managingUnitId;
        batch.quantity = input.quantity();
        batch.availableQuantity = input.quantity();
        batch.apply(input);
        batch.markCreated(actorId, now);
        return batch;
    }

    // Sửa kỹ thuật - số lượng đổi riêng qua changeQuantity
    public void revise(BatchInput input) {
        apply(input);
    }

    // Chỉ khi lô còn ở trạng thái khai sinh (chỉ có T01)
    public void changeQuantity(int newQuantity) {
        if (!isAtBirth()) {
            throw new IllegalStateException("Batch " + getId() + " counters already moved beyond birth");
        }
        this.quantity = newQuantity;
        this.availableQuantity = newQuantity;
    }

    public int getAllocatedQuantity() {
        return quantity - (availableQuantity + maintenanceQuantity + recalledQuantity + disposedQuantity);
    }

    public Map<String, Object> getAttributes() {
        return Collections.unmodifiableMap(attributes);
    }

    // Lô đã thanh lý hết chỉ xem
    public boolean isReadOnly() {
        return disposedQuantity >= quantity;
    }

    private boolean isAtBirth() {
        return availableQuantity == quantity && maintenanceQuantity == 0 && recalledQuantity == 0
            && disposedQuantity == 0;
    }

    // Ghi nhận / sửa nhóm [TC] của lô - cost là đơn giá; bên gọi markUpdated
    public void recordFinance(FinanceInput input) {
        this.unitCost = input.cost();
        this.depreciationStartDate = input.depreciationStartDate();
        this.depreciationMonths = input.depreciationMonths();
        this.invoiceNumber = input.invoiceNumber();
    }

    private void apply(BatchInput input) {
        this.name = input.name();
        this.supplierId = input.supplierId();
        this.location = input.location();
        this.attributes = new LinkedHashMap<>(input.attributes());
        this.technicalNote = input.technicalNote();
    }
}
