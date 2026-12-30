package com.training.assetmanagement.asset.domain;

import com.training.assetmanagement.shared.persistence.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

// Tài sản cá biệt - ánh xạ đủ cột kể cả [TC]. Không setter
@Entity
@Table(name = "assets")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Asset extends BaseEntity {

    @Column(name = "code", nullable = false, updatable = false)
    private String code;

    @Column(name = "asset_type_id", nullable = false, updatable = false)
    private UUID assetTypeId;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "serial_number", nullable = false)
    private String serialNumber;

    @Column(name = "manufacturer")
    private String manufacturer;

    @Column(name = "supplier_id", nullable = false)
    private UUID supplierId;

    @Column(name = "warranty_expiry_date")
    private LocalDate warrantyExpiryDate;

    // TODO: Chỉ đổi bằng điều chuyển - Phase 4 bỏ cờ này cùng TransferService
    @Column(name = "managing_unit_id", nullable = false, updatable = false)
    private UUID managingUnitId;

    @Getter(AccessLevel.NONE)
    @Convert(converter = AttributesJsonConverter.class)
    @Column(name = "attributes_json", nullable = false)
    private Map<String, Object> attributes;

    // Bản chỉ đọc của cùng cột - chỉ cho vị từ lọc thuộc tính (JsonSqlFunctions)
    @Getter(AccessLevel.NONE)
    @Column(name = "attributes_json", insertable = false, updatable = false)
    private String attributesRaw;

    @Column(name = "technical_note")
    private String technicalNote;

    // TODO: Phần này chỉ khai sinh AVAILABLE; chuyển trạng thái bằng CAS từ phase 4
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "status", nullable = false)
    private AssetStatus status;

    // [TC] - chỉ ghi qua recordFinance (PUT .../finance)
    @Column(name = "original_cost")
    private Long originalCost;

    @Column(name = "depreciation_start_date")
    private LocalDate depreciationStartDate;

    @Column(name = "depreciation_months")
    private Integer depreciationMonths;

    @Column(name = "invoice_number")
    private String invoiceNumber;

    private Asset(UUID id) {
        super(id);
    }

    // input đã chuẩn hóa chữ và qua AttributeValidator
    public static Asset create(UUID id, String code, UUID assetTypeId, UUID managingUnitId, AssetInput input,
                               UUID actorId, LocalDateTime now) {
        Asset asset = new Asset(id);
        asset.code = code;
        asset.assetTypeId = assetTypeId;
        asset.managingUnitId = managingUnitId;
        asset.status = AssetStatus.AVAILABLE;
        asset.apply(input);
        asset.markCreated(actorId, now);
        return asset;
    }

    // Sửa kỹ thuật: PUT thay trọn nhóm trường kỹ thuật
    public void revise(AssetInput input) {
        apply(input);
    }

    public Map<String, Object> getAttributes() {
        return Collections.unmodifiableMap(attributes);
    }

    // Đã thanh lý chỉ xem
    public boolean isReadOnly() {
        return status == AssetStatus.DISPOSED;
    }

    // Ghi nhận / sửa nhóm [TC] - chi chạm bốn cột tài chính; bên gọi markUpdated
    public void recordFinance(FinanceInput input) {
        this.originalCost = input.cost();
        this.depreciationStartDate = input.depreciationStartDate();
        this.depreciationMonths = input.depreciationMonths();
        this.invoiceNumber = input.invoiceNumber();
    }

    private void apply(AssetInput input) {
        this.name = input.name();
        this.serialNumber = input.serialNumber();
        this.manufacturer = input.manufacturer();
        this.supplierId = input.supplierId();
        this.warrantyExpiryDate = input.warrantyExpiryDate();
        this.attributes = new LinkedHashMap<>(input.attributes());
        this.technicalNote = input.technicalNote();
    }
}
